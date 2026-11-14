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

package com.leafia.blockentity.machine.pwr;

import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidFlushSender;
import com.hbm.api.fluidmk2.FlushFaces;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.platform.Caps;
import com.leafia.capability.OwnedFluidPort;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class PWRFluidBlockEntity extends PWRComponentBlockEntity
        implements FluidFlushSender {
    public enum Kind {
        LOOP,
        INLET,
        OUTLET
    }

    private final Kind fluidKind;
    private final FluidFlushOutputs flush = new FluidFlushOutputs();
    private FluidTankNTM[] sending = NO_TANKS;
    private OwnedFluidPort publishedPort = OwnedFluidPort.none();

    protected PWRFluidBlockEntity(
            BlockEntityType<?> type, BlockPos position, BlockState state, Kind kind) {
        super(type, position, state);
        fluidKind = kind;
    }

    @Override
    public OwnedFluidPort port() {
        var payload = gathered();
        return payload == null
                ? rescue()
                : switch (fluidKind) {
                    case LOOP -> payload.coolant.loop;
                    case INLET -> payload.coolant.occsInput;
                    case OUTLET -> payload.coolant.occsOutput;
                };
    }

    @Override
    protected void portsChanged() {
        var payload = gathered();
        if (payload != null) {
            var tanks = payload.coolant.tanks;
            sending =
                    switch (fluidKind) {
                        case LOOP -> new FluidTankNTM[] {tanks[1], tanks[4]};
                        case INLET -> NO_TANKS;
                        case OUTLET -> new FluidTankNTM[] {tanks[7], tanks[6]};
                    };
        } else {
            var port = rescue();
            sending = new FluidTankNTM[port.tankCount()];
            for (int i = 0; i < sending.length; i++) sending[i] = port.tank(i);
        }
        flush.invalidate();
        var current = port();
        if (current != publishedPort) {
            publishedPort = current;
            if (level instanceof ServerLevel) {
                Caps.invalidateCaps(level, worldPosition);
                FluidPipeBlock.scheduleConnections(this);
            }
        }
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return sending;
    }

    @Override
    public void declareFlush(FlushLanes lanes) {
        var port = port();
        for (var tank : sending) lanes.add(port, tank, FlushFaces.sixFaces());
    }

    @Override
    public void tickServer() {
        super.tickServer();
        flush.provide((ServerLevel) level, this);
    }
}
