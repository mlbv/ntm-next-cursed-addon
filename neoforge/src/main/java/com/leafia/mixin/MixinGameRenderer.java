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

import com.leafia.client.render.DfcPostEffects;
import com.leafia.client.render.DfcTextureGlitch;
import com.leafia.client.render.DigammaPostEffects;
import com.leafia.client.render.TomPostEffects;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class MixinGameRenderer {
    @Shadow @Final private RenderTarget mainRenderTarget;
    @Shadow @Final private GameRenderState gameRenderState;

    @Inject(method = "render", at = @At("TAIL"))
    private void leafia$post(CallbackInfo callback) {
        TomPostEffects.renderDust(mainRenderTarget);
        DigammaPostEffects.renderOverlays(
                mainRenderTarget, gameRenderState.levelRenderState.worldPartialTicks);
        TomPostEffects.renderDesaturation(mainRenderTarget);
        DigammaPostEffects.renderDose(mainRenderTarget);
        DfcPostEffects.render(mainRenderTarget);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void leafia$close(CallbackInfo callback) {
        TomPostEffects.close();
        DigammaPostEffects.close();
        DfcPostEffects.close();
    }

    @Inject(method = "resize", at = @At("HEAD"))
    private void leafia$resize(int width, int height, CallbackInfo callback) {
        TomPostEffects.close();
        DigammaPostEffects.close();
        DfcPostEffects.close();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void leafia$closeTextureGlitch(CallbackInfo callback) {
        DfcTextureGlitch.close();
    }

    @Inject(method = "resize", at = @At("HEAD"))
    private void leafia$resizeTextureGlitch(int width, int height, CallbackInfo callback) {
        DfcTextureGlitch.close();
    }
}
