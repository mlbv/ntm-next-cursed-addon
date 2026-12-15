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

package com.leafia.mixin.hbm;

import com.hbm.api.fluidmk2.FluidForwarder;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.blockentity.network.FluidPumpBlockEntity;
import com.hbm.uninos.ConnectionPriority;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.leafia.blockentity.network.AmatAdmission;
import com.leafia.blockentity.network.AmatGraph;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FluidPumpBlockEntity.class)
public abstract class MixinBlockEntityFluidPump implements BlockEntityControllable {
    @ModifyExpressionValue(
            method = "transferFluid",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/fluidmk2/FluidPipeGraph;existing(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/material/Fluid;)Lcom/hbm/uninos/graph/LevelNodeGraph;"),
            require = 1)
    private @Nullable LevelNodeGraph<PipeData> leafia$chargedOutput(
            @Nullable LevelNodeGraph<PipeData> nativeGraph,
            @Local ServerLevel level,
            @Local(name = "outKey") long cell,
            @Local(argsOnly = true) Fluid fluid) {
        if (nativeGraph != null && nativeGraph.containsCell(cell)) return nativeGraph;
        var charged = AmatGraph.TYPE.loaded(level);
        var data = charged == null ? null : charged.dataAt(cell);
        return data != null && data.fluid() == fluid ? charged : nativeGraph;
    }

    @WrapOperation(
            method = "transferFluid",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/fluidmk2/FluidNetwork;forward(Lnet/minecraft/server/level/ServerLevel;Lcom/hbm/uninos/graph/LevelNodeGraph;Lcom/hbm/uninos/graph/NodeNetwork;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/component/DataComponentPatch;IJ)J"),
            require = 1)
    private long leafia$forwardOffer(
            ServerLevel level,
            LevelNodeGraph<PipeData> graph,
            NodeNetwork<PipeData> net,
            Fluid fluid,
            DataComponentPatch components,
            int lane,
            long amount,
            Operation<Long> original) {
        AmatAdmission.offer((FluidForwarder) (Object) this, amount);
        try {
            return original.call(level, graph, net, fluid, components, lane, amount);
        } finally {
            AmatAdmission.offer(null, 0);
        }
    }

    @Override
    public List<String> getInEvents() {
        return List.of("set_pump_buffer", "set_pump_pressure", "set_pump_priority");
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        FluidPumpBlockEntity pump = (FluidPumpBlockEntity) (Object) this;
        boolean changed = false;
        switch (event.name) {
            case "set_pump_buffer" -> {
                int rate =
                        Math.clamp(
                                Math.round(CEControlQueries.number(event, ControlEvents.SIZE)),
                                0,
                                10_000);
                changed = pump.rate != rate;
                pump.hbm$syncSet$FluidPumpBlockEntity$rate(rate);
            }
            case "set_pump_pressure" -> {
                int pressure =
                        Math.clamp(
                                Math.round(CEControlQueries.number(event, ControlEvents.PU)), 0, 5);
                changed = pump.pressure != pressure;
                pump.hbm$syncSet$FluidPumpBlockEntity$pressure(pressure);
            }
            case "set_pump_priority" -> {
                ConnectionPriority priority =
                        ConnectionPriority.VALUES[
                                Math.clamp(
                                        Math.round(
                                                CEControlQueries.number(
                                                        event, ControlEvents.PRIORITY)),
                                        0,
                                        ConnectionPriority.VALUES.length - 1)];
                changed = pump.priority != priority;
                pump.hbm$syncSet$FluidPumpBlockEntity$priority(priority);
            }
        }
        if (changed) pump.markChanged();
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        return Map.of("fill", new DataValueFloat(0));
    }
}
