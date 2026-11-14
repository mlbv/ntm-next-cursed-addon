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

import com.hbm.entity.projectile.FallingNukeEntity;
import com.leafia.blockentity.PinkDoorDetonation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = FallingNukeEntity.class, remap = false)
public abstract class MixinEntityFallingNuke {
    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/explosion/ExplosionNukeCustom;explodeCustom(Lnet/minecraft/world/level/Level;DDDFFFFFFF)V"))
    private void leafia$detonator(
            Level level,
            double x,
            double y,
            double z,
            float tnt,
            float nuke,
            float hydro,
            float amat,
            float dirty,
            float schrab,
            float euph,
            Operation<Void> original) {
        PinkDoorDetonation.attributeImpact(
                ((FallingNukeEntity) (Object) this).getOwner(),
                () -> original.call(level, x, y, z, tnt, nuke, hydro, amat, dirty, schrab, euph));
    }
}
