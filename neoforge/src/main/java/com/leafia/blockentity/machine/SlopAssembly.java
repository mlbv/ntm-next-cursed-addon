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
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

public final class SlopAssembly {
    private static final long[] NONE = new long[0];
    private final Long2IntOpenHashMap cells = new Long2IntOpenHashMap(),
            chunks = new Long2IntOpenHashMap();
    private long[] owners = new long[256];
    private int[] next = new int[256];
    private int size, free = -1;

    private SlopAssembly() {
        cells.defaultReturnValue(-1);
        chunks.defaultReturnValue(-1);
    }

    private static SlopAssembly of(ServerLevel server) {
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$slopAssembly();
        if (index == null)
            ((com.leafia.extprop.CursedLevelState) (server))
                    .leafia$slopAssembly(index = new SlopAssembly());
        return index;
    }

    static void attach(SlopBlockEntity core) {
        var index = of((ServerLevel) core.getLevel());
        var used = new LongOpenHashSet();
        long owner = core.getBlockPos().asLong();
        Direction facing = core.facing();
        core.indexedFacing = facing;
        SlopShape.visit(
                core.getBlockPos(),
                facing,
                (position, role) -> {
                    index.insert(index.cells, position.asLong(), owner);
                    used.add(ChunkPos.pack(position));
                });
        for (long chunk : used) index.insert(index.chunks, chunk, owner);
        core.refreshStructure();
    }

    static void detach(SlopBlockEntity core) {
        if (core.indexedFacing == null) return;
        var server = (ServerLevel) core.getLevel();
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$slopAssembly();
        var used = new LongOpenHashSet();
        long owner = core.getBlockPos().asLong();
        Direction facing = core.indexedFacing;
        core.indexedFacing = null;
        SlopShape.visit(
                core.getBlockPos(),
                facing,
                (position, role) -> {
                    index.remove(index.cells, position.asLong(), owner);
                    used.add(ChunkPos.pack(position));
                });
        for (long chunk : used) index.remove(index.chunks, chunk, owner);
    }

    public static void changed(ServerLevel server, BlockPos position) {
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$slopAssembly();
        if (index == null) return;
        for (long owner : index.snapshot(index.cells, position.asLong()))
            if (ChunkUtil.blockEntityIfLoaded(server, BlockPos.of(owner))
                    instanceof SlopBlockEntity core) {
                if (core.indexedFacing != core.facing()) {
                    detach(core);
                    attach(core);
                } else core.refreshStructure();
            }
    }

    public static void chunkReadabilityChanged(ServerLevel server, long chunk, boolean readable) {
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$slopAssembly();
        if (index == null) return;
        for (long owner : index.snapshot(index.chunks, chunk))
            if (ChunkUtil.blockEntityIfLoaded(server, BlockPos.of(owner))
                    instanceof SlopBlockEntity core) {
                if (readable) core.refreshStructure();
                else core.unreadable();
            }
    }

    private void insert(Long2IntOpenHashMap heads, long key, long owner) {
        int head = heads.get(key);
        for (int node = head; node != -1; node = next[node]) if (owners[node] == owner) return;
        int node;
        if (free != -1) {
            node = free;
            free = next[node];
        } else {
            node = size++;
            if (node == owners.length) {
                owners = Arrays.copyOf(owners, owners.length * 2);
                next = Arrays.copyOf(next, next.length * 2);
            }
        }
        owners[node] = owner;
        next[node] = head;
        heads.put(key, node);
    }

    private void remove(Long2IntOpenHashMap heads, long key, long owner) {
        int previous = -1;
        for (int node = heads.get(key); node != -1; node = next[node]) {
            if (owners[node] == owner) {
                if (previous == -1) {
                    if (next[node] == -1) heads.remove(key);
                    else heads.put(key, next[node]);
                } else next[previous] = next[node];
                next[node] = free;
                free = node;
                return;
            }
            previous = node;
        }
    }

    private long[] snapshot(Long2IntOpenHashMap heads, long key) {
        int head = heads.get(key);
        if (head == -1) return NONE;
        int count = 0;
        for (int node = head; node != -1; node = next[node]) count++;
        var result = new long[count];
        int at = 0;
        for (int node = head; node != -1; node = next[node]) result[at++] = owners[node];
        return result;
    }
}
