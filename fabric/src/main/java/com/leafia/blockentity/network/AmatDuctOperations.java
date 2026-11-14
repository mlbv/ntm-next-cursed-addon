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

import com.hbm.api.fluidmk2.FluidNetwork;
import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.blocks.network.FluidDuctBlock;
import com.hbm.interfaces.LookOverlay;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class AmatDuctOperations {
    private AmatDuctOperations() {}

    public static void create(ServerLevel level, BlockPos position) {
        var graph = AmatGraph.get(level);
        if (!graph.containsCell(position.asLong()))
            graph.addNode(position.asLong(), PipeData.UNSET, 0x3F);
    }

    public static void destroy(ServerLevel level, BlockPos position) {
        var graph = AmatGraph.TYPE.loaded(level);
        if (graph != null) graph.removeNode(position.asLong());
    }

    public static @Nullable PipeData data(ServerLevel level, BlockPos position) {
        var graph = AmatGraph.TYPE.loaded(level);
        return graph == null ? null : graph.dataAt(position.asLong());
    }

    public static boolean contact(Level level, BlockPos position, Direction side, Fluid fluid) {
        var neighbor = ChunkUtil.blockStateIfLoaded(level, position.relative(side));
        if (neighbor != null
                && neighbor.getBlock() instanceof FluidDuctBlock
                && !AmatGraph.isCharged(neighbor.getBlock())) return false;
        if (level.isClientSide()) return FluidPipeTintData.fluidAtIfKnown(level, position) == fluid;
        var data = data((ServerLevel) level, position);
        return data != null && data.fluid() == fluid;
    }

    public static boolean type(ServerLevel level, BlockPos position, Fluid fluid, boolean run) {
        try (var batch = PhysicalGraph.begin(level)) {
            var initial = ChunkUtil.blockEntityIfLoaded(level, position);
            if (!(initial instanceof AmatDuctBlockEntity first) || first.isRemoved()) return false;
            if (!run) return first.fluid(fluid);
            Fluid original = first.fluid();
            var seen = new LongOpenHashSet();
            var frontier = new LongArrayList();
            frontier.add(position.asLong());
            seen.add(position.asLong());
            boolean changed = false;
            for (int depth = 0; depth <= 64 && !frontier.isEmpty(); depth++) {
                var next = new LongArrayList();
                for (long key : frontier) {
                    var member = ChunkUtil.blockEntityIfLoaded(level, BlockPos.of(key));
                    if (!(member instanceof AmatDuctBlockEntity duct)
                            || duct.isRemoved()
                            || duct.fluid() != original) continue;
                    changed |= duct.fluid(fluid);
                    for (var side : Direction.VALUES) {
                        long neighbor = BlockPos.of(key).relative(side).asLong();
                        if (seen.add(neighbor)) next.add(neighbor);
                    }
                }
                frontier = next;
            }
            return changed;
        }
    }

    public static java.util.@Nullable List<Component> debug(Level level, BlockPos position) {
        if (!(level instanceof ServerLevel server)) return null;
        var graph = AmatGraph.TYPE.loaded(server);
        var network = graph == null ? null : graph.networkAt(position.asLong());
        if (network == null) return null;
        var census = FluidNetwork.census(server, graph, network);
        return List.of(
                Component.translatable("desc.analysisTool.links", census.links()),
                Component.translatable("desc.analysisTool.subscribers", census.receivers()),
                Component.translatable("desc.analysisTool.providers", census.providers()),
                Component.translatable("desc.analysisTool.transfer", census.transfer()));
    }

    public static void overlay(Level level, BlockPos position, LookOverlay info) {
        var entity = (AmatDuctBlockEntity) level.getBlockEntity(position);
        info.row(
                Component.translatable(
                        "tile.amat_duct.power",
                        Component.translatable(
                                "gui.leafia.amat.energy",
                                entity instanceof AmatChargerBlockEntity charger
                                        ? charger.getPower()
                                        : entity.networkPower())));
        if (!(entity instanceof AmatChargerBlockEntity))
            info.row(
                    Component.translatable("gui.leafia.amat.drain", AmatGraph.CONSUMPTION),
                    0xFFAA00);
    }
}
