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

import com.hbm.entity.effect.NukeTorexEntity;
import com.leafia.entity.effect.LeafiaTorexConfig;
import com.leafia.entity.effect.LeafiaTorexes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NukeTorexEntity.class, remap = false)
public abstract class MixinEntityNukeTorex {
    @Inject(method = "statFac", at = @At("HEAD"), cancellable = true)
    private static void leafia$normal(
            Level level,
            double x,
            double y,
            double z,
            float scale,
            CallbackInfoReturnable<NukeTorexEntity> callback) {
        if (LeafiaTorexConfig.enabled())
            callback.setReturnValue(LeafiaTorexes.normal((ServerLevel) level, x, y, z, scale));
    }

    @Inject(method = "statFacBale", at = @At("HEAD"), cancellable = true)
    private static void leafia$bale(
            Level level,
            double x,
            double y,
            double z,
            float scale,
            CallbackInfoReturnable<NukeTorexEntity> callback) {
        if (LeafiaTorexConfig.enabled())
            callback.setReturnValue(LeafiaTorexes.balefire((ServerLevel) level, x, y, z, scale));
    }
}
