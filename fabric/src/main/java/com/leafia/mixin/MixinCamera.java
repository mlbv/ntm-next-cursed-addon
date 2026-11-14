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

import com.leafia.client.DigammaClientEffects;
import com.leafia.client.SeismicPresentation;
import com.leafia.client.render.DfcCameraEffects;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.*;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class MixinCamera {
    @Shadow @Final private Quaternionf rotation;
    @Shadow @Final private Vector3f forwards, up, left;
    @Shadow private int matrixPropertiesDirty;

    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Shadow
    public abstract Vec3 position();

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void leafia$effects(float partial, CallbackInfo callback) {
        var pose = DfcCameraEffects.sample();
        var inverse = new Quaternionf(pose.rotation()).conjugate();
        rotation.mul(inverse);
        new Vector3f(0, 0, -1).rotate(rotation, forwards);
        new Vector3f(0, 1, 0).rotate(rotation, up);
        new Vector3f(-1, 0, 0).rotate(rotation, left);
        var translation =
                new Vector3f(
                                (float) -pose.translation().x,
                                (float) -pose.translation().y,
                                (float) -pose.translation().z)
                        .rotate(rotation);
        setPosition(position().add(translation.x, translation.y, translation.z));
        matrixPropertiesDirty |= 3;
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void leafia$jitter(float partialTick, CallbackInfo callback) {
        double jitter = DigammaClientEffects.cameraJitter();
        if (jitter == 0) return;
        var offset = new Vector3f((float) -jitter, 0, 0).rotate(rotation);
        setPosition(position().add(offset.x, offset.y, offset.z));
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void leafia$earthquake(float partialTick, CallbackInfo callback) {
        var offset =
                new Vector3f(-SeismicPresentation.cameraX(), -SeismicPresentation.cameraY(), 0)
                        .rotate(rotation);
        setPosition(position().add(offset.x, offset.y, offset.z));
    }
}
