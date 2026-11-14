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
import net.minecraft.world.entity.EntityFluidInteraction;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityFluidInteraction.class)
public abstract class MixinEntityFluidInteraction {
    @ModifyVariable(
            method =
                    "getTrackerFor(Lnet/neoforged/neoforge/fluids/FluidType;)Lnet/minecraft/world/entity/EntityFluidInteraction$Tracker;",
            at = @At("HEAD"),
            argsOnly = true)
    private FluidType cursed$nativeMedium(FluidType type) {
        if (!(type instanceof CursedFluidType cursed)) return type;
        return switch (cursed.physics()) {
            case WATER -> NeoForgeMod.WATER_TYPE.value();
            case LAVA -> NeoForgeMod.LAVA_TYPE.value();
            case NONE -> type;
        };
    }

    @Inject(
            method =
                    "getTrackerFor(Lnet/neoforged/neoforge/fluids/FluidType;)Lnet/minecraft/world/entity/EntityFluidInteraction$Tracker;",
            at = @At("HEAD"),
            cancellable = true)
    private void cursed$untrackedMedium(FluidType type, CallbackInfoReturnable<Object> callback) {
        if (type instanceof CursedFluidType cursed && cursed.physics() == Physics.NONE)
            callback.setReturnValue(null);
    }
}
