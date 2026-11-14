/*
 * SPDX-FileCopyrightText: 2026 Leafia
 * SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
 * SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0
 *
 * Copyright (C) 2026 movblock. All rights reserved.
 * Copyright (C) 2026 Leafia. All rights reserved.
 *
 * Licensed under the PolyForm Shield License 1.0.0.
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://polyformproject.org/licenses/shield/1.0.0/
 *
 * or in the LICENSE file in this repository.
 *
 * Required Notice: Copyright 2026 Leafia (https://github.com/ntmleafia)
 * Required Notice: Copyright 2026 movblock <admin@movblock.mov> (https://github.com/mlbv)
 */

package com.leafia.control.ic10;

import com.leafia.control.EditError;
import com.leafia.control.EditPath.Field;
import com.leafia.control.EditPath;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.GraphEvaluationException;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelStateLedger;
import com.leafia.control.PanelWireBudget;
import com.leafia.control.ValueType;
import com.leafia.control.ValueWireCost;
import com.leafia.control.ic10.IC10.IC10Instruction;
import com.leafia.control.ic10.IC10.IC10Type;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueCodec;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueFormatException;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import org.jspecify.annotations.Nullable;

public final class IC10State {
    public static final int register_sp = -1;
    public static final int register_ra = -2;
    private static final ScriptValue TRUE = ScriptValue.fromPanel(new DataValueBoolean(true));
    private static final ScriptValue FALSE = ScriptValue.fromPanel(new DataValueBoolean(false));
    public final IC10Program node;
    private final Int2ObjectOpenHashMap<ScriptValue> registers = new Int2ObjectOpenHashMap<>();
    private final Map<Integer, ScriptValue> registerView = Collections.unmodifiableMap(registers);
    private final Map<String, ScriptValue> labels = new HashMap<>();
    private final Map<String, Integer> aliases = new HashMap<>();
    private final Map<String, DataValue> pulseQueue = new HashMap<>();
    private final ScriptValue[] stack;
    private final long[] stackCosts;
    private final Int2LongOpenHashMap registerCosts = new Int2LongOpenHashMap();
    private final Object2LongOpenHashMap<String> pulseCosts = new Object2LongOpenHashMap<>();
    private long pulseEntriesCost;
    private @Nullable PanelStateLedger stateLedger;
    private static final ValueWireCost INITIAL_COST =
            ValueWireCost.measure(initialTag()).namedEntry("state");
    private static final ValueWireCost LOAD_BASE_COST =
            INITIAL_COST
                    .minus(
                            ScriptValueCodec.entryCost(
                                    Integer.toString(register_sp), ScriptValue.integral(0)))
                    .minus(
                            ScriptValueCodec.entryCost(
                                    Integer.toString(register_ra), ScriptValue.integral(0)));
    private static final ValueWireCost INITIAL_OUTPUT_COST =
            valueEntryCost("output", new DataValueComposite());
    private long heapBytes = INITIAL_COST.heapBytes();
    private long wireBytes = INITIAL_COST.wireBytes();
    private DataValueComposite output = new DataValueComposite();
    private long outputCost = packCost(valueEntryCost("output", output));
    private ScriptError error = ScriptError.NONE;
    private long executedInstructions;
    private boolean executionCountSaturated;
    private boolean compiled;
    int line;
    int yield;

    public IC10State(IC10Program node) {
        this.node = node;
        stack = new ScriptValue[node.stackSize];
        stackCosts = new long[node.stackSize];
        initializePointers(registers);
        registerCosts.put(
                register_sp,
                packCost(
                        ScriptValueCodec.entryCost(
                                Integer.toString(register_sp), registers.get(register_sp))));
        registerCosts.put(
                register_ra,
                packCost(
                        ScriptValueCodec.entryCost(
                                Integer.toString(register_ra), registers.get(register_ra))));
    }

    public long runtimeStateWireBytes() {
        return wireBytes;
    }

    public long runtimeStateHeapBytes() {
        return heapBytes;
    }

