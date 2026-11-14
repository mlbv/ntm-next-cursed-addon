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

import com.leafia.client.render.AMRifleLockHud;
import com.leafia.client.render.FalloutWeatherRenderer;
import com.leafia.client.render.NullNativeRenderer;
import com.leafia.client.render.SeismicPlacementPreview;
import com.leafia.client.render.TomBlackSphere;
import com.leafia.client.render.TurbineHighlights;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class MixinLevelRenderer {
    @Inject(
            method = "render",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;close()V",
                            shift = At.Shift.AFTER),
            require = 1)
    private void leafia$falloutWeather(
            CallbackInfo callback, @Local(argsOnly = true) CameraRenderState camera) {
        FalloutWeatherRenderer.render(camera);
    }

    @Inject(method = "submitEntities", at = @At("HEAD"))
    private void leafia$manualActors(
            PoseStack pose, LevelRenderState state, SubmitNodeCollector output, CallbackInfo ci) {
        NullNativeRenderer.submit(
                ((com.leafia.client.NullRenderState) (state)).leafia$apparitions(),
                state.cameraRenderState.pos,
                pose,
                output);
    }

    @Inject(method = "submitFeatures", at = @At("TAIL"))
    private void leafia$turbineError(
            LevelRenderState state,
            SubmitNodeCollector collector,
            boolean outline,
            CallbackInfo callback) {
        TurbineHighlights.submit(state.cameraRenderState, collector);
        AMRifleLockHud.submit(state.cameraRenderState, collector);
    }

    @Shadow @Final private LevelTargetBundle targets;

    @Inject(
            method = "render",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;execute(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder$Inspector;)V"))
    private void leafia$blackSky(CallbackInfo callback, @Local FrameGraphBuilder frame) {
        TomBlackSphere.addPass(frame, targets);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void leafia$closeBlackSky(CallbackInfo callback) {
        TomBlackSphere.close();
    }

    @Inject(method = "submitFeatures", at = @At("TAIL"))
    private void leafia$placementStability(
            LevelRenderState state,
            SubmitNodeCollector collector,
            boolean outline,
            CallbackInfo callback) {
        SeismicPlacementPreview.submit(state.cameraRenderState, collector);
    }
}
