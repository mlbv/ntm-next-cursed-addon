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

package com.leafia.mixin.compat.fog.space;

import com.leafia.client.render.FogOverrides;
import com.leafia.client.render.SpaceFogMedium;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public abstract class MixinFogRenderer {
    @WrapMethod(method = "setupFog")
    private FogData leafia$medium(
            Camera camera,
            int renderDistance,
            DeltaTracker delta,
            float darkenWorld,
            ClientLevel level,
            Operation<FogData> original) {
        SpaceFogMedium.selected = FogOverrides.select(level, camera);
        try {
            return original.call(camera, renderDistance, delta, darkenWorld, level);
        } finally {
            SpaceFogMedium.selected = null;
        }
    }

    @ModifyExpressionValue(
            method = "computeFogColor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;redFloat(I)F"))
    private float leafia$baseRed(float original) {
        var selected = SpaceFogMedium.selected;
        return selected != null && selected.baseColor() ? selected.red() : original;
    }

    @ModifyExpressionValue(
            method = "computeFogColor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;greenFloat(I)F"))
    private float leafia$baseGreen(float original) {
        var selected = SpaceFogMedium.selected;
        return selected != null && selected.baseColor() ? selected.green() : original;
    }

    @ModifyExpressionValue(
            method = "computeFogColor",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;blueFloat(I)F"))
    private float leafia$baseBlue(float original) {
        var selected = SpaceFogMedium.selected;
        return selected != null && selected.baseColor() ? selected.blue() : original;
    }

    @WrapOperation(
            method = "setupFog",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;setupFog(Lnet/minecraft/client/renderer/fog/FogData;Lnet/minecraft/client/Camera;Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/DeltaTracker;)V"))
    private void leafia$finalColor(
            FogEnvironment environment,
            FogData data,
            Camera camera,
            ClientLevel level,
            float distance,
            DeltaTracker delta,
            Operation<Void> original) {
        original.call(environment, data, camera, level, distance, delta);
        var selected = SpaceFogMedium.selected;
        if (selected != null && !selected.baseColor()) selected.applyColor(data);
    }
}
