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

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

public final class SellacityBiomeSource extends BiomeSource {
    public static final MapCodec<SellacityBiomeSource> CODEC =
            RecordCodecBuilder.mapCodec(
                    instance ->
                            instance.group(
                                            BiomeSource.CODEC
                                                    .fieldOf("source")
                                                    .forGetter(source -> source.delegate),
                                            RegistryOps
                                                    .<Biome, SellacityBiomeSource>retrieveElement(
                                                            CursedBiomes.BARRENS),
                                            RegistryOps
                                                    .<Biome, SellacityBiomeSource>retrieveElement(
                                                            CursedBiomes.RUINS),
                                            RegistryOps
                                                    .<Biome, SellacityBiomeSource>retrieveElement(
                                                            CursedBiomes.DESOLATION))
                                    .apply(instance, SellacityBiomeSource::new));

    private final BiomeSource delegate;
    private final Holder<Biome> barrens, ruins, desolation;

    public SellacityBiomeSource(
            BiomeSource delegate,
            Holder<Biome> barrens,
            Holder<Biome> ruins,
            Holder<Biome> desolation) {
        this.delegate = unwrap(delegate);
        this.barrens = barrens;
        this.ruins = ruins;
        this.desolation = desolation;
    }

    public static BiomeSource unwrap(BiomeSource source) {
        while (source instanceof SellacityBiomeSource wrapped) source = wrapped.delegate;
        return source;
    }

    @Override
    protected MapCodec<SellacityBiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(
                delegate.possibleBiomes().stream(), Stream.of(barrens, ruins, desolation));
    }

    private Holder<Biome> biome(int kind) {
        return switch (kind) {
            case 1 -> barrens;
            case 2 -> ruins;
            case 3 -> desolation;
            default -> throw new IllegalArgumentException("Unknown Sellacity biome kind " + kind);
        };
    }

    @Override
    public BiomeResolver createResolver(Climate.Sampler sampler) {
        var original = delegate.createResolver(sampler);
        var mask =
                ((com.leafia.world.gen.sellacity.SellacityClimateSampler)
                                (java.lang.Object) (sampler))
                        .leafia$sellacityMask();
        return (x, y, z) -> {
            int kind = mask.at(x, z);
            return kind == 0 ? original.getNoiseBiome(x, y, z) : biome(kind);
        };
    }

    @Override
    public BiomeResolver createResolverForChunk(
            Climate.Sampler sampler,
            int minX,
            int minY,
            int minZ,
            int sizeX,
            int sizeY,
            int sizeZ) {
        var original =
                delegate.createResolverForChunk(sampler, minX, minY, minZ, sizeX, sizeY, sizeZ);
        var mask =
                ((com.leafia.world.gen.sellacity.SellacityClimateSampler)
                                (java.lang.Object) (sampler))
                        .leafia$sellacityMask()
                        .area(minX, minZ, sizeX, sizeZ);
        return (x, y, z) -> {
            int kind = mask[x - minX + (z - minZ) * sizeX];
            return kind == 0 ? original.getNoiseBiome(x, y, z) : biome(kind);
        };
    }
}
