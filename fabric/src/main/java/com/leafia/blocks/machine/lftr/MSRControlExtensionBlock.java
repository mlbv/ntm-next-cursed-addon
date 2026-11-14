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

package com.leafia.blocks.machine.lftr;

import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.lftr.MSRControlBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class MSRControlExtensionBlock extends RotatedPillarBlock {
    private static final VoxelShape X = box(0, 2, 2, 16, 14, 14),
            Y = box(2, 0, 2, 14, 16, 14),
            Z = box(2, 2, 0, 14, 14, 16);

    public MSRControlExtensionBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> X;
            case Y -> Y;
            case Z -> Z;
        };
    }

    private void notifyController(BlockState state, Level level, BlockPos position) {
        for (Direction direction : Direction.VALUES) {
            if (direction.getAxis() != state.getValue(AXIS)) continue;
            BlockPos cursor = position.relative(direction);
            while (!level.isOutsideBuildHeight(cursor)) {
                BlockState adjacent = ChunkUtil.blockStateIfLoaded(level, cursor);
                if (adjacent == null) break;
                if (adjacent.is(this) && adjacent.getValue(AXIS) == direction.getAxis()) {
                    cursor = cursor.relative(direction);
                    continue;
                }
                if (ChunkUtil.blockEntityIfLoaded(level, cursor)
                        instanceof MSRControlBlockEntity control) control.geometryChanged();
                break;
            }
        }
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos position, BlockState previous, boolean moved) {
        super.onPlace(state, level, position, previous, moved);
        if (!level.isClientSide()) notifyController(state, level, position);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos position,
            Block changed,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, position, changed, orientation, moved);
        if (!level.isClientSide()) notifyController(state, level, position);
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos position, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, position, moved);
        notifyController(state, level, position);
    }
}
