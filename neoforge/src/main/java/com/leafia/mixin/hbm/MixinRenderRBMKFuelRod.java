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

import com.hbm.blockentity.machine.rbmk.RBMKRodBlockEntity;
import com.hbm.client.render.RBMKFuelRodRenderer;
import com.hbm.render.util.Vertices;
import com.leafia.blockentity.machine.rbmk.CursedRBMKFuelColor;
import com.leafia.client.render.SourceDrawTint;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RBMKFuelRodRenderer.class)
public abstract class MixinRenderRBMKFuelRod {
    @Shadow @Final private static RenderType CHERENKOV;

    @Unique
    private static final RendererReloadCache<Integer, RenderType> cursed$glows =
            new RendererReloadCache<>(
                    profile ->
                            SourceDrawTint.create(
                                    "leafia_rbmk_glow_" + profile,
                                    CHERENKOV.state,
                                    CursedRBMKFuelColor.red(profile),
                                    CursedRBMKFuelColor.green(profile),
                                    CursedRBMKFuelColor.blue(profile),
                                    .1F));

    @Inject(
            method =
                    "extractRenderState(Lcom/hbm/blockentity/machine/rbmk/RBMKRodBlockEntity;Lcom/hbm/client/render/RBMKFuelRodRenderer$State;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("TAIL"),
            remap = false)
    private void cursed$captureColor(
            RBMKRodBlockEntity owner,
            RBMKFuelRodRenderer.State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking,
            CallbackInfo callback) {
        ((com.leafia.client.RBMKFuelColorState) (java.lang.Object) (state))
                .cursed$glowProfile(
                        ((com.leafia.blockentity.machine.rbmk.CursedRBMKFuelColor) (owner))
                                .cursed$glowProfile());
    }

    @WrapOperation(
            method =
                    "submit(Lcom/hbm/client/render/RBMKFuelRodRenderer$State;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V",
                            ordinal = 1),
            remap = false)
    private void cursed$sourceGlow(
            SubmitNodeCollector collector,
            PoseStack poses,
            RenderType type,
            SubmitNodeCollector.CustomGeometryRenderer geometry,
            Operation<Void> original,
            @Local(argsOnly = true) RBMKFuelRodRenderer.State state) {
        int profile =
                ((com.leafia.blockentity.machine.rbmk.CursedRBMKFuelColor)
                                (java.lang.Object) (state))
                        .cursed$glowProfile();
        if (profile == 0) {
            original.call(collector, poses, type, geometry);
            return;
        }
        int height = Math.max(0, state.layers - 1), light = state.lightCoords;
        original.call(
                collector,
                poses,
                cursed$glows.get(profile),
                (SubmitNodeCollector.CustomGeometryRenderer)
                        (pose, output) -> {
                            for (float y = 0; y <= height; y += .25F) {
                                Vertices.emit(
                                        output, pose, -.5F, y, -.5F, -1, 0, 0, light, 0, 0, 1);
                                Vertices.emit(output, pose, -.5F, y, .5F, -1, 0, 0, light, 0, 0, 1);
                                Vertices.emit(output, pose, .5F, y, .5F, -1, 0, 0, light, 0, 0, 1);
                                Vertices.emit(output, pose, .5F, y, -.5F, -1, 0, 0, light, 0, 0, 1);
                            }
                        });
    }
}
