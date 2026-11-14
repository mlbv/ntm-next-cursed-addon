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

import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelTagRead;
import com.leafia.control.ValueType;
import com.leafia.control.ValueWireCost;
import com.leafia.control.nodes.BudgetedNode;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class NodeClock extends BudgetedNode {
    private static final ValueWireCost COUNTER_COST =
            fixedStateCost(tag -> tag.putLong("counter", 0));
    public final OutputPort<DataValueBoolean> outClockSignal;
    public final InputPort<DataValueFloat> inUptime;
    public final InputPort<DataValueFloat> inDowntime;

    private final Level level;
    private long lastAdvancedTick = Long.MIN_VALUE;
    private long internalCounter;

    public NodeClock(float x, float y, Level level) {
        super(x, y);
        this.level = level;
        outClockSignal = output("Clock Signal", ValueType.BOOLEAN, new DataValueBoolean(false));
        inUptime = input("Uptime", ValueType.NUMBER, new DataValueFloat(1));
        inDowntime = input("Downtime", ValueType.NUMBER, new DataValueFloat(1));

        recalcSize();
        replaceRuntimeStateCost(COUNTER_COST);
    }

    @Override
    public String type() {
        return "leafia_clock";
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        float up = inUptime.read().value();
        float down = inDowntime.read().value();
        int uptime = (int) up;
        int downtime = (int) down;
        if (uptime <= 0) {
            outClockSignal.publish(new DataValueBoolean(false));
            return;
        }
        if (downtime <= 0) {
            outClockSignal.publish(new DataValueBoolean(true));
            return;
        }
        long serverTick = level.getServer().getTickCount();
        long next = internalCounter + (lastAdvancedTick == serverTick ? 0 : 1);
        next = Math.floorMod(next, (long) uptime + downtime);
        lastAdvancedTick = serverTick;
        if (internalCounter != next) {
            internalCounter = next;
            savedStateChanged();
        }
        outClockSignal.publish(new DataValueBoolean(internalCounter < uptime));
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        super.readFromNBT(tag, system);
        internalCounter = PanelTagRead.longValue(tag, "counter");
        if (internalCounter < 0 || internalCounter > 2L * Integer.MAX_VALUE)
            throw new PanelFormatException("Invalid clock counter");
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putLong("counter", internalCounter);
        return super.writeToNBT(tag, system);
    }
}
