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

import com.hbm.handler.radio.RadioChannel;
import com.hbm.handler.radio.RadioSystem;
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.ValueType;
import com.leafia.control.ValueWireCost;
import com.leafia.control.nodes.BudgetedNode;
import com.leafia.control.types.DataValueString;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class NodeRoRReceiver extends BudgetedNode {
    private static final ValueWireCost EMPTY_STATE_COST =
            fixedStateCost(tag -> tag.putString("lastValue", ""));
    private static final ValueWireCost EMPTY_VALUE_COST = new DataValueString("").wireCost();
    public final OutputPort<DataValueString> outSignal;
    public final InputPort<DataValueString> inFrequency;

    private final Level level;
    private String lastValue = "0";

    public NodeRoRReceiver(float x, float y, Level level) {
        super(x, y);
        this.level = level;
        outSignal = output("Signal", ValueType.STRING, new DataValueString(""));
        inFrequency = input("Frequency", ValueType.STRING, new DataValueString(""));

        recalcSize();
        replaceRuntimeStateCost(stateCost(new DataValueString(lastValue)));
    }

    @Override
    public String type() {
        return "leafia_ror_receiver";
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        RadioChannel channel = RadioSystem.read(level, inFrequency.read().value());
        String value = channel == null ? lastValue : channel.text();
        DataValueString output = new DataValueString(value);
        if (!lastValue.equals(value)) {
            replaceRuntimeStateCost(stateCost(output));
            lastValue = value;
            savedStateChanged();
        }
        outSignal.publish(output);
    }

    private static ValueWireCost stateCost(DataValueString value) {
        return EMPTY_STATE_COST.plus(value.wireCost().minus(EMPTY_VALUE_COST));
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        super.readFromNBT(tag, system);
        String restored = PanelTagRead.text(tag, "lastValue", PanelLimits.MAX_TEXT_LENGTH);
        restoreStateField(
                "lastValue",
                () -> replaceRuntimeStateCost(stateCost(new DataValueString(restored))));
        lastValue = restored;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("lastValue", lastValue);
        return super.writeToNBT(tag, system);
    }
}
