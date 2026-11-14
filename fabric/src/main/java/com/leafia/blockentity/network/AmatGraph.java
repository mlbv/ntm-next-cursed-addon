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

import com.hbm.api.fluidmk2.FluidPipeGraphProvider;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.uninos.graph.GraphProvider;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.network.AmatChargerBlock;
import com.leafia.blocks.network.AmatPipeBlock;
import com.leafia.inventory.fluid.trait.FT_Magnetic;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public final class AmatGraph implements GraphProvider<PipeData> {
    public static final long TARGET = 1000, CONSUMPTION = 50;
    private static final AmatGraph PROVIDER = new AmatGraph();
    public static final LevelNodeGraph.Kind<PipeData> TYPE =
            CursedGraphKinds.kind(PROVIDER, "charged_fluid");

    private AmatGraph() {}

    public static void register() {}

    public static boolean isCharged(Block block) {
        return block instanceof AmatPipeBlock || block instanceof AmatChargerBlock;
    }

    public static LevelNodeGraph<PipeData> get(ServerLevel level) {
        return LevelNodeGraph.getOrCreate(level, TYPE);
    }

    static boolean allow(
            ServerLevel level,
            LevelNodeGraph<PipeData> graph,
            NodeNetwork<PipeData> net,
            Fluid fluid,
            AmatAdmission.Endpoints endpoints) {
        pay(level, graph, net);
        return NTMFluidProperties.hasTrait(fluid, FT_Magnetic.class) && credit(level, net) > 0;
    }

    @Override
    public boolean dataCompatible(PipeData first, PipeData second) {
        return first.equals(second);
    }

    @Override
    public Codec<List<PipeData>> dataTableCodec() {
        return PipeData.CODEC.listOf();
    }

    @Override
    public void onNetsMerged(NodeNetwork<PipeData> keep, NodeNetwork<PipeData> drain) {
        var survivor = (AmatPaymentAccess) (Object) keep;
        survivor.leafia$paidRound(
                Math.max(
                        survivor.leafia$paidRound(),
                        ((com.leafia.blockentity.network.AmatPaymentAccess)
                                        (java.lang.Object) (drain))
                                .leafia$paidRound()));
    }

    private static long[] owners(ServerLevel level, NodeNetwork<PipeData> net) {
        if (net.attachment instanceof long[] positions) return positions;
        var positions = new LongArrayList();
        for (var node : net.nodes) addOwner(level, positions, node.posKey);
        for (var segment : net.segments)
            for (int cell = 0; cell < segment.cellCount(); cell++)
                addOwner(level, positions, segment.cellAt(cell));
        long[] sorted = positions.toLongArray();
        Arrays.sort(sorted);
        net.attachment = sorted;
        return sorted;
    }

    private static void addOwner(ServerLevel level, LongArrayList positions, long key) {
        if (ChunkUtil.blockEntityIfLoaded(level, BlockPos.of(key)) instanceof AmatChargeOwner owner
                && (owner.credit() > 0 || owner instanceof AmatChargerBlockEntity))
            positions.add(key);
    }

    public static long credit(ServerLevel level, NodeNetwork<PipeData> net) {
        long result = 0;
        for (long key : owners(level, net)) {
            var entity = ChunkUtil.blockEntityIfLoaded(level, BlockPos.of(key));
            if (entity instanceof AmatChargeOwner owner && !entity.isRemoved())
                result = Math.addExact(result, owner.credit());
        }
        return result;
    }

    private static void pay(
            ServerLevel level, LevelNodeGraph<PipeData> graph, NodeNetwork<PipeData> net) {
        var clock = (AmatRoundAccess) ((java.lang.Object) (graph));
        var paid = (AmatPaymentAccess) (Object) net;
        long round = clock.leafia$chargedRound() + (clock.leafia$chargedRoundActive() ? 0 : 1);
        if (paid.leafia$paidRound() == round) return;
        long credit = credit(level, net);
        for (long key : owners(level, net)) {
            if (credit >= TARGET) break;
            if (ChunkUtil.blockEntityIfLoaded(level, BlockPos.of(key))
                            instanceof AmatChargerBlockEntity charger
                    && !charger.isRemoved()) {
                long payment = Math.min(charger.getPower(), TARGET - credit);
                if (payment > 0) {
                    charger.usePower(payment);
                    charger.addCredit(payment);
                    credit += payment;
                }
            }
        }
        long debt = Math.min(credit, CONSUMPTION);
        for (long key : owners(level, net)) {
            if (debt == 0) break;
            var entity = ChunkUtil.blockEntityIfLoaded(level, BlockPos.of(key));
            if (entity instanceof AmatChargeOwner owner && !entity.isRemoved()) {
                long payment = Math.min(debt, owner.credit());
                owner.consumeCredit(payment);
                debt -= payment;
            }
        }
        paid.leafia$paidRound(round);
    }

    @Override
    public void tick(ServerLevel level, LevelNodeGraph<PipeData> graph) {
        var clock = (AmatRoundAccess) ((java.lang.Object) (graph));
        clock.leafia$chargedRound(clock.leafia$chargedRound() + 1);
        clock.leafia$chargedRoundActive(true);
        try {
            for (var net : graph.networks()) pay(level, graph, net);
            FluidPipeGraphProvider.INSTANCE.tick(level, graph);
        } finally {
            clock.leafia$chargedRoundActive(false);
        }
    }
}
