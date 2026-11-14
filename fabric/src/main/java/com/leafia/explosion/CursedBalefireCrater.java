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

package com.leafia.explosion;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.spiral.ExplosionColumnProcessor;
import com.hbm.explosion.spiral.SpiralExplosion;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.generic.BaleoniteBlock;
import com.leafia.inventory.fluid.CoriumReactions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class CursedBalefireCrater implements ExplosionColumnProcessor {
    private final long[] held = new long[9];
    private int heldCount;
    private long window;

    public boolean ready(SpiralExplosion sweep, int x, int z) {
        if (!(sweep.getLevel() instanceof ServerLevel server)
                || (int) (sweep.getRadius() - Math.sqrt(x * x + z * z)) <= 0) return true;
        int cx = (sweep.getOriginX() + x) >> 4, cz = (sweep.getOriginZ() + z) >> 4;
        long center = ChunkPos.pack(cx, cz);
        if (heldCount == 0 || window != center) {
            release(sweep);
            window = center;
            for (int nx = -1; nx <= 1; nx++)
                for (int nz = -1; nz <= 1; nz++) {
                    long chunk = ChunkPos.pack(cx + nx, cz + nz);
                    ChunkUtil.addBlastTicket(server, chunk);
                    held[heldCount++] = chunk;
                }
            ChunkUtil.flushChunkTickets(server);
        }
        for (int i = 0; i < heldCount; i++) {
            long chunk = held[i];
            var future = ChunkUtil.blastChunkFuture(server, chunk);
            if (future == null
                    || !future.isDone()
                    || ChunkUtil.liveChunkNow(server, chunk) == null
                    || server.getChunkSource()
                                    .getChunkNow(ChunkPos.getX(chunk), ChunkPos.getZ(chunk))
                            == null) return false;
        }
        return true;
    }

    public void release(SpiralExplosion sweep) {
        if (sweep.getLevel() instanceof ServerLevel server)
            for (int i = 0; i < heldCount; i++) ChunkUtil.releaseChunkAsync(server, held[i]);
        heldCount = 0;
    }

    @Override
    public Admission admit(SpiralExplosion sweep, ServerLevel level, int x, int z) {
        return ready(sweep, x, z) ? Admission.PROCEED : Admission.HOLD;
    }

    @Override
    public void completed(SpiralExplosion sweep) {
        release(sweep);
    }

    @Override
    public void column(SpiralExplosion sweep, ServerLevel level, int x, int z) {
        if (ready(sweep, x, z)) carve(sweep, level, x, z);
    }

    private static void carve(SpiralExplosion sweep, ServerLevel level, int x, int z) {
        int radius = sweep.getRadius();
        double distance = Math.sqrt(x * x + z * z);
        int amplitude = (int) (radius - distance);
        if (amplitude <= 0) return;
        int px = sweep.getOriginX() + x, pz = sweep.getOriginZ() + z;
        int y = sweep.getOriginY() + 5, start = y;
        var cursor = new BlockPos.MutableBlockPos();
        for (int scan = y; scan >= level.getMinY(); scan--) {
            cursor.set(px, scan, pz);
            var state = level.getBlockState(cursor);
            if (state.canBeReplaced())
                set(level, cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockState(cursor).isAir()) y = scan;
            else break;
        }
        int maximum = (int) (10 + radius * .25);
        int voidDepth = (int) (maximum * amplitude / radius + Math.sin(amplitude * .15 + 2) * 2);
        int upper =
                (int)
                                (start
                                        + maximum
                                                * 2.5
                                                * Math.pow(
                                                        Math.cos(distance / radius * Math.PI / 2),
                                                        .375))
                        - level.getRandom().nextInt(5);
        for (int scan = start; scan < Math.min(upper - 10, level.getMaxY()); scan++)
            set(
                    level,
                    cursor.set(px, scan, pz),
                    Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_CLIENTS);
        int depth = Math.max(y - voidDepth, level.getMinY());
        while (y > depth) {
            cursor.set(px, y, pz);
            var state = level.getBlockState(cursor);
            if (state.is(ModBlocks.BLOCK_SCHRABIDIUM_CLUSTER.get())) {
                if (level.getRandom().nextInt(10) == 0) {
                    set(
                            level,
                            cursor.above(),
                            ModBlocks.BALEFIRE.get().defaultBlockState(),
                            Block.UPDATE_ALL);
                    set(level, cursor, euphemium(state), Block.UPDATE_ALL);
                }
                return;
            }
            if (state.is(ModBlocks.CMB_BRICK_REINFORCED.get())) {
                if (level.getRandom().nextInt(10) == 0)
                    set(
                            level,
                            cursor.above(),
                            ModBlocks.BALEFIRE.get().defaultBlockState(),
                            Block.UPDATE_ALL);
                return;
            }
            set(level, cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            y--;
        }
        if (level.getRandom().nextInt(10) == 0) {
            set(
                    level,
                    cursor.set(px, depth + 1, pz),
                    ModBlocks.BALEFIRE.get().defaultBlockState(),
                    Block.UPDATE_ALL);
            var floor = cursor.set(px, y, pz);
            var state = level.getBlockState(floor);
            if (state.is(ModBlocks.BLOCK_SCHRABIDIUM_CLUSTER.get()))
                set(level, floor, euphemium(state), Block.UPDATE_ALL);
        }
        cursor.set(px, depth, pz);
        if (level.getBlockState(cursor).is(CoriumReactions.ROCK)) {
            int heat = Math.min(5, 6 * amplitude / radius);
            set(
                    level,
                    cursor,
                    CursedBlocks.BALEONITE
                            .get()
                            .defaultBlockState()
                            .setValue(BaleoniteBlock.LEVEL, heat),
                    Block.UPDATE_ALL);
        }
    }

    private static BlockState euphemium(BlockState from) {
        return ModBlocks.BLOCK_EUPHEMIUM_CLUSTER
                .get()
                .defaultBlockState()
                .setValue(BlockStateProperties.AXIS, from.getValue(BlockStateProperties.AXIS));
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state, int flags) {
        if (level.isOutsideBuildHeight(pos)) return;
        var old = level.getBlockState(pos);
        if (old == state) return;
        ChunkUtil.replaceEmptied(level, pos, state, flags);
        if ((flags & Block.UPDATE_NEIGHBORS) == 0 && level.getBlockState(pos) == state)
            ChunkUtil.dispatchRemovalHook(level, pos, old, state);
    }
}
