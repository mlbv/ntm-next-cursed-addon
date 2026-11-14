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

import com.hbm.client.particle.InstanceParticle;
import com.hbm.client.particle.QuadParticleVisual;
import com.leafia.client.AnimatedUvParticle;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = QuadParticleVisual.class, remap = false)
public abstract class MixinQuadParticleVisual {
    @Shadow @Final private Particle particle;
    @Shadow @Final private InstanceParticle instance;

    @Inject(
            method = "writeFrame",
            at = @At(value = "INVOKE", target = "Lcom/hbm/particle/QuadParticle;interpX(F)D"))
    private void leafia$animatedUv(float partialTick, CallbackInfo callback) {
        if (particle instanceof AnimatedUvParticle uv)
            instance.uvRegion(uv.u0(), uv.v0(), uv.u1() - uv.u0(), uv.v1() - uv.v0());
    }
}
