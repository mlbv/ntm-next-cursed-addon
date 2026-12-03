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

package com.leafia.blockentity.machine.apr;

import com.hbm.api.energymk2.EnergyCaps;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.PowerNetwork;
import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.GraphResident;
import com.hbm.capability.ContractLink;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class APRPowerOutletBlockEntity extends BlockEntity
        implements BlockEntityTicks, EnergyHandler, GraphResident {
    private final ContractLink<APRCoreBlockEntity> core =
            new ContractLink<>(
                    (level, pos) ->
                            ChunkUtil.blockEntityIfLoaded(level, pos)
                                            instanceof APRCoreBlockEntity reactor
                                    ? reactor
                                    : null);
    private final BlockPos corePosition, outputPosition;
    private final ArrayList<EnergyHandler> flush = new ArrayList<>(1);
    private @Nullable BlockLookupCache<EnergyHandler> receiver;
    private long power;

    public APRPowerOutletBlockEntity(BlockPos position, BlockState state) {
        this(CursedBlockEntities.APR_OUTLET.get(), position, state);
    }

    public APRPowerOutletBlockEntity(BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state);
        corePosition = position.above(5);
        outputPosition = position.below();
    }

    void refreshCore() {
        core.refresh(level, corePosition);
    }

    private boolean available() {
        var owner = core.get(level, corePosition);
        if (owner != null && owner.operational()) return true;
        power = 0;
        return false;
    }

    @Override
    public void tickServer() {
        var server = (ServerLevel) level;
        var owner = core.get(server, corePosition);
        power = owner != null && owner.operational() ? owner.powerOutput() : 0;
        if (power <= 0) return;
        if (receiver == null)
            receiver = Caps.createCache(EnergyCaps.RECEIVER, server, outputPosition, Direction.UP);
        var target = receiver.find();
        if (target != null && target != this && target.canReceiveDirectly()) {
            flush.add(target);
            try {
                PowerNetwork.provideDirect(this, flush);
            } finally {
                flush.clear();
            }
        }
    }

    @Override
    public long getPower() {
        return available() ? power : 0;
    }

    @Override
    public long getMaxPower() {
        return getPower();
    }

    @Override
    public void setPower(long value) {
        power = Math.clamp(value, 0, power);
    }

    @Override
    public long getReceiveRate() {
        return 0;
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        refreshCore();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        core.release();
    }
}
