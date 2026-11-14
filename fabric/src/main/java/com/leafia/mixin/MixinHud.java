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

import com.leafia.client.CursedSkinIcons;
import com.leafia.client.DigammaClientEffects;
import com.leafia.client.gui.CursedControlHud;
import com.leafia.client.gui.TurbineCursor;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class MixinHud {
    @ModifyExpressionValue(
            method = "extractEffects",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Hud;getMobEffectSprite(Lnet/minecraft/core/Holder;)Lnet/minecraft/resources/Identifier;"))
    private Identifier leafia$skinIcon(Identifier original, @Local MobEffectInstance instance) {
        return CursedSkinIcons.select(instance, original);
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"))
    private void leafia$messages(
            GuiGraphicsExtractor graphics, DeltaTracker tracker, CallbackInfo callback) {
        DigammaClientEffects.extractMessages(graphics);
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void leafia$turbineCursor(
            GuiGraphicsExtractor graphics, DeltaTracker ticks, CallbackInfo callback) {
        if (TurbineCursor.extract(graphics)) callback.cancel();
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"))
    private void leafia$compatibility(
            GuiGraphicsExtractor graphics, DeltaTracker tracker, CallbackInfo callback) {
        CursedControlHud.extract(graphics);
    }
}
