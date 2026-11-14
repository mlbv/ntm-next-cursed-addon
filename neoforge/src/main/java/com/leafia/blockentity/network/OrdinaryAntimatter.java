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

import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Amat;
import com.hbm.platform.ServerEvents;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.hbm.util.ChunkUtil;
import com.leafia.capability.OwnedFluidPort;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class OrdinaryAntimatter {
    private record Failure(ServerLevel level, BlockEntity owner) {}

    private static final ArrayList<Failure> FAILURES = new ArrayList<>();

    private OrdinaryAntimatter() {}

    public static void register() {
        final Consumer<MinecraftServer> callback = server -> flush();
        ServerEvents.TICK_POST.add(callback);
        final Consumer<MinecraftServer> callback2 = server -> FAILURES.clear();
        ServerEvents.STOPPING.add(callback2);
    }

    public static boolean handles(NodeNetwork<PipeData> net) {
        Fluid fluid = Fluids.EMPTY;
        for (var node : net.nodes) {
            fluid = node.data.fluid();
            break;
        }
        if (fluid == Fluids.EMPTY)
            for (var segment : net.segments) {
                fluid = segment.data.fluid();
                break;
            }
        return NTMFluidProperties.hasTrait(fluid, FT_Amat.class);
    }

    private static Object identity(FluidHandler endpoint) {
        if (endpoint instanceof OwnedFluidPort port && port.storageOwner() != null)
            return port.storageOwner();
        return endpoint;
    }

    public static boolean allow(
            ServerLevel level,
            LevelNodeGraph<PipeData> graph,
            NodeNetwork<PipeData> net,
            Fluid fluid,
            AmatAdmission.Endpoints endpoints) {
        boolean allowed = true;
        for (int index = 0; index < endpoints.providers(); index++) {
            var provider = endpoints.provider(index);
            if (endpoints.providerAvailable(index) <= 0) continue;
            Object owner = identity(provider);
            boolean distinct = false;
            for (int receiver = 0; receiver < endpoints.receivers(); receiver++)
                if (identity(endpoints.receiver(receiver)) != owner) {
                    distinct = true;
                    break;
                }
            if (!distinct) continue;
            allowed = false;
            if (owner instanceof BlockEntity blockEntity) queue(level, blockEntity);
            else {
                var blockEntity =
                        ChunkUtil.blockEntityIfLoaded(level, endpoints.providerPosition(index));
                if (blockEntity != null) queue(level, blockEntity);
            }
        }
        return allowed;
    }

    private static void queue(ServerLevel level, BlockEntity owner) {
        for (var failure : FAILURES) if (failure.level == level && failure.owner == owner) return;
        FAILURES.add(new Failure(level, owner));
    }

    private static void flush() {
        try {
            for (int index = 0; index < FAILURES.size(); index++) {
                var failure = FAILURES.get(index);
                var owner = failure.owner;
                var position = owner.getBlockPos();
                if (owner.isRemoved()
                        || owner.getLevel() != failure.level
                        || ChunkUtil.blockEntityIfLoaded(failure.level, position) != owner)
                    continue;
                failure.level.explode(
                        null,
                        position.getX() + .5,
                        position.getY() + .5,
                        position.getZ() + .5,
                        5,
                        true,
                        Level.ExplosionInteraction.BLOCK);
            }
        } finally {
            FAILURES.clear();
        }
    }
}
