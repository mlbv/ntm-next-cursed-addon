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

import com.hbm.api.fluidmk2.FluidForwarder;
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class AmatAdmission {
    @FunctionalInterface
    public interface Admission {
        boolean allow(
                ServerLevel level,
                LevelNodeGraph<PipeData> graph,
                NodeNetwork<PipeData> net,
                Fluid fluid,
                Endpoints endpoints);
    }

    public interface Endpoints {
        int providers();

        FluidHandler provider(int index);

        BlockPos providerPosition(int index);

        long providerAvailable(int index);

        int receivers();

        FluidHandler receiver(int index);
    }

    public interface Gather extends Endpoints {
        void leafia$face(long position);

        @Nullable Admission leafia$admission();

        void leafia$admission(@Nullable Admission admission);

        boolean leafia$admitted();

        void leafia$admitted(boolean admitted);

        long leafia$round();

        boolean leafia$serving();

        void leafia$offer(FluidForwarder provider, long amount);

        Fluid leafia$fluid();

        DataComponentPatch leafia$components();
    }

    private static final Admission CHARGED = AmatGraph::allow, ORDINARY = OrdinaryAntimatter::allow;
    private static @Nullable FluidForwarder offer;
    private static long offerAmount;

    private AmatAdmission() {}

    public static @Nullable Admission of(
            ServerLevel level, LevelNodeGraph<PipeData> graph, NodeNetwork<PipeData> net) {
        if (graph == AmatGraph.TYPE.loaded(level)) return CHARGED;
        return OrdinaryAntimatter.handles(net) ? ORDINARY : null;
    }

    public static void offer(@Nullable FluidForwarder provider, long amount) {
        offer = provider;
        offerAmount = amount;
    }

    public static @Nullable FluidForwarder takeOffer() {
        var provider = offer;
        offer = null;
        return provider;
    }

    public static long offerAmount() {
        return offerAmount;
    }
}
