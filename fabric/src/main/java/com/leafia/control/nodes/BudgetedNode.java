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

package com.leafia.control.nodes;

import com.leafia.control.BudgetedState;
import com.leafia.control.ControlProblem;
import com.leafia.control.EditError;
import com.leafia.control.EditPath;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.GraphEvaluationException;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelStateLedger;
import com.leafia.control.ValueWireCost;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;

public abstract class BudgetedNode extends Node implements BudgetedState {
    private long runtimeHeapBytes;
    private long runtimeWireBytes;
    private @Nullable PanelStateLedger stateLedger;

    protected BudgetedNode(float x, float y) {
        super(x, y);
    }

    @Override
    public final ValueWireCost runtimeStateCost() {
        return runtimeHeapBytes == 0 && runtimeWireBytes == 0
                ? ValueWireCost.ZERO
                : new ValueWireCost(runtimeHeapBytes, runtimeWireBytes);
    }

    @Override
    public final void bindStateLedger(@Nullable PanelStateLedger replacement) {
        if (stateLedger == replacement) return;
        ValueWireCost cost = runtimeStateCost();
        if (replacement != null) replacement.addCost(cost);
        if (stateLedger != null) stateLedger.releaseCost(cost);
        stateLedger = replacement;
    }

    protected final void replaceRuntimeStateCost(ValueWireCost replacement) {
        if (runtimeHeapBytes == replacement.heapBytes()
                && runtimeWireBytes == replacement.wireBytes()) return;
        try {
            PanelStateLedger.requireIndividual(replacement);
            if (stateLedger != null) stateLedger.replaceCost(runtimeStateCost(), replacement);
        } catch (EndpointRefusalException refusal) {
            throw fault(refusal.code(), refusal.detail());
        }
        runtimeHeapBytes = replacement.heapBytes();
        runtimeWireBytes = replacement.wireBytes();
    }

    protected final void restoreStateField(String field, Runnable restoration) {
        try {
            restoration.run();
        } catch (GraphEvaluationException problem) {
            if (problem.code() != ControlProblem.VM_STATE_BUDGET) throw problem;
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED, EditPath.ROOT.entry(field), problem.detail());
        }
    }

    protected static ValueWireCost stateEntryHeaderCost(String key) {
        return ValueWireCost.namedEntry(key, 0, 0);
    }

    protected static ValueWireCost fixedStateCost(Consumer<CompoundTag> schema) {
        var tag = new CompoundTag();
        schema.accept(tag);
        return ValueWireCost.measure(tag).minus(ValueWireCost.EMPTY_COMPOUND);
    }
}
