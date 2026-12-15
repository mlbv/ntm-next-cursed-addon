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

import com.leafia.client.gui.PWRGuiDraw;
import com.leafia.client.render.PWRGuiFuel;
import com.leafia.client.render.PWRGuiFuelPass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class MixinGuiRenderer {
    @Shadow @Final private List<?> draws;
    @Shadow @Final private StagedVertexBuffer vertexBuffer;
    @Shadow @Final private FeatureRenderDispatcher featureRenderDispatcher;
    @Shadow private StagedVertexBuffer.@Nullable Draw previousDraw;
    @Unique private @Nullable PWRGuiFuel leafia$buildingFuel;
    @Unique private @Nullable PWRGuiFuelPass leafia$fuelPass;

    @Inject(method = "addElementToMesh", at = @At("HEAD"))
    private void leafia$beginFuel(GuiElementRenderState state, CallbackInfo callback) {
        leafia$buildingFuel = state instanceof PWRGuiFuel fuel ? fuel : null;
        if (leafia$buildingFuel != null) previousDraw = null;
    }

    @ModifyArg(
            method = "addElementToMesh",
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"),
            index = 0)
    private Object leafia$markFuel(Object draw) {
        if (leafia$buildingFuel != null) ((PWRGuiDraw) draw).leafia$guiFuel(leafia$buildingFuel);
        return draw;
    }

    @Inject(method = "addElementToMesh", at = @At("RETURN"))
    private void leafia$endFuel(GuiElementRenderState state, CallbackInfo callback) {
        if (leafia$buildingFuel != null) previousDraw = null;
        leafia$buildingFuel = null;
    }

    @Inject(method = "executeDrawRange", at = @At("HEAD"), cancellable = true)
    private void leafia$drawFuel(
            Supplier<String> label,
            RenderTarget target,
            GpuBufferSlice transforms,
            int start,
            int end,
            CallbackInfo callback) {
        boolean containsFuel = false;
        for (int i = start; i < end; i++)
            if (((PWRGuiDraw) draws.get(i)).leafia$guiFuel() != null) {
                containsFuel = true;
                break;
            }
        if (!containsFuel) return;
        if (leafia$fuelPass == null) leafia$fuelPass = new PWRGuiFuelPass();
        int ordinaryStart = start;
        for (int i = start; i < end; i++) {
            var fuel = ((PWRGuiDraw) draws.get(i)).leafia$guiFuel();
            if (fuel == null) continue;
            PWRGuiFuelPass.ordinary(
                    draws, vertexBuffer, label, target, transforms, ordinaryStart, i);
            leafia$fuelPass.draw(fuel, featureRenderDispatcher, target);
            ordinaryStart = i + 1;
        }
        PWRGuiFuelPass.ordinary(draws, vertexBuffer, label, target, transforms, ordinaryStart, end);
        callback.cancel();
    }

    @Inject(method = "invalidateItemAtlas", at = @At("HEAD"))
    private void leafia$releaseDepth(CallbackInfo callback) {
        if (leafia$fuelPass != null) leafia$fuelPass.releaseDepth();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void leafia$closeFuel(CallbackInfo callback) {
        if (leafia$fuelPass != null) {
            leafia$fuelPass.close();
            leafia$fuelPass = null;
        }
    }
}
