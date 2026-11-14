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

package com.leafia.client.render;

import com.leafia.client.SellacityWeatherState;
import com.leafia.world.biome.CursedBiomes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class SellacityWeather {
    public static final Identifier TEXTURE = Identifier.parse("leafia:textures/acidicrain.png");

    private SellacityWeather() {}

    public static boolean acidic(ClientLevel level, BlockPos position) {
        var biome = level.getBiome(position);
        return biome.is(CursedBiomes.BARRENS) || biome.is(CursedBiomes.RUINS);
    }

    public static void capture(ClientLevel level, Vec3 camera, WeatherRenderState state) {
        var output = (SellacityWeatherState) (Object) state;
        int count = state.rainColumns.size();
        if (count == 0) {
            output.leafia$rainTextureRunCount(0);
            return;
        }
        var runs = output.leafia$rainTextureRuns(count);
        var sample = new BlockPos.MutableBlockPos();
        int previous = 0, runCount = 0;
        for (int i = 0; i < count; i++) {
            var column = state.rainColumns.get(i);
            int current =
                    acidic(level, sample.set(column.x(), Mth.floor(camera.y), column.z())) ? -1 : 1;
            if (previous != 0 && current != previous) runs[runCount++] = previous * i;
            previous = current;
        }
        runs[runCount++] = previous * count;
        output.leafia$rainTextureRunCount(runCount);
    }
}
