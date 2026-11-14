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

import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.hbm.explosion.CompositeExplosion;
import com.hbm.explosion.ExplosionNukeCustom;
import com.leafia.blockentity.PinkDoorDetonation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ExplosionNukeCustom.class, remap = false)
public abstract class MixinExplosionNukeCustom {
    @Inject(method = "explodeCustom", at = @At("HEAD"))
    private static void leafia$takeDetonator(
            CallbackInfo callback, @Share("detonator") LocalRef<Entity> detonator) {
        detonator.set(PinkDoorDetonation.takeImpactDetonator());
    }

    @ModifyExpressionValue(
            method = "explodeCustom",
            at = {
                @At(
                        value = "INVOKE",
                        target =
                                "Lcom/hbm/entity/logic/NukeExplosionMK5Entity;moreFallout(I)Lcom/hbm/entity/logic/NukeExplosionMK5Entity;"),
                @At(
                        value = "INVOKE",
                        target =
                                "Lcom/hbm/entity/logic/NukeExplosionMK5Entity;statFacNoRad(Lnet/minecraft/world/level/Level;IDDD)Lcom/hbm/entity/logic/NukeExplosionMK5Entity;")
            },
            require = 3)
    private static NukeExplosionMK5Entity leafia$attributeBlast(
            NukeExplosionMK5Entity blast, @Share("detonator") LocalRef<Entity> detonator) {
        return blast.setDetonator(detonator.get());
    }

    @WrapOperation(
            method = "explodeCustom",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/explosion/CompositeExplosion;detonate(Lnet/minecraft/world/level/Level;DDDFI)V"))
    private static void leafia$attributeConventional(
            Level level,
            double x,
            double y,
            double z,
            float strength,
            int dressing,
            Operation<Void> original,
            @Share("detonator") LocalRef<Entity> detonator) {
        if (detonator.get() == null) original.call(level, x, y, z, strength, dressing);
        else
            CompositeExplosion.detonate(level, detonator.get(), x, y, z, strength, false, dressing);
    }
}
