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

import com.hbm.client.render.BeamRenderer;
import com.hbm.entity.projectile.BulletBeamBaseEntity;
import com.leafia.entity.projectile.AMRifleBeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeamRenderer.class)
public abstract class MixinRenderBeam {
    @Inject(
            method =
                    "extractRenderState(Lcom/hbm/entity/projectile/BulletBeamBaseEntity;Lcom/hbm/client/render/BeamRenderer$State;F)V",
            at = @At("TAIL"),
            remap = false)
    private void leafia$snapshotHue(
            BulletBeamBaseEntity entity,
            BeamRenderer.State state,
            float partial,
            CallbackInfo callback) {
        if (entity instanceof AMRifleBeam beam)
            ((com.leafia.client.AMRifleBeamColorState) (state)).leafia$beamHue(beam.renderHue());
    }
}
