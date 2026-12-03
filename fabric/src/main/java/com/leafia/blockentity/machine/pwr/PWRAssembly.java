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
import com.hbm.util.Frame;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import org.jspecify.annotations.Nullable;

import static com.leafia.blockentity.machine.pwr.PWRComponentBlockEntity.Status;

final class PWRAssembly {
    @Frame
    private static final Set<ServerLevel> BUSY = Collections.newSetFromMap(new IdentityHashMap<>());

    private record Owned(PWRComponentBlockEntity carrier, PWRStorage payload) {}

    private PWRAssembly() {}

    static void getDebugInfo(PWRComponentBlockEntity trigger) {
        getDebugInfo(trigger, null);
    }

    static void getDebugInfo(PWRComponentBlockEntity trigger, @Nullable BlockPos forcedOwner) {
        ServerLevel level = (ServerLevel) trigger.getLevel();
        if (!BUSY.add(level)) return;
        try {
            getDebugInfo(level, trigger, forcedOwner);
        } finally {
            BUSY.remove(level);
        }
    }

    private static void getDebugInfo(
            ServerLevel level, PWRComponentBlockEntity trigger, @Nullable BlockPos forcedOwner) {
        var topology = PWRTopology.scan(new PWRTopologyView(level), trigger.getBlockPos());
        List<PWRComponentBlockEntity> parts = new ArrayList<>(), candidates = new ArrayList<>();
        List<Owned> owners = new ArrayList<>();
        var reads = new LongOpenHashSet(topology.readPositions());
        boolean unreadable = !topology.complete();
        for (long position : topology.members()) {
            var part = PWRComponentBlockEntity.loaded(level, BlockPos.of(position));
            if (part == null) {
                if (topology.candidates().contains(position)) unreadable = true;
                continue;
            }
            parts.add(part);
            if (topology.candidates().contains(position)
                    && (forcedOwner == null || forcedOwner.equals(part.getBlockPos())))
                candidates.add(part);
            for (var payload : part.payloads()) owners.add(new Owned(part, payload));
            if (part.ownerPosition != null) {
                reads.add(part.ownerPosition.asLong());
                var chunk = ChunkUtil.chunkIfLoaded(level, part.ownerPosition);
                var index =
                        ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                                .leafia$pwrGeometry();
                if (chunk == null
                        || !index.readable(chunk.getPos())
                        || !chunk.getFullStatus().isOrAfter(FullChunkStatus.FULL))
                    unreadable = true;
            }
        }
        if (!parts.contains(trigger)) parts.add(trigger);
        for (var part : parts)
            ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                    .leafia$pwrGeometry()
                    .replace(part, PWRGeometryIndex.Role.ASSEMBLY, reads);
        if (unreadable) {
            refuse(parts, topology, Status.UNREADABLE);
            return;
        }
        if (candidates.isEmpty()) {
            refuse(parts, topology, Status.NO_OWNER);
            return;
        }
        boolean substantive = owners.stream().anyMatch(owner -> !owner.payload.pristine());
        if (substantive) owners.removeIf(owner -> owner.payload.pristine());
        candidates.sort((a, b) -> a.getBlockPos().compareTo(b.getBlockPos()));
        owners.sort((a, b) -> a.carrier.getBlockPos().compareTo(b.carrier.getBlockPos()));
        var elected = candidates.getFirst();
        for (var existing : owners)
            if (candidates.contains(existing.carrier)) {
                elected = existing.carrier;
                break;
            }
        PWRStorage payload =
                owners.isEmpty()
                        ? PWRStorage.freshFor(elected)
                        : owners.size() == 1 && owners.getFirst().carrier == elected
                                ? owners.getFirst().payload
                                : owners.getFirst().payload.copyTo(elected);
        for (int index = 1; index < owners.size(); index++)
            if (!payload.mergeFrom(owners.get(index).payload)) {
                refuse(parts, topology, Status.INCOMPATIBLE);
                return;
            }
        if (!payload.coolant.getDebugInfo(
                topology.channels().size(),
                topology.conductors(),
                topology.fuels().size(),
                topology.toughness())) {
            refuse(parts, topology, Status.CAPACITY);
            return;
        }
        elected.publish(elected.getBlockPos(), payload, Status.FORMED, topology);
        payload.activate();
        for (var part : parts)
            if (part != elected) part.publish(elected.getBlockPos(), null, Status.FORMED, topology);
        for (var part : parts) part.portsChanged();
    }

    static void retire(PWRComponentBlockEntity removed) {
        var payloads = removed.payloads();
        if (payloads.isEmpty()) return;
        ServerLevel level = (ServerLevel) removed.getLevel();
        var members = new LongOpenHashSet();
        if (removed.topology != null) members.addAll(removed.topology.members());
        else
            for (var direction : Direction.VALUES)
                members.addAll(
                        PWRTopology.scan(
                                        new PWRTopologyView(level),
                                        removed.getBlockPos().relative(direction))
                                .members());
        PWRComponentBlockEntity successor = null;
        for (long position : members) {
            var candidate = PWRComponentBlockEntity.loaded(level, BlockPos.of(position));
            if (candidate == null || candidate == removed) continue;
            if (successor == null || candidate.getBlockPos().compareTo(successor.getBlockPos()) < 0)
                successor = candidate;
        }
        if (successor != null) {
            List<PWRStorage> copies = new ArrayList<>();
            for (var payload : payloads) copies.add(payload.copyTo(successor));
            removed.clearPayloads();
            if (successor.payloads().stream().allMatch(PWRStorage::pristine))
                successor.clearPayloads();
            for (var payload : copies) successor.retain(payload);
            return;
        }
        removed.clearPayloads();
        for (var payload : payloads)
            for (int slot = 0; slot < payload.getContainerSize(); slot++) {
                var stack = payload.removeItemNoUpdate(slot);
                if (stack.isEmpty()) continue;
                Containers.dropItemStack(
                        level,
                        removed.getBlockPos().getX(),
                        removed.getBlockPos().getY(),
                        removed.getBlockPos().getZ(),
                        stack);
            }
    }

    private static void refuse(
            List<PWRComponentBlockEntity> parts, PWRTopology.Result topology, Status status) {
        for (var part : parts) part.publish(part.ownerPosition, part.storage, status, topology);
    }
}
