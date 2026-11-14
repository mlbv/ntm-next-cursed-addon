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
import com.leafia.control.nodes.NodeOptions;
import com.leafia.control.types.DataValueBoolean;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;

public class NodePulse extends BudgetedNode {
    private static final ValueWireCost EDGE_COST =
            fixedStateCost(tag -> tag.putBoolean("wasOn", false));
    public final OutputPort<DataValueBoolean> outPulse;
    public final TruthInputPort inInput;

    public enum PulseMode {
        OFF_ON,
        ON_OFF,
        ALWAYS
    }

    private PulseMode mode = PulseMode.OFF_ON;
    private boolean wasOn;

    public NodePulse(float x, float y) {
        super(x, y);
        outPulse = output("Pulse", ValueType.BOOLEAN, new DataValueBoolean(false));
        inInput = inputTruth("Input", true);
        editorElements = 1;

        recalcSize();
        replaceRuntimeStateCost(EDGE_COST);
    }

    public PulseMode mode() {
        return mode;
    }

    public NodePulse setMode(PulseMode mode) {
        requireDetachedDefinition();
        Objects.requireNonNull(mode);
        if (this.mode != mode) {
            this.mode = mode;
            resetEvaluation();
            savedStateChanged();
        }
        return this;
    }

    @Override
    public String type() {
        return "leafia_pulse";
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        boolean value = inInput.read().value();
        boolean pulse =
                value != wasOn
                        && (mode == PulseMode.ALWAYS
                                || (value ? mode == PulseMode.OFF_ON : mode == PulseMode.ON_OFF));
        if (wasOn != value) {
            wasOn = value;
            savedStateChanged();
        }
        outPulse.publish(new DataValueBoolean(pulse));
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        super.readFromNBT(tag, system);
        wasOn = PanelTagRead.bool(tag, "wasOn");
        mode = NodeOptions.read(tag, "mode", PulseMode.class);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putBoolean("wasOn", wasOn);
        tag.putString("mode", mode.name());
        return super.writeToNBT(tag, system);
    }
}
