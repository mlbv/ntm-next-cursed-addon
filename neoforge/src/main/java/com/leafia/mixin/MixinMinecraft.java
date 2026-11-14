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

import com.leafia.client.CursedCraterAuraClient;
import com.leafia.client.RBMKJumpEffects;
import com.leafia.client.render.DfcTextureGlitch;
import com.leafia.client.render.NullApparitions;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    @Inject(method = "tick", at = @At("TAIL"))
    private void leafia$tick(CallbackInfo ci) {
        NullApparitions.tick();
    }

    @Inject(
            method = "updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;Z)V",
            at = @At("HEAD"))
    private void leafia$clearWorld(CallbackInfo ci) {
        NullApparitions.clear();
    }

    @WrapOperation(
            method = "handleGlobalKeyPress(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/Screenshot;grab(Lnet/minecraft/client/Minecraft;Z)V"))
    private void leafia$hideForScreenshot(
            Minecraft client, boolean control, Operation<Void> original) {
        NullApparitions.requestScreenshot(control);
    }

    @Inject(
            method = "renderFrame(Z)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V",
                            shift = At.Shift.AFTER))
    private void leafia$captureAfterFrame(CallbackInfo ci) {
        NullApparitions.afterFrame();
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void cursed$retireWorld(CallbackInfo callback) {
        RBMKJumpEffects.clear();
    }

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("HEAD"))
    private void cursed$disconnect(CallbackInfo callback) {
        RBMKJumpEffects.clear();
    }

    @Inject(
            method = "updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;Z)V",
            at = @At("HEAD"))
    private void leafia$clear(CallbackInfo callback) {
        CursedCraterAuraClient.clear();
    }

    @ModifyArg(
            method = "renderFrame(Z)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/mojang/blaze3d/systems/GpuSurface;blitFromTexture(Lcom/mojang/blaze3d/systems/CommandEncoder;Lcom/mojang/blaze3d/textures/GpuTextureView;)V"),
            index = 1)
    private GpuTextureView leafia$textureGlitch(GpuTextureView input) {
        return DfcTextureGlitch.presentation(input);
    }
}
