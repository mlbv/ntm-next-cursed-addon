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

package com.leafia.control;

import com.leafia.control.types.DataValue;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;

public final class PanelWireBudget {
    public static final ValueWireCost VARIABLE_LIMIT =
            new ValueWireCost(
                    NbtAccounter.DEFAULT_NBT_QUOTA / 2, PanelLimits.MAX_PAYLOAD_BYTES / 2);
    public static final ValueWireCost DIAGNOSTIC_LIMIT =
            new ValueWireCost(
                    NbtAccounter.DEFAULT_NBT_QUOTA / 4, PanelLimits.MAX_PAYLOAD_BYTES / 4);
    public static final ValueWireCost NETWORK_LIMIT =
            new ValueWireCost(NbtAccounter.DEFAULT_NBT_QUOTA, PanelLimits.MAX_PAYLOAD_BYTES);
    private static final long ASCII_ENTRY_BASE_HEAP =
            ValueWireCost.namedEntry("", 0, 0).heapBytes();
    private static final long ASCII_ENTRY_CHARACTER_HEAP =
            ValueWireCost.namedEntry("a", 0, 0).heapBytes() - ASCII_ENTRY_BASE_HEAP;
    private static final ValueWireCost[] RUNTIME_ENVELOPES =
            new ValueWireCost[PanelLimits.MAX_CONTROLS + 1];

    static {
        var largest =
                runtimeEnvelope(PanelLimits.MAX_CONTROLS)
                        .plus(VARIABLE_LIMIT)
                        .plus(DIAGNOSTIC_LIMIT)
                        .networkRoot();
        if (!largest.fits(NETWORK_LIMIT))
            throw new IllegalStateException(
                    "Panel runtime budgets exceed the NBT transport limits");
    }

    private PanelWireBudget() {}

    public static ValueWireCost valueEntries(Map<String, ? extends DataValue> values) {
        var result = ValueWireCost.ZERO;
        for (var entry : values.entrySet())
            result = result.plus(valueEntry(entry.getKey(), entry.getValue()));
        return result;
    }

    public static ValueWireCost valueEntry(String name, DataValue value) {
        return ValueWireCost.namedEntry(name, value.wireHeapBytes(), value.wirePayloadBytes());
    }

    public static synchronized ValueWireCost runtimeEnvelope(int controls) {
        if (controls < 0 || controls > PanelLimits.MAX_CONTROLS)
            throw new IllegalArgumentException("Invalid runtime control count");
        var cached = RUNTIME_ENVELOPES[controls];
        if (cached != null) return cached;
        var root = new CompoundTag();
        root.put("globalvars", new CompoundTag());
        root.putInt("count", controls);
        for (int index = 0; index < controls; index++) {
            var control = new CompoundTag();
            control.put("vars", new CompoundTag());
            control.put("problems", new CompoundTag());
            control.putLong("omittedProblems", 0);
            root.put("control" + index, control);
        }
        var measured = ValueWireCost.measure(root);
        RUNTIME_ENVELOPES[controls] = measured;
        return measured;
    }

    public static CompoundTag problemTag(RuntimeProblem problem) {
        var tag = new CompoundTag();
        tag.putString("node", problem.nodeId().toString());
        tag.putString("graph", problem.graph());
        tag.putString("event", problem.event());
        tag.putInt("receiver", problem.receiverIndex());
        tag.putString("code", problem.code().id());
        tag.putString("detail", problem.detail());
        return tag;
    }

    public static ValueWireCost problemEntry(int index, RuntimeProblem problem) {
        if (index < 0) throw new IllegalArgumentException("Negative runtime diagnostic index");
        return problemPayloadCost(problem).namedEntry("problem" + index);
    }

    public static ValueWireCost problemPayloadCost(RuntimeProblem problem) {
        return ValueWireCost.measure(problemTag(problem));
    }

    public static ValueWireCost problemKeySeriesCost(int count) {
        return asciiKeySeriesCost("problem", count);
    }

