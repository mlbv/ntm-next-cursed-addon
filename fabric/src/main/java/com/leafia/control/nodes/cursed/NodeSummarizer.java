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

package com.leafia.control.nodes.cursed;

import com.leafia.control.ControlProblem;
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelTagRead;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.ValueWireCost;
import com.leafia.control.nodes.BudgetedNode;
import com.leafia.control.nodes.NodeOptions;
import com.leafia.control.nodes.cursed.NodeBulkQuery.CombineMethod;
import com.leafia.control.types.DataValueFloat;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;

public class NodeSummarizer extends BudgetedNode {
    private static final ValueWireCost EMPTY_STATE_COST =
            fixedStateCost(
                    tag -> {
                        tag.put("list", new ListTag());
                        tag.putInt("needle", 0);
                    });
    private static final ValueWireCost SAMPLE_COST =
            fixedStateCost(
                            tag -> {
                                var samples = new ListTag();
                                samples.add(FloatTag.valueOf(0));
                                tag.put("list", samples);
                                tag.putInt("needle", 0);
                            })
                    .minus(EMPTY_STATE_COST);

    private static ValueWireCost sampleStateCost(int samples) {
        return new ValueWireCost(
                EMPTY_STATE_COST.heapBytes() + SAMPLE_COST.heapBytes() * samples,
                EMPTY_STATE_COST.wireBytes() + SAMPLE_COST.wireBytes() * samples);
    }

    public final OutputPort<DataValueFloat> outSummary;
    public final TruthInputPort inEnable;
    public final InputPort<DataValueFloat> inNewValue;
    public final TruthInputPort inClear;
    public final InputPort<DataValueFloat> inTrimCount;

    private CombineMethod combineMethod = CombineMethod.AVERAGE;
    private float[] internalList = new float[40];
    private int needle;

    public NodeSummarizer(float x, float y) {
        super(x, y);
        outSummary = output("Summary", ValueType.NUMBER, new DataValueFloat(0));
        inEnable = inputTruth("Enable", false);
        inNewValue = input("New Value", ValueType.NUMBER, new DataValueFloat(0));
        inClear = inputTruth("Clear", false);
        inTrimCount = input("Trim Count", ValueType.NUMBER, new DataValueFloat(20));
        editorElements = 1;

        recalcSize();
        replaceRuntimeStateCost(sampleStateCost(internalList.length));
    }

    public CombineMethod combineMethod() {
        return combineMethod;
    }

    public int sampleCount() {
        return needle;
    }

    public float[] samples() {
        return internalList.clone();
    }

    public NodeSummarizer setCombineMethod(CombineMethod method) {
        requireDetachedDefinition();
        Objects.requireNonNull(method);
        if (combineMethod != method) {
            combineMethod = method;
            resetEvaluation();
            savedStateChanged();
        }
        return this;
    }

    @Override
    public String type() {
        return "leafia_summarizer";
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        float trim = inTrimCount.read().value();
        boolean enableValue = inEnable.read().value();
        boolean clear = inClear.read().value();
        boolean enabled = !clear && enableValue;
        float sample = enabled ? inNewValue.read().value() : 0;
        int length = (int) Math.max(1, Math.min(500, trim));
        float[] next =
                length != internalList.length
                        ? new float[length]
                        : clear || enabled ? internalList.clone() : internalList;
        int count = length == internalList.length ? needle : 0;
        if (clear) {
            Arrays.fill(next, 0);
            count = 0;
        } else if (enabled) {
            if (count == next.length) {
                System.arraycopy(next, 1, next, 0, next.length - 1);
                next[next.length - 1] = sample;
            } else next[count++] = sample;
        }
        DataValueFloat result = summary(next, count);
        if (needle != count || !Arrays.equals(internalList, next)) {
            replaceRuntimeStateCost(sampleStateCost(next.length));
            internalList = next;
            needle = count;
            savedStateChanged();
        }
        outSummary.publish(result);
    }

    private DataValueFloat summary(float[] samples, int count) {
        if (count == 0) return new DataValueFloat(0);
        double result =
                switch (combineMethod) {
                    case MULTIPLY -> 1;
                    case HIGHEST, LOWEST -> samples[0];
                    default -> 0;
                };
        for (int i = 0; i < count; i++)
            result =
                    switch (combineMethod) {
                        case ADD, AVERAGE -> result + samples[i];
                        case MULTIPLY -> result * samples[i];
                        case HIGHEST -> Math.max(result, samples[i]);
                        case LOWEST -> Math.min(result, samples[i]);
                    };
        if (combineMethod == CombineMethod.AVERAGE) result /= count;
        float value = (float) result;
        if (!Float.isFinite(value))
            throw fault(ControlProblem.MATH_DOMAIN, Double.toString(result));
        return new DataValueFloat(value);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("combineMethod", combineMethod.name());
        ListTag samples = new ListTag();
        for (float sample : internalList) samples.add(FloatTag.valueOf(sample));
        tag.put("list", samples);
        tag.putInt("needle", needle);
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        CombineMethod restoredMethod = NodeOptions.read(tag, "combineMethod", CombineMethod.class);
        ListTag samples = PanelTagRead.list(tag, "list");
        if (samples.isEmpty() || samples.size() > 500)
            throw new PanelFormatException("Invalid summarizer window: " + samples.size());
        float[] restored = new float[samples.size()];
        for (int index = 0; index < restored.length; index++)
            restored[index] = PanelTagRead.number(samples, index, "list");
        int restoredCount = PanelTagRead.integer(tag, "needle");
        if (restoredCount < 0 || restoredCount > restored.length)
            throw new PanelFormatException("Invalid summarizer sample count: " + restoredCount);
        super.readFromNBT(tag, system);
        restoreStateField("list", () -> replaceRuntimeStateCost(sampleStateCost(restored.length)));
        combineMethod = restoredMethod;
        internalList = restored;
        needle = restoredCount;
    }
}
