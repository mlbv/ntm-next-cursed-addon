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

package com.leafia.neoforge.mixin;

import com.hbm.blocks.fluid.ClassicFluid.Physics;
import com.leafia.neoforge.fluid.CursedFluidType;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityFluidInteraction.class)
public abstract class MixinEntityFluidInteraction {
    @WrapOperation(
            method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/level/material/FluidState;isEmpty()Z"))
    private boolean cursed$untrackedMedium(FluidState state, Operation<Boolean> original) {
        return original.call(state)
                || state.getType().getFluidType() instanceof CursedFluidType cursed
                        && cursed.physics() == Physics.NONE;
    }

    @WrapOperation(
            method = "update(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/material/FluidState;typeHolder()Lnet/minecraft/core/Holder;"))
    private Holder<Fluid> cursed$nativeMedium(FluidState state, Operation<Holder<Fluid>> original) {
        if (!(state.getType().getFluidType() instanceof CursedFluidType cursed))
            return original.call(state);
        return switch (cursed.physics()) {
            case WATER -> Fluids.WATER.builtInRegistryHolder();
            case LAVA -> Fluids.LAVA.builtInRegistryHolder();
            case NONE -> original.call(state);
        };
    }
}
