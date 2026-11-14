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

import com.hbm.config.FalloutConfigJSON.FalloutEntry;
import com.hbm.entity.effect.FalloutRainEntity;
import com.leafia.entity.effect.DigammaFallout;
import com.leafia.entity.effect.DigammaFalloutRain;
import com.leafia.entity.effect.EndothermicFalloutRain;
import com.leafia.handler.fallout.FalloutFields;
import com.leafia.items.special.EndothermicMaterials;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FalloutRainEntity.class, remap = false)
public abstract class MixinEntityFalloutRain {
    @WrapOperation(
            method = "startWorkersIfNeeded",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/config/FalloutConfigJSON;entries(Lnet/minecraft/core/RegistryAccess;)Ljava/util/List;"))
    private List<FalloutEntry> leafia$rules(
            RegistryAccess registries,
            Operation<List<FalloutEntry>> original,
            @Local(argsOnly = true) ServerLevel server) {
        Object rain = this;
        if (rain instanceof EndothermicFalloutRain) return EndothermicMaterials.rules(server);
        if (rain instanceof DigammaFalloutRain) return DigammaFallout.rules(server);
        return original.call(registries);
    }

    @Inject(
            method = "finishOnMain",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lcom/hbm/entity/effect/FalloutRainEntity;discard()V",
                            shift = At.Shift.BEFORE),
            require = 1)
    private void leafia$persistentField(CallbackInfo callback) {
        var rain = (FalloutRainEntity) (Object) this;
        if (rain instanceof DigammaFalloutRain || rain instanceof EndothermicFalloutRain) return;
        FalloutFields.add((ServerLevel) rain.level(), rain.getX(), rain.getZ(), rain.getScale());
    }
}
