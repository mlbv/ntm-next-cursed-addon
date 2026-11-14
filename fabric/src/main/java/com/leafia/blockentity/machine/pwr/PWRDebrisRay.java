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

import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public final class PWRDebrisRay implements BlockGetter {
    private static final Unreadable UNREADABLE = new Unreadable();
    private final ServerLevel level;

    private PWRDebrisRay(ServerLevel level) {
        this.level = level;
    }

    public static @Nullable BlockHitResult clip(ServerLevel level, ClipContext context) {
        try {
            return new PWRDebrisRay(level).clip(context);
        } catch (Unreadable ignored) {
            return null;
        }
    }

    static net.minecraft.world.phys.shapes.@Nullable VoxelShape outline(
            ServerLevel level, BlockPos position, BlockState state) {
        try {
            return state.getShape(new PWRDebrisRay(level), position);
        } catch (Unreadable ignored) {
            return null;
        }
    }

    public static @Nullable BlockState state(ServerLevel level, BlockPos position) {
        if (level.isOutsideBuildHeight(position)) return Blocks.AIR.defaultBlockState();
        var chunk =
                ChunkUtil.liveChunkNow(
                        level, ChunkPos.pack(position.getX() >> 4, position.getZ() >> 4));
        return chunk == null ? null : chunk.getBlockState(position);
    }

    @Override
    public BlockState getBlockState(BlockPos position) {
        var state = state(level, position);
        if (state == null) throw UNREADABLE;
        return state;
    }

    @Override
    public FluidState getFluidState(BlockPos position) {
        return getBlockState(position).getFluidState();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos position) {
        if (level.isOutsideBuildHeight(position)) return null;
        var chunk =
                ChunkUtil.liveChunkNow(
                        level, ChunkPos.pack(position.getX() >> 4, position.getZ() >> 4));
        if (chunk == null) throw UNREADABLE;
        return chunk.getBlockEntity(position);
    }

    @Override
    public int getHeight() {
        return level.getHeight();
    }

    @Override
    public int getMinY() {
        return level.getMinY();
    }

    private static final class Unreadable extends RuntimeException {
        private Unreadable() {
            super(null, null, false, false);
        }
    }
}
