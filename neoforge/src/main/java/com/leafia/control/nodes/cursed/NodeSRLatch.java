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

import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelTagRead;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.ValueWireCost;
import com.leafia.control.nodes.BudgetedNode;
import com.leafia.control.types.DataValueBoolean;
import net.minecraft.nbt.CompoundTag;

public class NodeSRLatch extends BudgetedNode {
    private static final ValueWireCost LATCH_COST =
            fixedStateCost(tag -> tag.putBoolean("state", false));
    public final OutputPort<DataValueBoolean> outOutput;
    public final TruthInputPort inSet;
    public final TruthInputPort inReset;

    private boolean state;

    public NodeSRLatch(float x, float y) {
        super(x, y);
        outOutput = output("Output", ValueType.BOOLEAN, new DataValueBoolean(false));
        inSet = inputTruth("Set", false);
        inReset = inputTruth("Reset", false);

        outOutput.withFeedback(() -> new DataValueBoolean(state));
        recalcSize();
        replaceRuntimeStateCost(LATCH_COST);
    }

    @Override
    public String type() {
        return "leafia_sr_latch";
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        boolean set = inSet.read().value();
        boolean reset = inReset.read().value();
        boolean next = !reset && (set || state);
        if (state != next) {
            state = next;
            savedStateChanged();
        }
        outOutput.publish(new DataValueBoolean(state));
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        super.readFromNBT(tag, system);
        state = PanelTagRead.bool(tag, "state");
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putBoolean("state", state);
        return super.writeToNBT(tag, system);
    }
}
