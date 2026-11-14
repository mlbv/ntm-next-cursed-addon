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

import com.hbm.platform.ServerEvents;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.generic.FluorescentLightBlock;
import com.leafia.blocks.generic.LightEmitterBlock;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public final class FluorescentLightColumns {
    private static final Map<ServerLevel, Long2ObjectOpenHashMap<LongOpenHashSet>> COLUMNS =
            new WeakHashMap<>();

    private FluorescentLightColumns() {}

    public static void init() {
        final Consumer<MinecraftServer> callback = server -> COLUMNS.clear();
        ServerEvents.STOPPING.add(callback);
        final BiConsumer<ServerLevel, LevelChunk> callback2 =
                (level, chunk) -> {
                    var columns = COLUMNS.get(level);
                    if (columns == null) return;
                    var fixtures = new LongOpenHashSet();
                    int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
                    for (int x = x0; x < x0 + 16; x++)
                        for (int z = z0; z < z0 + 16; z++) {
                            var owners = columns.get(BlockPos.asLong(x, 0, z));
                            if (owners != null) fixtures.addAll(owners);
                        }
                    fixtures.forEach((long owner) -> refresh(level, BlockPos.of(owner)));
                };
        ServerEvents.CHUNK_LOAD.add(callback2);
    }

    public static void attach(ServerLevel level, BlockPos core, BlockState state) {
        var columns = COLUMNS.computeIfAbsent(level, ignored -> new Long2ObjectOpenHashMap<>());
        Direction sideways = state.getValue(FluorescentLightBlock.FACING).getClockWise();
        for (int offset = -1; offset <= 1; offset++) {
            var cell = core.relative(sideways, offset);
            columns.computeIfAbsent(
                            BlockPos.asLong(cell.getX(), 0, cell.getZ()),
                            ignored -> new LongOpenHashSet())
                    .add(core.asLong());
        }
    }

    public static void detach(ServerLevel level, BlockPos core, BlockState state) {
        var columns = COLUMNS.get(level);
        if (columns == null) return;
        Direction sideways = state.getValue(FluorescentLightBlock.FACING).getClockWise();
        for (int offset = -1; offset <= 1; offset++) {
            var cell = core.relative(sideways, offset);
            long key = BlockPos.asLong(cell.getX(), 0, cell.getZ());
            var owners = columns.get(key);
            owners.remove(core.asLong());
            if (owners.isEmpty()) columns.remove(key);
        }
        if (columns.isEmpty()) COLUMNS.remove(level);
    }

    public static void changed(ServerLevel level, BlockPos pos) {
        var columns = COLUMNS.get(level);
        if (columns == null) return;
        var owners = columns.get(BlockPos.asLong(pos.getX(), 0, pos.getZ()));
        if (owners == null) return;
        owners.forEach(
                (long owner) -> {
                    int distance = BlockPos.getY(owner) - pos.getY();
                    if (distance > 0 && distance <= LightEmitterBlock.RANGE)
                        refresh(level, BlockPos.of(owner));
                });
        LightEmitterBlock.refresh(level, pos.below());
    }

    private static void refresh(ServerLevel level, BlockPos core) {
        if (ChunkUtil.blockEntityIfLoaded(level, core) instanceof FluorescentLightBlockEntity lamp)
            lamp.refreshLighting();
    }
}
