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

package com.leafia.blocks.generic;

import com.hbm.blocks.multiblock.AssembledMembers;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

public final class LightEmitterBlock extends AirBlock implements AssembledMembers.Member {
    public static final int RANGE = 8;
    private static final long UNKNOWN = MultiblockSurface.NO_CORE_TRUNCATED;
    private static final int LIGHT_UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public LightEmitterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState oldState, boolean piston) {
        super.onPlace(state, level, pos, oldState, piston);
        if (level instanceof ServerLevel server) refresh(server, pos);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block block,
            @Nullable Orientation orientation,
            boolean piston) {
        if (level instanceof ServerLevel server) refresh(server, pos);
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos pos, boolean piston) {
        super.affectNeighborsAfterRemoval(state, level, pos, piston);
        AssembledMembers.release(level, pos);
    }

    @Override
    public void verify(ServerLevel level, BlockPos pos, BlockState state, BlockPos owner) {
        refresh(level, pos);
    }

    public static void updateColumn(ServerLevel level, BlockPos fixture, boolean lit) {
        boolean clearPath = true;
        for (int depth = 1; depth <= RANGE; depth++) {
            BlockPos pos = fixture.below(depth);
            BlockState state = ChunkUtil.blockStateIfLoaded(level, pos);
            if (state == null) return;
            if (!state.isAir()) {
                clearPath = false;
                continue;
            }
            if (lit && clearPath) {
                if (!state.is(CursedBlocks.LIGHT_EMITTER.get()))
                    level.setBlock(
                            pos,
                            CursedBlocks.LIGHT_EMITTER.get().defaultBlockState(),
                            LIGHT_UPDATE);
                refreshOne(level, pos);
            } else if (state.is(CursedBlocks.LIGHT_EMITTER.get())) refreshOne(level, pos);
        }
    }

    public static void refresh(ServerLevel level, BlockPos emitter) {
        for (int depth = 0; depth < RANGE; depth++) {
            BlockPos pos = emitter.below(depth);
            BlockState state = ChunkUtil.blockStateIfLoaded(level, pos);
            if (state == null) return;
            if (state.is(CursedBlocks.LIGHT_EMITTER.get())) refreshOne(level, pos);
        }
    }

    private static void refreshOne(ServerLevel level, BlockPos pos) {
        long source = sourceOwner(level, pos);
        if (source == UNKNOWN) {
            if (AssembledMembers.owner(level, pos) == null) retire(level, pos);
            return;
        }
        if (source == MultiblockSurface.NO_CORE) retire(level, pos);
        else {
            var previous = AssembledMembers.owner(level, pos);
            if (previous == null || previous.asLong() != source)
                AssembledMembers.assemble(level, BlockPos.of(source), List.of(pos));
        }
    }

    private static void retire(ServerLevel level, BlockPos pos) {
        AssembledMembers.release(level, pos);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), LIGHT_UPDATE);
    }

    private static long sourceOwner(ServerLevel level, BlockPos emitter) {
        for (int distance = 1; distance <= RANGE; distance++) {
            BlockPos pos = emitter.above(distance);
            BlockState state = ChunkUtil.blockStateIfLoaded(level, pos);
            if (state == null) return UNKNOWN;
            if (state.getBlock() instanceof FluorescentLightBlock light) {
                long core =
                        light.isCellState(state)
                                ? MultiblockSurface.recordedCorePacked(
                                        level, pos.getX(), pos.getY(), pos.getZ())
                                : pos.asLong();
                if (!MultiblockSurface.hasCore(core)) return UNKNOWN;
                BlockState owner = ChunkUtil.blockStateIfLoaded(level, BlockPos.of(core));
                if (owner == null) return UNKNOWN;
                return owner.is(light) && owner.getValue(FluorescentLightBlock.LIT)
                        ? core
                        : MultiblockSurface.NO_CORE;
            }
            if (!state.isAir()) return MultiblockSurface.NO_CORE;
        }
        return MultiblockSurface.NO_CORE;
    }
}
