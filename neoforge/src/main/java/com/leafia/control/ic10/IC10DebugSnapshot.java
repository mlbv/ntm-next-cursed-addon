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
import com.leafia.control.EditPath;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;

public record IC10DebugSnapshot(
        int maxRegister,
        int stackSize,
        Map<Integer, ScriptValue> registers,
        Map<Integer, ScriptValue> stack,
        Map<String, ScriptValue> labels,
        Map<String, Integer> aliases,
        int line,
        int yieldTicks,
        boolean compiled,
        long executedInstructions,
        boolean executionCountSaturated,
        ScriptError error) {
    public IC10DebugSnapshot {
        if (maxRegister < 0
                || stackSize < 1
                || executedInstructions < 0
                || executionCountSaturated && executedInstructions != Long.MAX_VALUE)
            throw invalid("Invalid debugger scalar state");
        registers = indexed(registers, IC10State.register_ra, maxRegister);
        if (!registers.containsKey(IC10State.register_ra)
                || !registers.containsKey(IC10State.register_sp))
            throw invalid("Debugger snapshot is missing its stack or return pointer");
        stack = indexed(stack, 0, stackSize - 1);
        labels = Collections.unmodifiableMap(new TreeMap<>(labels));
        aliases = Collections.unmodifiableMap(new TreeMap<>(aliases));
        labels.keySet().forEach(IC10DebugSnapshot::name);
        aliases.forEach(
                (name, index) -> {
                    name(name);
                    if (index < IC10State.register_ra || index > maxRegister)
                        throw invalid("Invalid debugger register alias");
                });
    }

    private static Map<Integer, ScriptValue> indexed(
            Map<Integer, ScriptValue> values, int minimum, int maximum) {
        var copy = new TreeMap<Integer, ScriptValue>();
        values.forEach(
                (index, value) -> {
                    if (index < minimum || index > maximum)
                        throw invalid("Invalid debugger storage index");
                    copy.put(index, value);
                });
        return Collections.unmodifiableMap(copy);
    }

    private static void name(String name) {
        if (name.isEmpty() || name.length() > PanelLimits.MAX_PROGRAM_LENGTH)
            throw invalid("Invalid debugger symbol name");
    }

    public static IC10DebugSnapshot from(IC10State state) {
        var stack = new LinkedHashMap<Integer, ScriptValue>();
        for (var index = 0; index < state.stackSize(); index++) {
            var value = state.stackValue(index);
            if (value != null) stack.put(index, value);
        }
        return new IC10DebugSnapshot(
                state.node.maxRegister,
                state.stackSize(),
                state.registers(),
                stack,
                state.labels(),
                state.aliases(),
                state.line(),
                state.yieldTicks(),
                state.isCompiled(),
                state.executedInstructions(),
                state.executionCountSaturated(),
                state.errorCode());
    }

    public CompoundTag encode() {
        var tag = new CompoundTag();
        tag.putInt("maxRegister", maxRegister);
        tag.putInt("stackSize", stackSize);
        tag.put("registers", encodeIndexed(registers));
        tag.put("stack", encodeIndexed(stack));
        var labels = new CompoundTag();
        this.labels.forEach((name, value) -> labels.put(name, ScriptValueCodec.encode(value)));
        tag.put("labels", labels);
        var aliases = new CompoundTag();
        this.aliases.forEach(aliases::putInt);
        tag.put("aliases", aliases);
        tag.putInt("line", line);
        tag.putInt("yield", yieldTicks);
        tag.putBoolean("compiled", compiled);
        tag.putLong("executed", executedInstructions);
        tag.putBoolean("saturated", executionCountSaturated);
        tag.putByte("error", error.id());
        return tag;
    }

    private static CompoundTag encodeIndexed(Map<Integer, ScriptValue> values) {
        var tag = new CompoundTag();
        values.forEach(
                (index, value) -> tag.put(Integer.toString(index), ScriptValueCodec.encode(value)));
        return tag;
    }

    public static IC10DebugSnapshot decode(CompoundTag tag) {
        if (!tag.keySet()
                .equals(
                        Set.of(
                                "maxRegister",
                                "stackSize",
                                "registers",
                                "stack",
                                "labels",
                                "aliases",
                                "line",
                                "yield",
                                "compiled",
                                "executed",
                                "saturated",
                                "error"))) throw invalid("Invalid debugger fields");
        var labels = new LinkedHashMap<String, ScriptValue>();
        var encodedLabels = tag.getCompound("labels").orElseThrow();
        for (var name : encodedLabels.keySet()) {
            name(name);
            labels.put(name, ScriptValueCodec.decode(encodedLabels.get(name)));
        }
        var aliases = new LinkedHashMap<String, Integer>();
        var encodedAliases = tag.getCompound("aliases").orElseThrow();
        for (var entry : encodedAliases.entrySet()) {
            name(entry.getKey());
            if (!(entry.getValue() instanceof IntTag index))
                throw invalid("Invalid debugger alias value");
            aliases.put(entry.getKey(), index.value());
        }
        return new IC10DebugSnapshot(
                integer(tag, "maxRegister"),
                integer(tag, "stackSize"),
                decodeIndexed(tag.getCompound("registers").orElseThrow()),
                decodeIndexed(tag.getCompound("stack").orElseThrow()),
                labels,
                aliases,
                integer(tag, "line"),
                integer(tag, "yield"),
                bool(tag, "compiled"),
                longValue(tag, "executed"),
                bool(tag, "saturated"),
                ScriptError.fromId(byteValue(tag, "error")));
    }

    private static int integer(CompoundTag tag, String key) {
        if (!(tag.get(key) instanceof IntTag value))
            throw invalid("Invalid debugger integer: " + key);
        return value.value();
    }

    private static long longValue(CompoundTag tag, String key) {
        if (!(tag.get(key) instanceof LongTag value))
            throw invalid("Invalid debugger counter: " + key);
        return value.value();
    }

    private static byte byteValue(CompoundTag tag, String key) {
        if (!(tag.get(key) instanceof ByteTag value))
            throw invalid("Invalid debugger byte: " + key);
        return value.value();
    }

    private static boolean bool(CompoundTag tag, String key) {
        var value = byteValue(tag, key);
        if (value != 0 && value != 1) throw invalid("Invalid debugger boolean: " + key);
        return value == 1;
    }

    private static Map<Integer, ScriptValue> decodeIndexed(CompoundTag tag) {
        var values = new LinkedHashMap<Integer, ScriptValue>();
        for (var entry : tag.entrySet()) {
            int index;
            try {
                index = Integer.parseInt(entry.getKey());
            } catch (NumberFormatException invalid) {
                throw invalid("Invalid debugger storage index");
            }
            if (!Integer.toString(index).equals(entry.getKey()))
                throw invalid("Non-canonical debugger storage index");
            values.put(index, ScriptValueCodec.decode(entry.getValue()));
        }
        return values;
    }

    private static PanelFormatException invalid(String message) {
        return new PanelFormatException(
                EditError.INVALID_VALUE, EditPath.of(EditPath.Field.PROGRAM), message);
    }
}
