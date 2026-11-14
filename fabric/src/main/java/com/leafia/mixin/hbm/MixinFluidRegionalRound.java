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
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.api.fluidmk2.FluidNetwork;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.leafia.blockentity.network.AmatAdmission;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.hbm.api.fluidmk2.FluidRegionalRound")
public abstract class MixinFluidRegionalRound {
    @Shadow private LevelNodeGraph<PipeData> graph;
    @Shadow private Fluid fluid;

    @WrapOperation(
            method = {"discover()V", "buildPump"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/fluidmk2/FluidForwarder;directOutput(Lnet/minecraft/world/level/material/Fluid;)Lcom/hbm/api/fluidmk2/FluidHandler;"))
    private @Nullable FluidHandler leafia$refusedOutput(
            FluidForwarder pump, Fluid type, Operation<FluidHandler> original) {
        return leafia$refused(pump) ? null : original.call(pump, type);
    }

    @Unique
    private boolean leafia$refused(FluidForwarder pump) {
        var face = pump.output();
        var node = graph.getNode(pump.getBlockPos().relative(face).asLong());
        if (node == null || node.data.fluid() != fluid || !node.isOpen(face.getOpposite()))
            return false;
        return !(node.net.distributor instanceof AmatAdmission.Gather gather
                && gather.leafia$round() == FluidNetwork.round
                && gather.leafia$admitted());
    }
}
