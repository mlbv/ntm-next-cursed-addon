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

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.platform.Caps;
import com.leafia.blockentity.network.AmatTankBridge;
import com.leafia.blocks.fluid.CursedFiniteFluid;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FluidTankNTM.class, remap = false)
public abstract class MixinFluidTankNTM {
    @Unique private static final Fluid[] LEAFIA$TRIED = new Fluid[0];

    @WrapOperation(
            method = "fillContainer",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/inventory/fluid/NTMFluidProperties;equivalents(Lnet/minecraft/world/level/material/Fluid;)[Lnet/minecraft/world/level/material/Fluid;"))
    private Fluid[] leafia$placedForms(
            Fluid type,
            Operation<Fluid[]> original,
            @Local ResourceHandler<FluidResource> store,
            @Local LocalLongRef room,
            @Local(ordinal = 1) LocalRef<Fluid> offered) {
        for (Fluid placed : original.call(type)) {
            if (!(placed instanceof ClassicFluid classic && classic.spec().kind() != null
                    || placed instanceof CursedFiniteFluid finite && finite.ntmKind() != null))
                break;
            long accepted = Caps.insertable(store, placed);
            room.set(accepted);
            if (accepted > 0) {
                offered.set(placed);
                break;
            }
        }
        return LEAFIA$TRIED;
    }

    @Shadow private transient @Nullable BlockEntity owner;

    @Inject(
            method = {"setTankType", "setTankTypeByIdentifier"},
            at = @At("TAIL"))
    private void leafia$refreshDeclaredType(CallbackInfo callback) {
        if (owner instanceof AmatTankBridge bridge
                && !owner.isRemoved()
                && owner.getLevel() instanceof ServerLevel server)
            bridge.refreshChargedBridge(server);
    }
}