    public static ValueWireCost customNameKeySeriesCost(int count) {
        return asciiKeySeriesCost("var", count);
    }

    private static ValueWireCost asciiKeySeriesCost(String prefix, int count) {
        if (count < 0) throw new IllegalArgumentException("Negative indexed entry count");
        long characters = (long) prefix.length() * count;
        for (long begin = 0, end = 10, digits = 1; begin < count; begin = end, end *= 10, digits++)
            characters += (Math.min(count, end) - begin) * digits;
        return new ValueWireCost(
                ASCII_ENTRY_BASE_HEAP * count + ASCII_ENTRY_CHARACTER_HEAP * characters,
                3L * count + characters);
    }

    public static ValueWireCost runtimeExtraFields(CompoundTag controlState) {
        var result = ValueWireCost.ZERO;
        for (var entry : controlState.entrySet()) {
            switch (entry.getKey()) {
                case "vars", "problems", "omittedProblems" -> {}
                default ->
                        result =
                                result.plus(
                                        ValueWireCost.measure(entry.getValue())
                                                .namedEntry(entry.getKey()));
            }
        }
        return result;
    }

    public static void requireRuntimeShape(int controls, ValueWireCost extraFields, EditPath path) {
        if (!runtimeEnvelope(controls).plus(extraFields).networkRoot().fits(NETWORK_LIMIT))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    path,
                    "Panel runtime field layout exceeds the NBT transport limits");
    }

    public static void requireVariables(ValueWireCost proposed, EditPath path) {
        if (!proposed.fits(VARIABLE_LIMIT))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    path,
                    "Panel runtime variables exceed their aggregate NBT heap or wire budget");
    }

    public static boolean acceptsDiagnostics(ValueWireCost proposed) {
        return proposed.fits(DIAGNOSTIC_LIMIT);
    }

    public static boolean runtimeFits(
            int controls,
            ValueWireCost variables,
            ValueWireCost diagnostics,
            ValueWireCost extraFields) {
        return variables.fits(VARIABLE_LIMIT)
                && diagnostics.fits(DIAGNOSTIC_LIMIT)
                && runtimeEnvelope(controls)
                        .plus(variables)
                        .plus(diagnostics)
                        .plus(extraFields)
                        .networkRoot()
                        .fits(NETWORK_LIMIT);
    }

    public static void requireRuntime(
            int controls,
            ValueWireCost variables,
            ValueWireCost diagnostics,
            ValueWireCost extraFields) {
        requireVariables(variables, EditPath.of(EditPath.Field.VARIABLES));
        if (!acceptsDiagnostics(diagnostics))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.DOCUMENT),
                    "Panel runtime diagnostics exceed their aggregate NBT heap or wire budget");
        if (!runtimeFits(controls, variables, diagnostics, extraFields))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.DOCUMENT),
                    "Panel runtime state exceeds the NBT transport limits");
    }

    public static ValueWireCost requireNetworkTag(
            CompoundTag tag, EditPath path, long prefixBytes) {
        var measured = ValueWireCost.measure(tag);
        requireNetworkCost(measured, path, prefixBytes);
        return measured;
    }

    public static void requireNetworkCost(ValueWireCost payload, EditPath path, long prefixBytes) {
        if (!networkCostFits(payload, prefixBytes))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    path,
                    "Panel document exceeds the NBT heap quota or encoded payload limit");
    }

    public static boolean networkCostFits(ValueWireCost payload, long prefixBytes) {
        if (prefixBytes < 0)
            throw new IllegalArgumentException("Negative panel payload prefix size");
        var root = payload.networkRoot();
        return root.heapBytes() <= NETWORK_LIMIT.heapBytes()
                && prefixBytes <= NETWORK_LIMIT.wireBytes()
                && root.wireBytes() <= NETWORK_LIMIT.wireBytes() - prefixBytes;
    }
}
