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

import com.hbm.blockentity.ChunkPublication;
import com.hbm.blockentity.processing.ArcWelderBlockEntity;
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.util.ChunkUtil;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class WelderWetness {
    private final Long2ObjectOpenHashMap<ReferenceOpenHashSet<ArcWelderBlockEntity>> chunks =
            new Long2ObjectOpenHashMap<>();
    private final LongOpenHashSet unreadable = new LongOpenHashSet();

    private WelderWetness() {}

    public static void attach(ServerLevel level, ArcWelderBlockEntity welder) {
        register(level, welder);
        ForeignBridges.of(welder).bind(new Indexed(welder));
    }

    private record Indexed(ArcWelderBlockEntity welder) implements Binding {
        @Override
        public void sever() {
            remove((ServerLevel) welder.getLevel(), welder);
        }

        @Override
        public void rearm(BlockEntity be) {
            register((ServerLevel) welder.getLevel(), welder);
        }
    }

    private static void register(ServerLevel level, ArcWelderBlockEntity welder) {
        var wetness = ((com.leafia.extprop.CursedLevelState) (level)).leafia$welderWetness();
        if (wetness == null)
            ((com.leafia.extprop.CursedLevelState) (level))
                    .leafia$welderWetness(wetness = new WelderWetness());
        BlockPos core = welder.getBlockPos();
        for (int x = (core.getX() - 2) >> 4; x <= (core.getX() + 2) >> 4; x++)
            for (int z = (core.getZ() - 2) >> 4; z <= (core.getZ() + 2) >> 4; z++)
                wetness.chunks
                        .computeIfAbsent(ChunkPos.pack(x, z), key -> new ReferenceOpenHashSet<>())
                        .add(welder);
        refresh(level, wetness, welder, Long.MIN_VALUE);
    }

    private static void remove(ServerLevel level, ArcWelderBlockEntity welder) {
        var wetness = ((com.leafia.extprop.CursedLevelState) (level)).leafia$welderWetness();
        if (wetness == null) return;
        BlockPos core = welder.getBlockPos();
        for (int x = (core.getX() - 2) >> 4; x <= (core.getX() + 2) >> 4; x++)
            for (int z = (core.getZ() - 2) >> 4; z <= (core.getZ() + 2) >> 4; z++) {
                long key = ChunkPos.pack(x, z);
                var peers = wetness.chunks.get(key);
                if (peers != null) {
                    peers.remove(welder);
                    if (peers.isEmpty()) wetness.chunks.remove(key);
                }
            }
        if (wetness.chunks.isEmpty()) wetness.unreadable.clear();
    }

    public static void changed(ServerLevel level, BlockPos pos) {
        var wetness = ((com.leafia.extprop.CursedLevelState) (level)).leafia$welderWetness();
        if (wetness == null) return;
        var peers = wetness.chunks.get(ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4));
        if (peers == null) return;
        for (var welder : peers) {
            BlockPos core = welder.getBlockPos();
            if (Math.abs(pos.getX() - core.getX()) <= 2
                    && Math.abs(pos.getZ() - core.getZ()) <= 2
                    && pos.getY() >= core.getY()
                    && pos.getY() <= core.getY() + 2)
                refresh(level, wetness, welder, Long.MIN_VALUE);
        }
    }

    public static void changed(
            ServerLevel level, BlockPos pos, BlockState before, BlockState after) {
        if (before.getFluidState().is(FluidTags.WATER) != after.getFluidState().is(FluidTags.WATER))
            changed(level, pos);
    }

    public static void residency(ServerLevel level, ChunkPos pos, boolean readable) {
        var wetness = ((com.leafia.extprop.CursedLevelState) (level)).leafia$welderWetness();
        if (wetness == null) return;
        var peers = wetness.chunks.get(pos.pack());
        if (peers == null) return;
        if (readable) wetness.unreadable.remove(pos.pack());
        else wetness.unreadable.add(pos.pack());
        for (var welder : peers)
            refresh(level, wetness, welder, readable ? Long.MIN_VALUE : pos.pack());
    }

    private static void refresh(
            ServerLevel level, WelderWetness wetness, ArcWelderBlockEntity welder, long excluded) {
        BlockPos core = welder.getBlockPos();
        var cursor = new BlockPos.MutableBlockPos();
        boolean water = false;
        search:
        for (int x = -2; x <= 2; x++)
            for (int y = 0; y <= 2; y++)
                for (int z = -2; z <= 2; z++) {
                    cursor.setWithOffset(core, x, y, z);
                    long key = ChunkPos.pack(cursor.getX() >> 4, cursor.getZ() >> 4);
                    if (key == excluded || wetness.unreadable.contains(key)) continue;
                    var chunk = ChunkUtil.chunkIfLoaded(level, cursor);
                    if (chunk != null
                            && (chunk.getFullStatus().isOrAfter(FullChunkStatus.FULL)
                                    || ChunkPublication.publishing(level, cursor))
                            && chunk.getBlockState(cursor).getFluidState().is(FluidTags.WATER)) {
                        water = true;
                        break search;
                    }
                }
        ((com.leafia.blockentity.machine.WetWelder) (welder)).leafia$waterNearby(water);
    }
}
