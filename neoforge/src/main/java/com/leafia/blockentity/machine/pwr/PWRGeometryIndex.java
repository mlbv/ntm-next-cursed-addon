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

import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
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

    private final LongOpenHashSet unreadable = new LongOpenHashSet();
    private final Long2ObjectOpenHashMap<Reference2IntOpenHashMap<PWRGeometryListener>>
            chunkListeners = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<Reference2IntOpenHashMap<PWRGeometryListener>> listeners =
            new Long2ObjectOpenHashMap<>();
    private final Reference2ObjectOpenHashMap<PWRGeometryListener, Reads> reads =
            new Reference2ObjectOpenHashMap<>();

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
        Reads entry = reads.get(listener);
        if (entry == null) {
            reads.put(listener, entry = new Reads(listener));
            ForeignBridges.of((BlockEntity) listener).bind(entry);
        }
        LongOpenHashSet previous = entry.owned[role.ordinal()];
        LongOpenHashSet next = new LongOpenHashSet(positions);
        entry.owned[role.ordinal()] = next;
        if (entry.severed) return;
        if (previous != null) unlink(listener, role.bit(), previous);
        link(listener, role.bit(), next);
        if (previous != null) dropUnread(previous);
    }

    public void forget(PWRGeometryListener listener) {
        Reads entry = reads.remove(listener);
        if (entry == null) return;
        LongOpenHashSet[] owned = entry.owned;
        for (int role = 0; role < owned.length; role++) {
            if (owned[role] != null && !entry.severed) unlink(listener, 1 << role, owned[role]);
        }
        for (LongOpenHashSet positions : owned) {
            if (positions != null) dropUnread(positions);
        }
        ForeignBridges.of((BlockEntity) listener).unbind(entry);
    }

    private void link(PWRGeometryListener listener, int roles, LongOpenHashSet positions) {
        for (long chunk : chunks(positions)) {
            var peers =
                    chunkListeners.computeIfAbsent(chunk, key -> new Reference2IntOpenHashMap<>());
            peers.put(listener, peers.getInt(listener) | roles);
        }
        for (long position : positions) {
            var peers =
                    listeners.computeIfAbsent(position, key -> new Reference2IntOpenHashMap<>());
            peers.put(listener, peers.getInt(listener) | roles);
        }
    }

    private void unlink(PWRGeometryListener listener, int roles, LongOpenHashSet positions) {
        for (long chunk : chunks(positions)) remove(chunkListeners, chunk, listener, roles);
        for (long position : positions) remove(listeners, position, listener, roles);
    }

    private void dropUnread(LongOpenHashSet positions) {
        for (long chunk : chunks(positions))
            if (!chunkListeners.containsKey(chunk)) unreadable.remove(chunk);
    }

    private boolean live(PWRGeometryListener listener) {
        Reads entry = reads.get(listener);
        return entry != null && !entry.severed;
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
            if (live(listener)) listener.pwrResidencyChanged(chunk, entry.getIntValue());
        }
    }

    public void payloadChanged(BlockPos position) {
        var peers = listeners.get(position.asLong());
        if (peers == null) return;
        var snapshot = new Reference2IntOpenHashMap<>(peers);
        for (var entry : snapshot.reference2IntEntrySet()) {
            if ((entry.getIntValue() & Role.ASSEMBLY.bit()) == 0) continue;
            PWRGeometryListener listener = entry.getKey();
            if (live(listener)) listener.pwrPayloadChanged();
        }
    }

    public void changed(BlockPos position) {
        var peers = listeners.get(position.asLong());
        if (peers == null) return;
        var snapshot = new Reference2IntOpenHashMap<>(peers);
        for (var entry : snapshot.reference2IntEntrySet()) {
            PWRGeometryListener listener = entry.getKey();
            if (live(listener)) listener.pwrGeometryChanged(position, entry.getIntValue());
        }
    }

    private final class Reads implements Binding {
        final PWRGeometryListener listener;
        final LongOpenHashSet[] owned = new LongOpenHashSet[Role.COUNT];
        boolean severed;

        Reads(PWRGeometryListener listener) {
            this.listener = listener;
        }

        @Override
        public void sever() {
            if (severed) return;
            severed = true;
            for (int role = 0; role < owned.length; role++) {
                if (owned[role] != null) unlink(listener, 1 << role, owned[role]);
            }
        }

        @Override
        public void rearm(BlockEntity be) {
            if (!severed) return;
            severed = false;
            for (int role = 0; role < owned.length; role++) {
                if (owned[role] != null) link(listener, 1 << role, owned[role]);
            }
        }
    }
}
