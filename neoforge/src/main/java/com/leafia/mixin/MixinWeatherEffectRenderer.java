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

package com.leafia.mixin;

import com.leafia.client.SellacityWeatherState;
import com.leafia.client.render.SellacityWeather;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherEffectRenderer.class)
public abstract class MixinWeatherEffectRenderer {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void leafia$captureRainTextures(
            ClientLevel level,
            float partial,
            Vec3 camera,
            WeatherRenderState state,
            CallbackInfo ci) {
        SellacityWeather.capture(level, camera, state);
    }

    @WrapOperation(
            method =
                    "render(Lnet/minecraft/client/renderer/state/level/WeatherRenderState;Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/WeatherEffectRenderer;renderWeather(Lcom/mojang/renderpearl/api/commands/RenderPass;Lnet/minecraft/client/renderer/texture/AbstractTexture;II)V",
                            ordinal = 0))
    private void leafia$drawRainTextures(
            WeatherEffectRenderer renderer,
            RenderPass pass,
            AbstractTexture ordinary,
            int start,
            int count,
            Operation<Void> original,
            WeatherRenderState state,
            RenderPass enclosingPass,
            RenderPipeline pipeline) {
        var captured = (SellacityWeatherState) (Object) state;
        int runCount = captured.leafia$rainTextureRunCount();
        if (runCount == 0) {
            original.call(renderer, pass, ordinary, start, count);
            return;
        }
        var runs = captured.leafia$rainTextureRuns(0);
        int from = 0;
        for (int i = 0; i < runCount; i++) {
            int end = Math.abs(runs[i]);
            var texture =
                    runs[i] < 0
                            ? Minecraft.getInstance()
                                    .getTextureManager()
                                    .getTexture(SellacityWeather.TEXTURE)
                            : ordinary;
            original.call(renderer, pass, texture, start + from, end - from);
            from = end;
        }
        if (from != count)
            throw new IllegalStateException(
                    "Sellacity rain texture snapshot does not cover native columns");
    }
}
