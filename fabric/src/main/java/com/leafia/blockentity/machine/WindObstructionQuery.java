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

package com.leafia.blockentity.machine;

import com.hbm.util.ChunkUtil;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class WindObstructionQuery implements AutoCloseable {
    private static final ReferenceOpenHashSet<WindObstructionQuery> ACTIVE =
            new ReferenceOpenHashSet<>();

    enum Result {
        PENDING,
        CLEAR,
        OBSTRUCTED
    }

    private final ServerLevel level;
    private final BlockPos origin;
    private final double angle;
    private final LongOpenHashSet held = new LongOpenHashSet();
    private final LoadedView view = new LoadedView();
    private int ray;
    private boolean closed;
    private @Nullable Result completed;

    WindObstructionQuery(ServerLevel level, BlockPos origin, double angle) {
        this.level = level;
        this.origin = origin.immutable();
        this.angle = angle + 180;
        ACTIVE.add(this);
    }

    Result poll() {
        if (completed != null) return completed;
        if (closed) throw new IllegalStateException("Closed wind obstruction query");
        var iterator = held.iterator();
        while (iterator.hasNext()) WindChunkClaims.check(level, iterator.nextLong());
        try {
            while (ray < 2) {
                double theta = (angle + (ray == 0 ? 10 : -10)) / 180 * Math.PI;
                double dx = Math.cos(theta), dz = -Math.sin(theta);
                Vec3 start =
                        new Vec3(origin.getX() + .5, origin.getY() + 5, origin.getZ() + .5)
                                .add(dx * (.707 + .01), 0, dz * (.707 + .01));
                Vec3 end = start.add(dx * 500, .1 * 500, dz * 500);
                boolean clear =
                        BlockGetter.traverseBlocks(
                                start,
                                end,
                                this,
                                (query, pos) -> {
                                    BlockState state = view.getBlockState(pos);
                                    if (state.getCollisionShape(view, pos).isEmpty()) return null;
                                    return state.getShape(view, pos).clip(start, end, pos) == null
                                            ? null
                                            : Boolean.FALSE;
                                },
                                query -> Boolean.TRUE);
                if (clear) {
                    completed = Result.CLEAR;
                    close();
                    return completed;
                }
                ray++;
            }
            completed = Result.OBSTRUCTED;
            close();
            return completed;
        } catch (MissingChunk missing) {
            long key = ChunkPos.pack(missing.pos.getX() >> 4, missing.pos.getZ() >> 4);
            if (held.add(key)) WindChunkClaims.acquire(level, key);
            return Result.PENDING;
        }
    }

    static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) return;
        for (WindObstructionQuery query : ACTIVE.toArray(new WindObstructionQuery[0]))
            if (query.level.getServer() == server) query.poll();
    }

    static void stop(MinecraftServer server) {
        for (WindObstructionQuery query : ACTIVE.toArray(new WindObstructionQuery[0]))
            if (query.level.getServer() == server) query.close();
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        ACTIVE.remove(this);
        var iterator = held.iterator();
        while (iterator.hasNext()) WindChunkClaims.release(level, iterator.nextLong());
        held.clear();
    }

    private final class LoadedView implements BlockGetter {
        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            var chunk = ChunkUtil.chunkIfLoaded(level, pos);
            if (chunk == null) throw new MissingChunk(pos);
            return chunk.getBlockEntity(pos);
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            if (level.isOutsideBuildHeight(pos)) return Blocks.VOID_AIR.defaultBlockState();
            var chunk = ChunkUtil.chunkIfLoaded(level, pos);
            if (chunk == null) throw new MissingChunk(pos);
            return chunk.getBlockState(pos);
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinY() {
            return level.getMinY();
        }
    }

    private static final class MissingChunk extends RuntimeException {
        final BlockPos pos;

        MissingChunk(BlockPos pos) {
            super(null, null, false, false);
            this.pos = pos.immutable();
        }
    }
}
