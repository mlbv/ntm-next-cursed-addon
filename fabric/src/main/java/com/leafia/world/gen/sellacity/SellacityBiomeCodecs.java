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

package com.leafia.world.gen.sellacity;

import com.leafia.world.biome.CursedBiomes;
import com.leafia.world.biome.SellacityBiomeSource;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;

public final class SellacityBiomeCodecs {
    private SellacityBiomeCodecs() {}

    public static Codec<BiomeSource> decorate(Codec<BiomeSource> original) {
        return new Codec<>() {
            @Override
            public <T> DataResult<Pair<BiomeSource, T>> decode(DynamicOps<T> ops, T input) {
                return original.decode(ops, input)
                        .flatMap(
                                pair -> {
                                    var source = pair.getFirst();
                                    if (!SellacityWorldConfig.enabled())
                                        return DataResult.success(
                                                pair.mapFirst(SellacityBiomeSource::unwrap));
                                    if (source instanceof SellacityBiomeSource)
                                        return DataResult.success(pair);
                                    if (!(source instanceof MultiNoiseBiomeSource nativeSource)
                                            || !nativeSource.stable(
                                                    MultiNoiseBiomeSourceParameterLists.OVERWORLD))
                                        return DataResult.success(pair);
                                    if (!(ops instanceof RegistryOps<?> registries))
                                        return DataResult.error(
                                                () ->
                                                        "Sellacity biome source requires registry lookup");
                                    var biomes = registries.getter(Registries.BIOME).orElseThrow();
                                    return DataResult.success(
                                            pair.mapFirst(
                                                    base ->
                                                            new SellacityBiomeSource(
                                                                    base,
                                                                    biomes.getOrThrow(
                                                                            CursedBiomes.BARRENS),
                                                                    biomes.getOrThrow(
                                                                            CursedBiomes.RUINS),
                                                                    biomes.getOrThrow(
                                                                            CursedBiomes
                                                                                    .DESOLATION))));
                                });
            }

            @Override
            public <T> DataResult<T> encode(BiomeSource input, DynamicOps<T> ops, T prefix) {
                return original.encode(input, ops, prefix);
            }
        };
    }
}
