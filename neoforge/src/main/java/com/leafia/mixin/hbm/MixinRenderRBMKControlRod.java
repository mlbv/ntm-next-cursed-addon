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

import com.hbm.blockentity.machine.rbmk.RBMKControlBlockEntity;
import com.hbm.client.render.RBMKControlRodRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RBMKControlRodRenderer.class)
public abstract class MixinRenderRBMKControlRod {
    @Inject(
            method =
                    "extractRenderState(Lcom/hbm/blockentity/machine/rbmk/RBMKControlBlockEntity;Lcom/hbm/client/render/RBMKControlRodRenderer$State;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("TAIL"),
            remap = false)
    private void cursed$captureJump(
            RBMKControlBlockEntity owner,
            RBMKControlRodRenderer.State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking,
            CallbackInfo callback) {
        ((com.leafia.client.RBMKJumpState) (java.lang.Object) (state))
                .cursed$jumpHeight(
                        ((com.leafia.blockentity.machine.rbmk.CursedRBMKMotion) (owner))
                                .cursed$jumpHeight());
        ((com.leafia.client.RBMKJumpReplay) (java.lang.Object) (state)).cursed$jumpReplay(false);
    }

    @Inject(
            method =
                    "submit(Lcom/hbm/client/render/RBMKControlRodRenderer$State;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void cursed$suppressOrdinary(
            RBMKControlRodRenderer.State state,
            PoseStack pose,
            SubmitNodeCollector collector,
            CameraRenderState camera,
            CallbackInfo callback) {
        if (((com.leafia.client.RBMKJumpReplay) (java.lang.Object) (state)).cursed$skipJumpDraw())
            callback.cancel();
    }
}
