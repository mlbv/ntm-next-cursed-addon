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

import com.hbm.uninos.graph.GraphProvider;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;

public final class FFGraph {
    public static final LevelNodeGraph.Kind<Fluid> TYPE =
            CursedGraphKinds.kind(new Provider(), "ff_graph");

    private FFGraph() {}

    public static void register() {}

    public static LevelNodeGraph<Fluid> get(ServerLevel level) {
        return LevelNodeGraph.getOrCreate(level, TYPE);
    }

    private static final class Provider implements GraphProvider<Fluid> {
        @Override
        public boolean dataCompatible(Fluid first, Fluid second) {
            return first == second;
        }

        @Override
        public Codec<List<Fluid>> dataTableCodec() {
            return BuiltInRegistries.FLUID.byNameCodec().listOf();
        }

        @Override
        public void tick(ServerLevel level, LevelNodeGraph<Fluid> graph) {
            FFNetwork.tick(level, graph);
        }

        @Override
        public void onNetsMerged(NodeNetwork<Fluid> keep, NodeNetwork<Fluid> drain) {
            FFNetwork.merge(keep, drain);
        }
    }
}
