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

package com.leafia.mixin.compat.fog.space;

import com.hbm.api.client.ShaderPacks;
import com.leafia.client.render.SpaceFogMedium;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.hbmspace.client.fog.TerrainExpFog", remap = false)
public abstract class MixinTerrainExpFog {
    @Shadow @Final private static int EXP;

    @Inject(method = "flags", at = @At("HEAD"), cancellable = true)
    private static void leafia$medium(
            float density, boolean darknessSelected, CallbackInfoReturnable<Integer> callback) {
        var selected = SpaceFogMedium.selected;
        if (selected != null)
            callback.setReturnValue(!ShaderPacks.inUse() && selected.density() >= 0 ? EXP : 0);
    }
}
