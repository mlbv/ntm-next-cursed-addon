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

import com.leafia.client.render.SourceDrawTint;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderType.class)
public abstract class MixinRenderType implements SourceDrawTint {
    @Unique
    private float leafia$tintRed = 1,
            leafia$tintGreen = 1,
            leafia$tintBlue = 1,
            leafia$tintAlpha = 1;
    @Unique private boolean leafia$tintBound;

    @Override
    public void leafia$setSourceTint(float red, float green, float blue, float alpha) {
        if (leafia$tintBound) throw new IllegalStateException("Draw tint already assigned");
        if (!(red >= 0
                && red <= 1
                && green >= 0
                && green <= 1
                && blue >= 0
                && blue <= 1
                && alpha >= 0
                && alpha <= 1)) throw new IllegalArgumentException("Draw tint outside [0,1]");
        leafia$tintRed = red;
        leafia$tintGreen = green;
        leafia$tintBlue = blue;
        leafia$tintAlpha = alpha;
        leafia$tintBound = true;
    }

    @Redirect(
            method = "writeDynamicTransforms",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/DynamicGpuData;writeTransform(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"),
            require = 1)
    private GpuBufferSlice leafia$sourceColor(
            DynamicGpuData uniforms, Matrix4f modelView, Matrix4f texture) {
        if (!leafia$tintBound) return uniforms.writeTransform(modelView, texture);
        return uniforms.writeTransform(
                modelView,
                new Vector4f(leafia$tintRed, leafia$tintGreen, leafia$tintBlue, leafia$tintAlpha),
                new Vector3f(),
                texture);
    }
}