    public ValueWireCost runtimeStateCost() {
        return new ValueWireCost(heapBytes, wireBytes);
    }

    boolean hasStateLedger() {
        return stateLedger != null;
    }

    private static long packCost(ValueWireCost cost) {
        return cost.heapBytes() << 32 | cost.wireBytes();
    }

    private static ValueWireCost cachedCost(long packed) {
        return packed == 0
                ? ValueWireCost.ZERO
                : new ValueWireCost(packed >>> 32, packed & 0xFFFFFFFFL);
    }

    void bindStateLedger(@Nullable PanelStateLedger replacement) {
        if (stateLedger == replacement) return;
        var cost = runtimeStateCost();
        if (replacement != null) replacement.addCost(cost);
        if (stateLedger != null) stateLedger.releaseCost(cost);
        stateLedger = replacement;
    }

    void replaceBudgetFrom(@Nullable IC10State previous) {
        PanelStateLedger ledger = previous == null ? null : previous.stateLedger;
        var cost = runtimeStateCost();
        if (ledger == null) PanelStateLedger.requireIndividual(cost);
        else ledger.replaceCost(previous.runtimeStateCost(), cost);
        if (previous != null) previous.stateLedger = null;
        stateLedger = ledger;
    }

    private void admitRuntimeCost(ValueWireCost replacement) {
        try {
            if (stateLedger == null) PanelStateLedger.requireIndividual(replacement);
            else stateLedger.replaceCost(runtimeStateCost(), replacement);
        } catch (EndpointRefusalException refusal) {
            setError(ScriptError.STATE_BUDGET);
            throw refusal;
        }
        heapBytes = replacement.heapBytes();
        wireBytes = replacement.wireBytes();
    }

