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

package com.leafia.blockentity.network;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.platform.BlockLookupCache;
import com.hbm.uninos.graph.Distribution;
import com.hbm.uninos.graph.EdgeFaces;
import com.hbm.uninos.graph.GraphNode;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.hbm.util.ChunkUtil;
import com.mojang.datafixers.util.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

public final class SPKNetwork {
    private static final LevelNodeGraph.FaceProbe<Unit> PROBE = SPKNetwork::present;
    private static final Distribution.Apply<SPKReceiver> COMMIT =
            (receiver, offered) -> accepted(receiver, offered, false);
    private static final Distribution.Apply<SPKReceiver> SIMULATE =
            (receiver, offered) -> accepted(receiver, offered, true);

    private SPKNetwork() {}

    private static final class State {
        final Distribution.Bucket<SPKReceiver> receivers = new Distribution.Bucket<>();
        final Distribution.Bucket<SPKReceiver>[] tiers;
        final Distribution.IdentitySet<SPKReceiver> seen = new Distribution.IdentitySet<>();
        final Distribution.Total supply = new Distribution.Total();
        final Distribution.Total delivered = new Distribution.Total();
        final Distribution.Settlement settlement = new Distribution.Settlement();
        final int[] cursor = new int[1];
        boolean busy;

        @SuppressWarnings("unchecked")
        State() {
            tiers = new Distribution.Bucket[] {receivers};
        }
    }

    private static final class Face {
        final BlockLookupCache<SPKReceiver> receiver;

        Face(ServerLevel level, BlockPos target, Direction side) {
            receiver = SPKContracts.RECEIVER.cacheAt(level, target, side);
        }
    }

    public static long provide(
            ServerLevel level,
            SPKProvider provider,
            BlockPos target,
            Direction towardTarget,
            boolean simulate) {
        if (!provider.canConnectSPK(towardTarget)) return 0;
        long supply = Math.min(provider.getSendable(), provider.getSPKProviderSpeed());
        if (supply < 0) throw new IllegalStateException("Negative SPK supply");
        if (supply == 0) return 0;
        var targetState = ChunkUtil.blockStateIfLoaded(level, target);
        if (targetState == null) return 0;
        Direction targetSide = towardTarget.getOpposite();
        if (SPKContracts.CONNECTOR.at(level, target, targetState, targetSide) == null) return 0;
        LevelNodeGraph<Unit> graph = SPKGraph.TYPE.loaded(level);
        NodeNetwork<Unit> net = graph == null ? null : graph.networkAt(target.asLong());
        if (net == null) {
            SPKReceiver receiver = SPKContracts.RECEIVER.at(level, target, targetState, targetSide);
            if (receiver == null || receiver == provider) return 0;
            long demand = demand(receiver);
            long taken = accepted(receiver, Math.min(supply, demand), simulate);
            if (!simulate && taken != 0) provider.setTransferredSpk(taken);
            return taken;
        }
        State state;
        if (net.distributor instanceof State existing) state = existing;
        else net.distributor = state = new State();
        if (state.busy) throw new IllegalStateException("Reentrant SPK settlement");
        state.busy = true;
        try {
            for (GraphNode<Unit> node : graph.drainProbes(net, level, PROBE)) {
                EdgeFaces faces = node.ef;
                if (faces == null) continue;
                int mask = faces.activeMask & faces.probedMask;
                while (mask != 0) {
                    int face = Integer.numberOfTrailingZeros(mask);
                    mask &= mask - 1;
                    if (!(faces.attachments[face] instanceof Face contact))
                        throw new IllegalStateException("SPK active face has no cached contact");
                    SPKReceiver receiver = contact.receiver.find();
                    if (receiver == null) {
                        graph.markFaceStale(net, node, faces, face);
                        continue;
                    }
                    if (receiver == provider || !state.seen.add(receiver)) continue;
                    long wanted = demand(receiver);
                    if (wanted != 0) state.receivers.add(receiver, wanted);
                }
            }
            int previousCursor = state.cursor[0];
            state.supply.set(supply);
            state.delivered.set(0);
            Distribution.serve(
                    state.tiers,
                    state.supply,
                    state.receivers.total,
                    state.settlement,
                    state.delivered,
                    state.cursor,
                    0,
                    simulate ? SIMULATE : COMMIT);
            if (simulate) state.cursor[0] = previousCursor;
            long transferred = state.delivered.limit();
            if (!simulate && transferred != 0) {
                provider.setTransferredSpk(transferred);
            }
            return transferred;
        } finally {
            state.receivers.clear();
            state.seen.clear();
            state.busy = false;
        }
    }

    private static long demand(SPKReceiver receiver) {
        long held = receiver.getSPK(),
                capacity = receiver.getMaxSPK() - held,
                speed = receiver.getSPKReceiverSpeed();
        if (held < 0 || capacity < 0 || speed < 0)
            throw new IllegalStateException("Invalid SPK receiver capacity or rate");
        return Math.min(capacity, speed);
    }

    private static long accepted(SPKReceiver receiver, long offered, boolean simulate) {
        if (offered == 0) return 0;
        long remaining = receiver.transferSPK(offered, simulate);
        if (remaining < 0 || remaining > offered)
            throw new IllegalStateException("SPK receiver returned invalid remainder");
        return offered - remaining;
    }

    private static long present(
            ServerLevel level,
            LevelNodeGraph<Unit> graph,
            long cell,
            LevelChunk cellChunk,
            @Nullable EdgeFaces faces,
            int face) {
        if (face == EdgeFaces.SELF) return LevelNodeGraph.ABSENT;
        long position = LevelNodeGraph.offset(cell, Direction.VALUES[face]);
        if (graph.containsCell(position)) return LevelNodeGraph.ABSENT;
        BlockPos target = BlockPos.of(position);
        LevelChunk chunk =
                MultiblockCoreBlock.readableChunk(level, target.getX(), target.getZ(), cellChunk);
        if (chunk == null) return LevelNodeGraph.chunkOf(position);
        Direction side = Direction.VALUES[face].getOpposite();
        if (SPKContracts.RECEIVER.at(level, target, chunk.getBlockState(target), side) == null)
            return LevelNodeGraph.ABSENT;
        if (faces != null) faces.attachments[face] = new Face(level, target, side);
        return LevelNodeGraph.PRESENT;
    }
}
