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

import com.leafia.client.render.TerrainFogPayload;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
        targets =
                "net.caffeinemc.mods.sodium.client.render.chunk.UniformBufferManager$GlobalUniforms",
        remap = false)
public abstract class MixinGlobalUniforms implements TerrainFogPayload {
    @Unique private float leafia$density;
    @Unique private int leafia$flags;

    @Override
    public float leafia$density() {
        return leafia$density;
    }

    @Override
    public int leafia$flags() {
        return leafia$flags;
    }

    @Override
    public void leafia$payload(float density, int flags) {
        leafia$density = density;
        leafia$flags = flags;
    }

    @Inject(method = "equals", at = @At("RETURN"), cancellable = true)
    private void leafia$includeFrame(Object other, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            TerrainFogPayload frame = (TerrainFogPayload) other;
            cir.setReturnValue(
                    Float.floatToIntBits(leafia$density)
                                    == Float.floatToIntBits(frame.leafia$density())
                            && leafia$flags == frame.leafia$flags());
        }
    }

    @Inject(method = "hashCode", at = @At("RETURN"), cancellable = true)
    private void leafia$includeFrameHash(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(
                31 * (31 * cir.getReturnValueI() + Float.floatToIntBits(leafia$density))
                        + leafia$flags);
    }

    @Inject(
            method = "write",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/mojang/blaze3d/buffers/Std140Builder;get()Ljava/nio/ByteBuffer;"),
            remap = false)
    private void leafia$disabledFogTail(ByteBuffer bytes, CallbackInfo ci) {
        bytes.order(ByteOrder.nativeOrder()).putFloat(leafia$density).putInt(leafia$flags);
    }
}
