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
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class PWRGeometryIndex {
    public enum Role {
        NEUTRONS,
        ASSEMBLY;
        private static final int COUNT = values().length;

        public int bit() {
            return 1 << ordinal();
        }
    }

    private final ServerLevel level;
    private final LongOpenHashSet unreadable = new LongOpenHashSet();
    private final Long2ObjectOpenHashMap<Reference2IntOpenHashMap<PWRGeometryListener>>
            chunkListeners = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<Reference2IntOpenHashMap<PWRGeometryListener>> listeners =
            new Long2ObjectOpenHashMap<>();
    private final Reference2ObjectOpenHashMap<PWRGeometryListener, LongOpenHashSet[]> reads =
            new Reference2ObjectOpenHashMap<>();

    public PWRGeometryIndex(ServerLevel level) {
        this.level = level;
    }

    public static void changed(ServerLevel level, BlockPos position) {
        var index =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                        .leafia$pwrGeometryIfPresent();
        if (index != null) index.changed(position);
    }

    public static void residency(ServerLevel level, ChunkPos chunk, boolean readable) {
        var index =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                        .leafia$pwrGeometryIfPresent();
        if (index != null) index.residency(chunk, readable);
    }

    public void replace(PWRGeometryListener listener, Role role, LongSet positions) {
        LongOpenHashSet[] owned =
                reads.computeIfAbsent(listener, key -> new LongOpenHashSet[Role.COUNT]);
        LongOpenHashSet previous = owned[role.ordinal()];
        if (previous != null)
            for (long chunk : chunks(previous)) remove(chunkListeners, chunk, listener, role.bit());
        if (previous != null)
            for (long position : previous) {
                var peers = listeners.get(position);
                int remaining = peers.getInt(listener) & ~role.bit();
                if (remaining == 0) peers.removeInt(listener);
                else peers.put(listener, remaining);
                if (peers.isEmpty()) listeners.remove(position);
            }
        LongOpenHashSet next = new LongOpenHashSet(positions);
        owned[role.ordinal()] = next;
        for (long chunk : chunks(next)) {
            var peers =
                    chunkListeners.computeIfAbsent(chunk, key -> new Reference2IntOpenHashMap<>());
            peers.put(listener, peers.getInt(listener) | role.bit());
        }
        for (long position : next) {
            var peers =
                    listeners.computeIfAbsent(position, key -> new Reference2IntOpenHashMap<>());
            peers.put(listener, peers.getInt(listener) | role.bit());
        }
        if (previous != null)
            for (long chunk : chunks(previous))
                if (!chunkListeners.containsKey(chunk)) unreadable.remove(chunk);
    }

    public void forget(PWRGeometryListener listener) {
        LongOpenHashSet[] owned = reads.remove(listener);
        if (owned == null) return;
        for (LongOpenHashSet positions : owned) {
            if (positions == null) continue;
            for (long chunk : chunks(positions)) {
                var peers = chunkListeners.get(chunk);
                if (peers != null) {
                    peers.removeInt(listener);
                    if (peers.isEmpty()) {
                        chunkListeners.remove(chunk);
                        unreadable.remove(chunk);
                    }
                }
            }
            for (long position : positions) {
                var peers = listeners.get(position);
                if (peers == null) continue;
                peers.removeInt(listener);
                if (peers.isEmpty()) listeners.remove(position);
            }
        }
    }

    private static LongOpenHashSet chunks(LongSet positions) {
        LongOpenHashSet chunks = new LongOpenHashSet();
        for (long position : positions)
            chunks.add(ChunkPos.pack(BlockPos.getX(position) >> 4, BlockPos.getZ(position) >> 4));
        return chunks;
    }

    private static void remove(
            Long2ObjectOpenHashMap<Reference2IntOpenHashMap<PWRGeometryListener>> table,
            long key,
            PWRGeometryListener listener,
            int roles) {
        var peers = table.get(key);
        int remaining = peers.getInt(listener) & ~roles;
        if (remaining == 0) peers.removeInt(listener);
        else peers.put(listener, remaining);
        if (peers.isEmpty()) table.remove(key);
    }

    public boolean readable(ChunkPos chunk) {
        return !unreadable.contains(chunk.pack());
    }

    public void residency(ChunkPos chunk, boolean readable) {
        if (readable) unreadable.remove(chunk.pack());
        var peers = chunkListeners.get(chunk.pack());
        if (peers == null) return;
        if (!readable) unreadable.add(chunk.pack());
        var snapshot = new Reference2IntOpenHashMap<>(peers);
        for (var entry : snapshot.reference2IntEntrySet()) {
            PWRGeometryListener listener = entry.getKey();
            BlockEntity owner = (BlockEntity) listener;
            var owned = ChunkUtil.chunkIfLoaded(level, owner.getBlockPos());
            if (owned == null || !ChunkUtil.resident(owner, owned) || !readable(owned.getPos())) {
                forget(listener);
                continue;
            }
            listener.pwrResidencyChanged(chunk, entry.getIntValue());
        }
    }

    public void payloadChanged(BlockPos position) {
        var peers = listeners.get(position.asLong());
        if (peers == null) return;
        var snapshot = new Reference2IntOpenHashMap<>(peers);
        for (var entry : snapshot.reference2IntEntrySet()) {
            if ((entry.getIntValue() & Role.ASSEMBLY.bit()) == 0) continue;
            PWRGeometryListener listener = entry.getKey();
            BlockEntity owner = (BlockEntity) listener;
            var chunk = ChunkUtil.chunkIfLoaded(level, owner.getBlockPos());
            if (chunk == null || !ChunkUtil.resident(owner, chunk) || !readable(chunk.getPos())) {
                forget(listener);
                continue;
            }
            listener.pwrPayloadChanged();
        }
    }

    public void changed(BlockPos position) {
        var peers = listeners.get(position.asLong());
        if (peers == null) return;
        var snapshot = new Reference2IntOpenHashMap<>(peers);
        for (var entry : snapshot.reference2IntEntrySet()) {
            PWRGeometryListener listener = entry.getKey();
            BlockEntity owner = (BlockEntity) listener;
            var chunk = ChunkUtil.chunkIfLoaded(level, owner.getBlockPos());
            if (chunk == null || !ChunkUtil.resident(owner, chunk) || !readable(chunk.getPos())) {
                forget(listener);
                continue;
            }
            listener.pwrGeometryChanged(position, entry.getIntValue());
        }
    }
}
