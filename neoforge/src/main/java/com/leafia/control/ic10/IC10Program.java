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

import com.leafia.control.BudgetedState;
import com.leafia.control.EditError;
import com.leafia.control.EditPath.Field;
import com.leafia.control.EditPath;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.InputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelStateLedger;
import com.leafia.control.ValueWireCost;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueString;
import com.leafia.data.CursedMachineData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public final class IC10Program implements BudgetedState {
    public static final int DEFAULT_MAX_REGISTER = 64;
    public static final int DEFAULT_STACK_SIZE = 512;
    public static final String DEFAULT_SOURCE =
            """
            alias timer r0
            alias on r1

            # reset variables
            move timer 0
            move on 0

            Loop:
              # check if timer equals 3
              seq on timer 3
              s "signal" on

              # adds timer 1 and modulo by 4
              # (1mod4=1, 2mod4=2, 3mod4=3, 4mod4=0, 5mod4=1, 6mod4=2...)
              add timer timer 1
              mod timer timer 4

              # 1 second = 2 stationeers ticks
              yield
              yield
              j Loop""";
    public final IC10Host host;
    public final int maxRegister;
    public final int stackSize;
    private List<List<IC10Token>> instructions = List.of();
    private String source = "";
    private int sourceBytes;
    private DataValueComposite input = new DataValueComposite();
    private IC10State state;
    private InputPort<DataValueComposite> graphInput;
    private BlockEntity savedOwner;
    private boolean evaluating;
    private boolean savedMutation;

    private record Source(String text, List<List<IC10Token>> instructions, int bytes) {}

    public IC10Program(IC10Host host) {
        this(
                host,
                DEFAULT_SOURCE,
                CursedMachineData.IC10_MAX_REGISTER_INDEX.get(),
                CursedMachineData.IC10_MAX_STACK_SIZE.get());
    }

    public IC10Program(IC10Host host, String source) {
        this(
                host,
                source,
                CursedMachineData.IC10_MAX_REGISTER_INDEX.get(),
                CursedMachineData.IC10_MAX_STACK_SIZE.get());
    }

    public IC10Program(IC10Host host, String source, int maxRegister, int stackSize) {
        if (maxRegister < 0 || stackSize < 1) throw new PanelFormatException("Invalid IC10 limits");
        this.host = host;
        this.maxRegister = maxRegister;
        this.stackSize = stackSize;
        replaceSource(source);
    }

    public static CompoundTag initialStateTag() {
        return IC10State.initialTag();
    }

    public List<List<IC10Token>> instructions() {
        return instructions;
    }

    public IC10State state() {
        return state;
    }

    public DataValueComposite input() {
        return input;
    }

    public void setInput(DataValueComposite input) {
        this.input = input;
    }

    public String source() {
        return source;
    }

    public int sourceLength() {
        return source.length();
    }

    public int sourceByteLength() {
        return sourceBytes;
    }

    public void setSource(String replacement) {
        requireDetachedConfiguration();
        boolean changed = !source.equals(replacement) || !state.isInitial();
        replaceSource(replacement);
        if (changed) savedStateChanged();
    }

    private void requireDetachedConfiguration() {
        if (state.hasStateLedger())
            throw new IllegalStateException(
                    "Managed program configuration is replaced through validated panel definitions");
    }

    private static Source parseSource(String source) {
        int bytes = IC10Source.byteLength(source);
        var lines = new ArrayList<List<IC10Token>>();
        for (var line : source.split("\r\n|\r|\n", -1)) lines.add(parseLine(line));
        return new Source(source, List.copyOf(lines), bytes);
    }

    private void installSource(Source replacement) {
        source = replacement.text();
        instructions = replacement.instructions();
        sourceBytes = replacement.bytes();
    }

    private void replaceSource(String replacement) {
        var parsed = parseSource(replacement);
        var replacementState = new IC10State(this);
        replacementState.replaceBudgetFrom(state);
        installSource(parsed);
        state = replacementState;
    }

    public void reset() {
        boolean changed = !state.isInitial();
        var replacement = new IC10State(this);
        replacement.replaceBudgetFrom(state);
        state = replacement;
        if (changed) savedStateChanged();
    }

    public void bindOwner(BlockEntity owner) {
        state.bindStateLedger(owner == null ? null : host.stateLedger());
        savedOwner = owner;
    }

    @Override
    public ValueWireCost runtimeStateCost() {
        return state.runtimeStateCost();
    }

    @Override
    public void bindStateLedger(@Nullable PanelStateLedger ledger) {
        state.bindStateLedger(ledger);
    }

    public void update() {
        evaluating = true;
        savedMutation = false;
        try {
            state.update();
        } finally {
            evaluating = false;
            if (savedMutation) markSavedOwner();
            savedMutation = false;
        }
    }

    void savedStateChanged() {
        if (evaluating) savedMutation = true;
        else markSavedOwner();
    }

    private void markSavedOwner() {
        if (savedOwner != null) savedOwner.getLevel().blockEntityChanged(savedOwner.getBlockPos());
    }

    public void update(InputPort<DataValueComposite> graphInput) {
        this.graphInput = graphInput;
        try {
            update();
        } finally {
            this.graphInput = null;
        }
    }

    public DataValue input(String key) {
        var value = graphInput == null ? input : graphInput.readFresh();
        return value.find(key).orElseGet(() -> new DataValueString(""));
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putByteArray("compressed", IC10Source.encode(source));
        tag.put("state", state.serialize());
        return tag;
    }

    public void readFromNBT(CompoundTag tag) {
        requireDetachedConfiguration();
        var replacement =
                parseSource(
                        IC10Source.decode(
                                tag.getByteArray("compressed")
                                        .orElseThrow(
                                                () ->
                                                        new PanelFormatException(
                                                                "Missing compressed IC10 source"))));
        var replacementState = new IC10State(this);
        replacementState.deserialize(
                tag.getCompound("state")
                        .orElseThrow(() -> new PanelFormatException("Missing IC10 state")));
        try {
            replacementState.replaceBudgetFrom(state);
        } catch (EndpointRefusalException refusal) {
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(Field.PROGRAM),
                    "Saved IC10 state exceeds the panel runtime byte limit",
                    refusal);
        }
        installSource(replacement);
        state = replacementState;
    }

    public static List<IC10Token> parseLine(String source) {
        var tokens = new ArrayList<IC10Token>();
        int cursor = 0;
        while (cursor < source.length()) {
            int begin = cursor;
            if (source.charAt(cursor) == ' ' || source.charAt(cursor) == '\t') {
                char character = source.charAt(cursor);
                while (cursor < source.length() && source.charAt(cursor) == character) cursor++;
                tokens.add(new IC10Token.Whitespace(character, cursor - begin));
            } else if (source.charAt(cursor) == '#') {
                tokens.add(new IC10Token.Word("#"));
                if (cursor + 1 < source.length())
                    tokens.add(new IC10Token.Word(source.substring(cursor + 1)));
                break;
            } else {
                boolean quoted = false;
                while (cursor < source.length()) {
                    char character = source.charAt(cursor);
                    if (quoted && character == '\\' && cursor + 1 < source.length()) {
                        cursor += 2;
                        continue;
                    }
                    if (character == '"') quoted = !quoted;
                    if ((character == ' ' || character == '\t') && !quoted) break;
                    cursor++;
                }
                tokens.add(new IC10Token.Word(source.substring(begin, cursor)));
            }
        }
        return List.copyOf(tokens);
    }
}