    private void admitLoadedCost(ValueWireCost replacement) {
        try {
            if (stateLedger == null) PanelStateLedger.requireIndividual(replacement);
            else stateLedger.replaceCost(runtimeStateCost(), replacement);
        } catch (EndpointRefusalException refusal) {
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(Field.PROGRAM),
                    "Saved IC10 runtime state exceeds its component limits",
                    refusal);
        }
        heapBytes = replacement.heapBytes();
        wireBytes = replacement.wireBytes();
    }

    private static ValueWireCost valueEntryCost(String name, DataValue value) {
        return ValueWireCost.namedEntry(name, value.wireHeapBytes(), value.wirePayloadBytes());
    }

    private static DataValueComposite scheduledOutput(
            DataValueComposite current, Map<String, DataValue> pending) {
        if (pending.isEmpty()) return current;
        var values = new LinkedHashMap<>(current.entries());
        values.putAll(pending);
        return new DataValueComposite(values);
    }

    public Map<Integer, ScriptValue> registers() {
        return registerView;
    }

    public ScriptValue register(int index) {
        return registers.getOrDefault(index, ScriptValue.text(""));
    }

    public int stackSize() {
        return stack.length;
    }

    public @Nullable ScriptValue stackValue(int index) {
        return stack[index];
    }

    public DataValueComposite output() {
        return output;
    }

    public @Nullable String error() {
        return error.text();
    }

    public ScriptError errorCode() {
        return error;
    }

    public Map<String, ScriptValue> labels() {
        return Collections.unmodifiableMap(labels);
    }

    public Map<String, Integer> aliases() {
        return Collections.unmodifiableMap(aliases);
    }

    public long executedInstructions() {
        return executedInstructions;
    }

    public boolean executionCountSaturated() {
        return executionCountSaturated;
    }

    public int line() {
        return line;
    }

    public int yieldTicks() {
        return yield;
    }

    public boolean isCompiled() {
        return compiled;
    }

    private static void initializePointers(Int2ObjectOpenHashMap<ScriptValue> values) {
        values.put(register_sp, ScriptValue.integral(0));
        values.put(register_ra, ScriptValue.integral(0));
    }

    public static CompoundTag initialTag() {
        var values = new Int2ObjectOpenHashMap<ScriptValue>();
        initializePointers(values);
        return encodeState(
                0,
                0,
                ScriptError.NONE,
                0,
                false,
                values,
                new ScriptValue[0],
                Map.of(),
                new DataValueComposite());
    }

    public CompoundTag serialize() {
        return encodeState(
                line,
                yield,
                error,
                executedInstructions,
                executionCountSaturated,
                registers,
                stack,
                pulseQueue,
                output);
    }

    private static CompoundTag encodeState(
            int line,
            int yield,
            ScriptError error,
            long executedInstructions,
            boolean executionCountSaturated,
            Int2ObjectOpenHashMap<ScriptValue> registers,
            ScriptValue[] stack,
            Map<String, DataValue> pulseQueue,
            DataValueComposite output) {
        var tag = new CompoundTag();
        tag.putInt("line", line);
        tag.putInt("yield", yield);
        tag.putByte("error", error.id());
        tag.putLong("executed", executedInstructions);
        tag.putBoolean("executedSaturated", executionCountSaturated);
        var values = new CompoundTag();
        for (var iterator = registers.int2ObjectEntrySet().fastIterator(); iterator.hasNext(); ) {
            var entry = iterator.next();
            values.put(
                    Integer.toString(entry.getIntKey()), ScriptValueCodec.encode(entry.getValue()));
        }
        tag.put("registry", values);
        var pulse = new CompoundTag();
        pulseQueue.forEach((key, value) -> pulse.put(key, value.writeToNBT()));
        tag.put("pulseQueue", pulse);
        var stacks = new CompoundTag();
        for (int index = 0; index < stack.length; index++) {
            if (stack[index] != null)
                stacks.put(Integer.toString(index), ScriptValueCodec.encode(stack[index]));
        }
        tag.put("stack", stacks);
        tag.put("output", output.writeToNBT());
        return tag;
    }

    private static DataValue decodePanelValue(Tag tag) {
        try {
            return DataValue.newFromNBT(tag);
        } catch (DataValueFormatException invalid) {
            throw new PanelFormatException("Invalid saved IC10 panel value", invalid);
        }
    }

    public void deserialize(CompoundTag tag) {
        if (stateLedger != null)
            throw new IllegalStateException(
                    "Managed interpreter state is restored through a validated model replacement");
        if (compiled) throw new IllegalStateException("IC10 state already compiled");
        if (!tag.keySet()
                .equals(
                        Set.of(
                                "line",
                                "yield",
                                "error",
                                "executed",
                                "executedSaturated",
                                "registry",
                                "pulseQueue",
                                "stack",
                                "output")))
            throw new PanelFormatException("Unsupported IC10 runtime state fields");
        ValueWireCost replacementCost = LOAD_BASE_COST;
        int replacementLine = requiredInt(tag, "line");
        int replacementYield = requiredInt(tag, "yield");
        ScriptError replacementError = ScriptError.fromId(requiredByte(tag, "error"));
        long replacementExecuted = requiredLong(tag, "executed");
        byte replacementSaturated = requiredByte(tag, "executedSaturated");
        if (replacementExecuted < 0
                || replacementSaturated < 0
                || replacementSaturated > 1
                || replacementSaturated == 1 && replacementExecuted != Long.MAX_VALUE)
            throw new PanelFormatException("Invalid IC10 execution counter");
        var replacementRegisters = new Int2ObjectOpenHashMap<ScriptValue>();
        var replacementRegisterCosts = new Int2LongOpenHashMap();
        var encodedRegisters = requiredCompound(tag, "registry");
        if (encodedRegisters.size() > (long) node.maxRegister + 3)
            throw new PanelFormatException("Too many IC10 registers");
        for (var entry : encodedRegisters.entrySet()) {
            int index = canonicalIndex(entry.getKey());
            if (index < register_ra || index > node.maxRegister)
                throw new PanelFormatException("Invalid IC10 register " + index);
            var value = ScriptValueCodec.decode(entry.getValue());
            var cost = ScriptValueCodec.entryCost(entry.getKey(), value);
            replacementCost = addLoadedCost(replacementCost, cost);
            replacementRegisters.put(index, value);
            replacementRegisterCosts.put(index, packCost(cost));
        }
        if (!replacementRegisters.containsKey(register_sp)
                || !replacementRegisters.containsKey(register_ra))
            throw new PanelFormatException("IC10 state is missing its stack or return pointer");
        var replacementStack = new ScriptValue[stack.length];
        var replacementStackCosts = new long[stack.length];
        var encodedStack = requiredCompound(tag, "stack");
        if (encodedStack.size() > stack.length)
            throw new PanelFormatException("Too many IC10 stack entries");
        for (var entry : encodedStack.entrySet()) {
            int index = canonicalIndex(entry.getKey());
            if (index < 0 || index >= stack.length)
                throw new PanelFormatException("Invalid IC10 stack index " + index);
            var value = ScriptValueCodec.decode(entry.getValue());
            var cost = ScriptValueCodec.entryCost(entry.getKey(), value);
            replacementCost = addLoadedCost(replacementCost, cost);
            replacementStack[index] = value;
            replacementStackCosts[index] = packCost(cost);
        }
        var replacementPulses = new HashMap<String, DataValue>();
        var replacementPulseCosts = new Object2LongOpenHashMap<String>();
        ValueWireCost replacementPulseEntriesCost = ValueWireCost.ZERO;
        var pulse = requiredCompound(tag, "pulseQueue");
        if (pulse.size() > PanelLimits.MAX_COMPOSITE_MEMBERS)
            throw new PanelFormatException("Too many IC10 pending pulses");
        for (var key : pulse.keySet()) {
            try {
                DataValueCodec.checkKey(key);
            } catch (DataValueFormatException invalid) {
                throw new PanelFormatException("Invalid IC10 pulse key", invalid);
            }
            var value = decodePanelValue(pulse.get(key));
            var cost = valueEntryCost(key, value);
            replacementCost = addLoadedCost(replacementCost, cost);
            replacementPulses.put(key, value);
            replacementPulseCosts.put(key, packCost(cost));
            replacementPulseEntriesCost = replacementPulseEntriesCost.plus(cost);
        }
        var replacementOutput =
                ValueType.COMPOSITE.check(decodePanelValue(required(tag, "output")));
        scheduledOutput(replacementOutput, replacementPulses);
        replacementCost =
                addLoadedCost(
                        replacementCost,
                        valueEntryCost("output", replacementOutput).minus(INITIAL_OUTPUT_COST));
        admitLoadedCost(replacementCost);
        line = replacementLine;
        yield = replacementYield;
        error = replacementError;
        executedInstructions = replacementExecuted;
        executionCountSaturated = replacementSaturated == 1;
        registers.clear();
        registers.putAll(replacementRegisters);
        System.arraycopy(replacementStack, 0, stack, 0, stack.length);
        pulseQueue.clear();
        pulseQueue.putAll(replacementPulses);
        output = replacementOutput;
        outputCost = packCost(valueEntryCost("output", output));
        registerCosts.clear();
        registerCosts.putAll(replacementRegisterCosts);
        System.arraycopy(replacementStackCosts, 0, stackCosts, 0, stackCosts.length);
        pulseCosts.clear();
        pulseCosts.putAll(replacementPulseCosts);
        pulseEntriesCost = packCost(replacementPulseEntriesCost);
    }

    private static ValueWireCost addLoadedCost(ValueWireCost current, ValueWireCost entry) {
        var result = current.plus(entry);
        if (result.wireBytes() > PanelLimits.MAX_PERSISTED_STATE_BYTES
                || !result.fits(PanelWireBudget.NETWORK_LIMIT))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(Field.PROGRAM),
                    "Saved IC10 state exceeds its component allocation or byte limit");
        return result;
    }

    private static Tag required(CompoundTag tag, String name) {
        Tag value = tag.get(name);
        if (value == null) throw new PanelFormatException("Missing IC10 state field: " + name);
        return value;
    }

    private static CompoundTag requiredCompound(CompoundTag tag, String name) {
        return tag.getCompound(name)
                .orElseThrow(
                        () -> new PanelFormatException("Invalid IC10 state compound: " + name));
    }

    private static int requiredInt(CompoundTag tag, String name) {
        if (!(tag.get(name) instanceof IntTag value))
            throw new PanelFormatException("Invalid IC10 state integer: " + name);
        return value.value();
    }

    private static byte requiredByte(CompoundTag tag, String name) {
        if (!(tag.get(name) instanceof ByteTag value))
            throw new PanelFormatException("Invalid IC10 state byte: " + name);
        return value.value();
    }

    private static long requiredLong(CompoundTag tag, String name) {
        if (!(tag.get(name) instanceof LongTag value))
            throw new PanelFormatException("Invalid IC10 state long: " + name);
        return value.value();
    }

    private static int canonicalIndex(String source) {
        int index;
        try {
            index = Integer.parseInt(source);
        } catch (NumberFormatException invalid) {
            throw new PanelFormatException("Invalid IC10 state index: " + source, invalid);
        }
        if (!source.equals(Integer.toString(index)))
            throw new PanelFormatException("Non-canonical IC10 state index: " + source);
        return index;
    }

    private boolean validDestination(int index) {
        if (index >= register_ra && index <= node.maxRegister) return true;
        setError(ScriptError.OUT_OF_REGISTER_BOUNDS);
        return false;
    }

    private void storeRegister(int index, ScriptValue value, ValueWireCost cost) {
        registers.put(index, value);
        registerCosts.put(index, packCost(cost));
    }

    public void setRegister(int index, ScriptValue value) {
        Objects.requireNonNull(value, "IC10 register value");
        if (!validDestination(index) || value.equals(registers.get(index))) return;
        var cost = ScriptValueCodec.entryCost(Integer.toString(index), value);
        admitRuntimeCost(runtimeStateCost().minus(cachedCost(registerCosts.get(index))).plus(cost));
        storeRegister(index, value, cost);
        node.savedStateChanged();
    }

    boolean isInitial() {
        if (line != 0
                || yield != 0
                || executedInstructions != 0
                || executionCountSaturated
                || error != ScriptError.NONE
                || !pulseQueue.isEmpty()
                || !output.entries().isEmpty()
                || registers.size() != 2
                || !ScriptValue.integral(0).equals(registers.get(register_sp))
                || !ScriptValue.integral(0).equals(registers.get(register_ra))) return false;
        for (var value : stack) if (value != null) return false;
        return true;
    }

    void setError(ScriptError replacement) {
        if (error != replacement) {
            error = replacement;
            node.savedStateChanged();
        }
    }

    private @Nullable Integer rawRegister(String token) {
        if (token.equals("sp")) return register_sp;
        if (token.equals("ra")) return register_ra;
        if (!token.startsWith("r")) return null;
        Integer index = tonumber(token.substring(1));
        return index != null && index >= 0 && index <= node.maxRegister ? index : null;
    }

    public int getRegisterIndex(String token) {
        if (labels.containsKey(token)) {
            setError(ScriptError.INCORRECT_VARIABLE);
            return 0;
        }
        Integer index = aliases.get(token);
        if (index == null) index = rawRegister(token);
        if (index != null) return index;
        Integer numeric = token.startsWith("r") ? tonumber(token.substring(1)) : null;
        setError(
                numeric != null && (numeric < 0 || numeric > node.maxRegister)
                        ? ScriptError.OUT_OF_REGISTER_BOUNDS
                        : ScriptError.INCORRECT_VARIABLE);
        return 0;
    }

    public ScriptValue getValue(String token) {
        ScriptValue value = parseValue(token);
        return value == null ? ScriptValue.text(token) : value;
    }

    public double getNumber(String token) {
        ScriptValue value = parseValue(token);
        if (value != null) {
            try {
                return ScriptValueConversions.numberOperand(value);
            } catch (DataValueFormatException refusal) {
            }
        }
        setError(ScriptError.INCORRECT_VARIABLE);
        return 0;
    }

    public DataValue input(String key) {
        return node.input(key);
    }

    public void output(String key, DataValue value) {
        var replacement = output.withValue(key, value);
        if (replacement.equals(output)) return;
        scheduledOutput(replacement, pulseQueue);
        var cost = valueEntryCost("output", replacement);
        admitRuntimeCost(runtimeStateCost().minus(cachedCost(outputCost)).plus(cost));
        output = replacement;
        outputCost = packCost(cost);
        node.savedStateChanged();
    }

    public void pulse(String key, DataValue first, DataValue reset) {
        var replacement = output.withValue(key, first);
        if (replacement.equals(output) && reset.equals(pulseQueue.get(key))) return;
        var pending = new LinkedHashMap<>(pulseQueue);
        pending.put(key, reset);
        scheduledOutput(replacement, pending);
        var newOutputCost = valueEntryCost("output", replacement);
        var newPulseCost = valueEntryCost(key, reset);
        var oldPulseCost = cachedCost(pulseCosts.getLong(key));
        admitRuntimeCost(
                runtimeStateCost()
                        .minus(cachedCost(outputCost))
                        .plus(newOutputCost)
                        .minus(oldPulseCost)
                        .plus(newPulseCost));
        output = replacement;
        outputCost = packCost(newOutputCost);
        pulseQueue.put(key, reset);
        pulseCosts.put(key, packCost(newPulseCost));
        pulseEntriesCost =
                packCost(cachedCost(pulseEntriesCost).minus(oldPulseCost).plus(newPulseCost));
        node.savedStateChanged();
    }

    private void flushPulses() {
        if (pulseQueue.isEmpty()) return;
        var replacement = scheduledOutput(output, pulseQueue);
        var cost = valueEntryCost("output", replacement);
        admitRuntimeCost(
                runtimeStateCost()
                        .minus(cachedCost(outputCost))
                        .plus(cost)
                        .minus(cachedCost(pulseEntriesCost)));
        output = replacement;
        outputCost = packCost(cost);
        pulseQueue.clear();
        pulseCosts.clear();
        pulseEntriesCost = 0;
        node.savedStateChanged();
    }

    public void setPanelRegister(int index, DataValue value) {
        setRegister(index, ScriptValue.fromPanel(value));
    }

    static @Nullable Integer tonumber(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    static @Nullable Double tonumberd(String value) {
        try {
            double number = Double.parseDouble(value);
            return Double.isFinite(number) ? number : null;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    public static @Nullable ScriptValue parseConstant(String token) {
        try {
            if (token.startsWith("\"")) {
                String text = parseString(token);
                return text == null ? null : ScriptValue.text(text);
            }
            if (token.equals("true")) return TRUE;
            if (token.equals("false")) return FALSE;
            try {
                return ScriptValue.integral(Long.parseLong(token));
            } catch (NumberFormatException invalid) {
                Double number = tonumberd(token);
                return number == null ? null : ScriptValue.decimal(number);
            }
        } catch (DataValueFormatException invalid) {
            return null;
        }
    }

    private static @Nullable String parseString(String token) {
        var value = new StringBuilder();
        for (int index = 1; index < token.length(); index++) {
            char character = token.charAt(index);
            if (character == '\"') return index == token.length() - 1 ? value.toString() : null;
            if (character == '\\'
                    && index + 1 < token.length()
                    && (token.charAt(index + 1) == '\"' || token.charAt(index + 1) == '\\'))
                character = token.charAt(++index);
            value.append(character);
        }
        return null;
    }

    private int stackPointer() {
        double pointer = getNumber("sp");
        if (error != ScriptError.NONE) return 0;
        if (pointer != Math.rint(pointer)) setError(ScriptError.INCORRECT_VARIABLE);
        else if (pointer < 0) setError(ScriptError.STACK_UNDERFLOW);
        else if (pointer > stack.length) setError(ScriptError.STACK_OVERFLOW);
        return error == ScriptError.NONE ? (int) pointer : 0;
    }

    public void push(ScriptValue value) {
        Objects.requireNonNull(value, "IC10 stack value");
        int pointer = stackPointer();
        if (error != ScriptError.NONE) return;
        if (pointer == stack.length) {
            setError(ScriptError.STACK_OVERFLOW);
            return;
        }
        var nextPointer = ScriptValue.integral(pointer + 1);
        var valueCost = ScriptValueCodec.entryCost(Integer.toString(pointer), value);
        var pointerCost = ScriptValueCodec.entryCost(Integer.toString(register_sp), nextPointer);
        admitRuntimeCost(
                runtimeStateCost()
                        .minus(cachedCost(stackCosts[pointer]))
                        .plus(valueCost)
                        .minus(cachedCost(registerCosts.get(register_sp)))
                        .plus(pointerCost));
        stack[pointer] = value;
        stackCosts[pointer] = packCost(valueCost);
        storeRegister(register_sp, nextPointer, pointerCost);
        node.savedStateChanged();
    }

    public void pop(int destination) {
        if (!validDestination(destination)) return;
        int pointer = stackPointer();
        if (error != ScriptError.NONE) return;
        if (pointer == 0 || stack[pointer - 1] == null) {
            setError(ScriptError.STACK_UNDERFLOW);
            return;
        }
        var value = stack[pointer - 1];
        var destinationCost = ScriptValueCodec.entryCost(Integer.toString(destination), value);
        var replacement =
                runtimeStateCost()
                        .minus(cachedCost(registerCosts.get(destination)))
                        .plus(destinationCost);
        var nextPointer = ScriptValue.integral(pointer - 1);
        var pointerCost = ScriptValueCodec.entryCost(Integer.toString(register_sp), nextPointer);
        if (destination != register_sp)
            replacement =
                    replacement.minus(cachedCost(registerCosts.get(register_sp))).plus(pointerCost);
        admitRuntimeCost(replacement);
        if (destination != register_sp) storeRegister(register_sp, nextPointer, pointerCost);
        storeRegister(destination, value, destinationCost);
        node.savedStateChanged();
    }

    public void peek(int destination) {
        if (!validDestination(destination)) return;
        int pointer = stackPointer();
        if (error != ScriptError.NONE) return;
        if (pointer == 0 || stack[pointer - 1] == null) {
            setError(ScriptError.STACK_UNDERFLOW);
            return;
        }
        setRegister(destination, stack[pointer - 1]);
    }

    public @Nullable ScriptValue parseValue(String token) {
        ScriptValue constant = labels.get(token);
        if (constant != null) return constant;
        Integer index = aliases.get(token);
        if (index == null) index = rawRegister(token);
        return index == null ? parseConstant(token) : register(index);
    }

    private static List<String> words(List<IC10Token> instruction) {
        var words = new ArrayList<String>();
        for (var token : instruction) {
            if (!(token instanceof IC10Token.Word word)) continue;
            if (word.text().equals("#")) break;
            words.add(word.text());
        }
        return words;
    }

    private void compile() {
        compiled = true;
        int lineNumber = 0;
        for (var instruction : node.instructions()) {
            var words = words(instruction);
            if (!words.isEmpty()) {
                var operation = words.getFirst();
                if (operation.length() >= 2 && operation.endsWith(":")) {
                    labels.putIfAbsent(
                            operation.substring(0, operation.length() - 1),
                            ScriptValue.integral(lineNumber));
                } else if (operation.equals("define") || operation.equals("alias")) {
                    if (words.size() != 3) {
                        setError(ScriptError.COMPILE_ERROR);
                        return;
                    }
                    if (operation.equals("define")) {
                        ScriptValue value = parseConstant(words.get(2));
                        if (value == null) {
                            setError(ScriptError.COMPILE_ERROR);
                            return;
                        }
                        labels.put(words.get(1), value);
                    } else {
                        Integer target = rawRegister(words.get(2));
                        if (target == null) {
                            setError(ScriptError.COMPILE_ERROR);
                            return;
                        }
                        aliases.put(words.get(1), target);
                    }
                }
            }
            lineNumber++;
        }
    }

    public void update() {
        if (!compiled) compile();
        flushPulses();
        if (error != ScriptError.NONE) return;
        if (yield > 0) {
            yield--;
            node.savedStateChanged();
            if (yield > 0) return;
        }
        for (int iteration = 0;
                iteration < 128 && yield <= 0 && error == ScriptError.NONE;
                iteration++) {
            if (line < 0 || line >= node.instructions().size()) {
                setError(ScriptError.OUT_OF_INSTRUCTIONS);
                return;
            }
            var words = words(node.instructions().get(line++));
            node.savedStateChanged();
            if (words.isEmpty()) continue;
            var operation = words.getFirst();
            if (operation.endsWith(":") || operation.equals("define")) continue;
            IC10Instruction instruction = IC10.instructions.get(operation);
            if (instruction == null) {
                setError(ScriptError.UNRECOGNIZED_INSTRUCTION);
                return;
            }
            if (words.size() - 1 != instruction.args.size()) {
                setError(ScriptError.INCORRECT_ARGUMENT_COUNT);
                return;
            }
            var arguments = new ArrayList<ScriptOperand>(instruction.args.size());
            for (int index = 0; index < instruction.args.size(); index++) {
                ScriptOperand value =
                        argument(words.get(index + 1), instruction.args.get(index).type());
                if (error != ScriptError.NONE) return;
                arguments.add(value);
            }
            try {
                instruction.function.accept(this, new ScriptArguments(arguments));
                if (error == ScriptError.NONE) {
                    if (executedInstructions == Long.MAX_VALUE) executionCountSaturated = true;
                    else executedInstructions++;
                }
            } catch (GraphEvaluationException fault) {
                throw fault;
            } catch (EndpointRefusalException refusal) {
                switch (refusal.code()) {
                    case VM_STATE_BUDGET -> setError(ScriptError.STATE_BUDGET);
                    case DEFINITION_BUDGET -> setError(ScriptError.DEFINITION_BUDGET);
                    default -> throw refusal;
                }
                throw refusal;
            } catch (PanelFormatException refusal) {
                setError(
                        refusal.error() == EditError.LIMIT_EXCEEDED
                                ? ScriptError.STATE_BUDGET
                                : ScriptError.INCORRECT_VARIABLE);
                return;
            } catch (DataValueFormatException refusal) {
                setError(ScriptError.INCORRECT_VARIABLE);
                return;
            }
        }
    }

    private @Nullable ScriptOperand argument(String token, IC10Type type) {
        if (type == IC10Type.REGISTER) return new ScriptOperand.Register(getRegisterIndex(token));
        if (type == IC10Type.NAME) return new ScriptOperand.Text(token);
        ScriptValue value = parseValue(token);
        if (value == null) {
            setError(ScriptError.INCORRECT_VARIABLE);
            return null;
        }
        try {
            return switch (type) {
                case NUMBER ->
                        new ScriptOperand.Number(ScriptValueConversions.numberOperand(value));
                case INTEGER -> {
                    if (value instanceof ScriptValue.Integral integer) {
                        if (integer.value() < Integer.MIN_VALUE
                                || integer.value() > Integer.MAX_VALUE) {
                            setError(ScriptError.INCORRECT_VARIABLE);
                            yield null;
                        }
                        yield new ScriptOperand.Integer((int) integer.value());
                    }
                    double number = ScriptValueConversions.numberOperand(value);
                    if (number != Math.rint(number)
                            || number < Integer.MIN_VALUE
                            || number > Integer.MAX_VALUE) {
                        setError(ScriptError.INCORRECT_VARIABLE);
                        yield null;
                    }
                    yield new ScriptOperand.Integer((int) number);
                }
                case STRING -> new ScriptOperand.Text(ScriptValueConversions.textOperand(value));
                case ANY -> new ScriptOperand.Value(value);
                case REGISTER, NAME ->
                        throw new IllegalStateException("Operand was already decoded");
            };
        } catch (DataValueFormatException refusal) {
            setError(ScriptError.INCORRECT_VARIABLE);
            return null;
        }
    }
}
