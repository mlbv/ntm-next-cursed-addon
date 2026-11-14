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

package com.leafia.blocks.network;

import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.leafia.blockentity.network.FFPumpBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FFPumpBlock extends FFUtilityBlock implements CapabilityBlock {
    public FFPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new FFPumpBlockEntity(position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.FF_PUMP)
                .fluidIn()
                .fluidOut()
                .selfProvided()
                .fluidFaces(
                        FFPumpBlockEntity.class,
                        (owner, face) ->
                                FFUtilityBlock.nativeAxis(owner.getBlockState(), face.side()));
    }

    @java.lang.Override
    protected void neighborChanged(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.Level level,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.Block neighborBlock,
            net.minecraft.world.level.redstone.Orientation orientation,
            boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        net.minecraft.world.level.block.entity.BlockEntity hbm$be = level.getBlockEntity(pos);
        if (hbm$be instanceof FFPumpBlockEntity) {
            ((FFPumpBlockEntity) hbm$be).refreshNativeNeighbors();
            ((FFPumpBlockEntity) hbm$be).refreshConductorBehind();
            ((FFPumpBlockEntity) hbm$be).refreshConductorAhead();
        }
    }

    @java.lang.Override
    protected void onPlace(
            net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.Level level,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.state.BlockState oldState,
            boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        net.minecraft.world.level.block.entity.BlockEntity hbm$be = level.getBlockEntity(pos);
        if (hbm$be instanceof FFPumpBlockEntity) {
            ((FFPumpBlockEntity) hbm$be).refreshNativeNeighbors();
            ((FFPumpBlockEntity) hbm$be).refreshConductorBehind();
            ((FFPumpBlockEntity) hbm$be).refreshConductorAhead();
        }
    }
}
