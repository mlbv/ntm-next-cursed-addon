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

import com.hbm.api.fluidmk2.FluidNetwork;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.leafia.blockentity.network.AmatAdmission;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FluidNetwork.class)
public abstract class MixinFluidNetwork {
    @Inject(method = "prepare", at = @At("RETURN"), cancellable = true)
    private static void leafia$settle(
            ServerLevel level,
            LevelNodeGraph<PipeData> graph,
            NodeNetwork<PipeData> net,
            Fluid fluid,
            DataComponentPatch components,
            CallbackInfoReturnable<Object> cir) {
        var scratch = (AmatAdmission.Gather) cir.getReturnValue();
        if (scratch != null && !scratch.leafia$admitted()) cir.setReturnValue(null);
        var provider = AmatAdmission.takeOffer();
        long amount = AmatAdmission.offerAmount();
        if (provider == null || amount <= 0) return;
        if (scratch == null || scratch.leafia$serving() || scratch.leafia$admission() == null)
            return;
        scratch.leafia$offer(provider, amount);
        boolean admitted = scratch.leafia$admission().allow(level, graph, net, fluid, scratch);
        scratch.leafia$admitted(admitted);
        cir.setReturnValue(admitted ? scratch : null);
    }
}
