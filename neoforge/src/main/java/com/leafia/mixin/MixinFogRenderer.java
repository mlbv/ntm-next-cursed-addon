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

import com.leafia.client.render.CursedBiomeFog;
import com.leafia.client.render.FogOverrides;
import com.leafia.client.render.TomClientEffects;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class MixinFogRenderer {
    @Inject(method = "setupFog", at = @At("RETURN"), order = 800)
    private void leafia$digammaBiome(
            Camera camera,
            int distance,
            DeltaTracker delta,
            float darkenWorld,
            ClientLevel level,
            CallbackInfoReturnable<FogData> result) {
        var selected = FogOverrides.select(level, camera);
        boolean ranges =
                CursedBiomeFog.atmospheric(camera)
                        && (selected == null
                                || selected.density() < 0
                                || !selected.replacesColor());
        var fog = result.getReturnValue();
        CursedBiomeFog.apply(
                fog, CursedBiomeFog.sample(level, camera.entity().blockPosition()), ranges);
        TomClientEffects.applyFog(fog, level, ranges);
    }
}
