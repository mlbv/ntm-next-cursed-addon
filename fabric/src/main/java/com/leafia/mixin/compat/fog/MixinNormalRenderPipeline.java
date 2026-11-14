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

package com.leafia.mixin.compat.fog;

import com.leafia.client.render.TerrainExpFog;
import com.leafia.client.render.TerrainFogPayload;
import me.cortex.voxy.client.core.NormalRenderPipeline;
import me.cortex.voxy.client.core.rendering.Viewport;
import org.lwjgl.opengl.GL30C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(value = NormalRenderPipeline.class, remap = false)
public abstract class MixinNormalRenderPipeline {
    @Redirect(
            method = "finish",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL30C;glUniform4f(IFFFF)V"))
    private void leafia$density(
            int location,
            float x,
            float y,
            float z,
            float w,
            @Coerce Object viewport,
            int sourceDepth,
            int outputFramebuffer,
            int width,
            int height) {
        if (location == 4) {
            if (w != 0F)
                throw new IllegalStateException("Voxy's fog compositor already uses endParams.w");
            TerrainFogPayload fog =
                    ((com.leafia.client.render.TerrainFogPayload)
                            (java.lang.Object) (((Viewport<?>) viewport).fogParameters));
            int flags = fog.leafia$flags();
            if ((flags & TerrainExpFog.EXP) != 0) {
                w = fog.leafia$density();
                if ((flags & TerrainExpFog.DARKNESS) != 0) w = -w;
            }
        }
        GL30C.glUniform4f(location, x, y, z, w);
    }

    @ModifyVariable(method = "finish", at = @At("STORE"), name = "fogCoversAllRendering")
    private boolean leafia$keepAtmosphericLods(
            boolean covered,
            @Coerce Object viewport,
            int sourceDepth,
            int outputFramebuffer,
            int width,
            int height) {
        int flags =
                ((com.leafia.client.render.TerrainFogPayload)
                                (java.lang.Object) (((Viewport<?>) viewport).fogParameters))
                        .leafia$flags();
        return covered
                && ((flags & TerrainExpFog.EXP) == 0 || (flags & TerrainExpFog.DARKNESS) != 0);
    }
}
