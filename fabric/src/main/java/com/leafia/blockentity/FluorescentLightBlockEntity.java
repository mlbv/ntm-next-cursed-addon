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

package com.leafia.blockentity;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.util.ChunkUtil;
import com.hbm.util.TickPhase;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.generic.FluorescentLightBlock;
import com.leafia.blocks.generic.LightEmitterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class FluorescentLightBlockEntity extends BlockEntity
        implements BlockEntityTicks, EnergyHandler {
    public static final long CAPACITY = 2;
    public static final int CONSUMPTION_PERIOD = 6;
    private long power;
    private boolean refreshLight = true;
    private boolean columnsAttached;
    private Direction columnsFacing;

    public FluorescentLightBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.LIGHT_UNLIT.get(), pos, state);
    }

    @Override
    public void tickServer() {
        boolean lit = power > 0;
        if (power > 0 && TickPhase.every(this, CONSUMPTION_PERIOD)) setPower(power - 1);
        if (getBlockState().getValue(FluorescentLightBlock.LIT) == lit && !refreshLight) return;
        refreshLight = false;
        publishLighting(lit);
    }

    public void refreshLighting() {
        publishLighting(getBlockState().getValue(FluorescentLightBlock.LIT));
    }

    private void publishLighting(boolean lit) {
        BlockState state = getBlockState();
        ServerLevel server = (ServerLevel) level;
        Direction sideways = state.getValue(FluorescentLightBlock.FACING).getClockWise();
        for (int offset = -1; offset <= 1; offset++) {
            BlockPos cell = worldPosition.relative(sideways, offset);
            BlockState member = ChunkUtil.blockStateIfLoaded(server, cell);
            if (member != null
                    && member.is(state.getBlock())
                    && member.getValue(FluorescentLightBlock.LIT) != lit)
                server.setBlock(
                        cell,
                        member.setValue(FluorescentLightBlock.LIT, lit),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        for (int offset = -1; offset <= 1; offset++)
            LightEmitterBlock.updateColumn(server, worldPosition.relative(sideways, offset), lit);
    }

    public void attachColumns() {
        if (columnsAttached
                && columnsFacing == getBlockState().getValue(FluorescentLightBlock.FACING)) return;
        detachColumns();
        FluorescentLightColumns.attach((ServerLevel) level, worldPosition, getBlockState());
        columnsFacing = getBlockState().getValue(FluorescentLightBlock.FACING);
        columnsAttached = true;
    }

    public void detachColumns() {
        if (!columnsAttached) return;
        FluorescentLightColumns.detach(
                (ServerLevel) level,
                worldPosition,
                getBlockState().setValue(FluorescentLightBlock.FACING, columnsFacing));
        columnsAttached = false;
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public long getMaxPower() {
        return CAPACITY;
    }

    @Override
    public void setPower(long value) {
        if (value < 0 || value > CAPACITY)
            throw new IllegalArgumentException("Fluorescent light power outside its buffer");
        if (power == value) return;
        power = value;
        setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        power = input.getLongOr("power", 0);
        if (power < 0 || power > CAPACITY)
            throw new IllegalArgumentException("Invalid fluorescent light power");
        refreshLight = true;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("power", power);
    }
}
