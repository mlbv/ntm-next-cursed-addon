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

package com.leafia.world.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public final class CursedBiomes {
    public static final ResourceKey<Biome> DIGAMMA_CRATER =
            ResourceKey.create(Registries.BIOME, Identifier.parse("leafia:digamma_crater"));
    public static final ResourceKey<Biome> BARRENS =
            ResourceKey.create(Registries.BIOME, Identifier.parse("leafia:barrens"));
    public static final ResourceKey<Biome> DESOLATION =
            ResourceKey.create(Registries.BIOME, Identifier.parse("leafia:outer_barrens"));
    public static final ResourceKey<Biome> RUINS =
            ResourceKey.create(Registries.BIOME, Identifier.parse("leafia:iturnedmcto7dtd"));

    public enum Natural {
        BARRENS(CursedBiomes.BARRENS, .126F, .004F, 1.5F, .7F, 0xc05a39, 0x3b3c34, 0x56362a),
        DESOLATION(CursedBiomes.DESOLATION, .126F, .8004F, 1.5F, .7F, 0x5c5b66, 0x3b3c34, 0x56362a),
        RUINS(CursedBiomes.RUINS, .1F, 0, 1.52F, .85F, 0x242318, 0x0a0909, 0x0a0909);

        public final ResourceKey<Biome> key;
        public final float baseHeight, variation, temperature, rainfall;
        public final int sky, grass, foliage;

        Natural(
                ResourceKey<Biome> key,
                float baseHeight,
                float variation,
                float temperature,
                float rainfall,
                int sky,
                int grass,
                int foliage) {
            this.key = key;
            this.baseHeight = baseHeight;
            this.variation = variation;
            this.temperature = temperature;
            this.rainfall = rainfall;
            this.sky = sky;
            this.grass = grass;
            this.foliage = foliage;
        }
    }

    private CursedBiomes() {}
}
