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

import com.leafia.client.SellacityWeatherState;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherRenderState.class)
public abstract class MixinWeatherRenderState implements SellacityWeatherState {
    @Unique private int[] leafia$rainTextureRuns = new int[0];
    @Unique private int leafia$rainTextureRunCount;

    @Override
    public int[] leafia$rainTextureRuns(int capacity) {
        if (leafia$rainTextureRuns.length < capacity)
            leafia$rainTextureRuns = new int[Math.max(capacity, leafia$rainTextureRuns.length * 2)];
        return leafia$rainTextureRuns;
    }

    @Override
    public int leafia$rainTextureRunCount() {
        return leafia$rainTextureRunCount;
    }

    @Override
    public void leafia$rainTextureRunCount(int count) {
        leafia$rainTextureRunCount = count;
    }

    @Inject(method = "reset", at = @At("TAIL"))
    private void leafia$resetRainTextures(CallbackInfo ci) {
        leafia$rainTextureRunCount = 0;
    }
}
