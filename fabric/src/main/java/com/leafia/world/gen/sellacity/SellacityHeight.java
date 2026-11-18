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
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.BitRandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public record SellacityHeight(
        DensityFunction offset, DensityFunction factor, boolean offsetPart, boolean amplified)
        implements DensityFunction {
    public static final MapCodec<SellacityHeight> CODEC =
            RecordCodecBuilder.mapCodec(
                    instance ->
                            instance.group(
                                            DensityFunction.CODEC
                                                    .fieldOf("offset")
                                                    .forGetter(SellacityHeight::offset),
                                            DensityFunction.CODEC
                                                    .fieldOf("factor")
                                                    .forGetter(SellacityHeight::factor),
                                            Codec.BOOL
                                                    .fieldOf("offset_part")
                                                    .forGetter(SellacityHeight::offsetPart),
                                            Codec.BOOL
                                                    .optionalFieldOf("amplified", false)
                                                    .forGetter(SellacityHeight::amplified))
                                    .apply(instance, SellacityHeight::new));

    private static DensityFunction nativePart(DensityFunction function, boolean offsetPart) {
        while (function instanceof DensityFunctions.HolderHolder holder)
            function = holder.function().value();
        if (function instanceof SellacityHeight height)
            return nativePart(offsetPart ? height.offset : height.factor, offsetPart);
        return function;
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return new SellacityHeight(
                rule.rewrite(nativePart(offset, true)),
                rule.rewrite(nativePart(factor, false)),
                offsetPart,
                amplified);
    }

    @Override
    public int domainAxes() {
        return nativePart(offset, true).domainAxes()
                | nativePart(factor, false).domainAxes()
                | AXIS_X
                | AXIS_Z;
    }

    @Override
    public Interval range() {
        return Interval.INFINITE;
    }

    @Override
    public MapCodec<SellacityHeight> codec() {
        return CODEC;
    }

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        var originalOffset = nativePart(offset, true).compileSampler(context);
        var originalFactor = nativePart(factor, false).compileSampler(context);
        if (!SellacityWorldConfig.enabled()) return offsetPart ? originalOffset : originalFactor;
        var maskRandom = (BitRandomSource) context.createEndIslandRandom();
        var depthRandom = (BitRandomSource) context.createEndIslandRandom();
        return new Sampler(
                originalOffset,
                originalFactor,
                offsetPart,
                amplified,
                domainAxes(),
                new SellacityMask(maskRandom::nextInt, () -> sourceDouble(maskRandom)),
                new SellacityDepthNoise(depthRandom::nextInt, () -> sourceDouble(depthRandom)));
    }

    private static double sourceDouble(BitRandomSource random) {
        return (((long) random.next(26) << 27) + random.next(27)) * 0x1.0p-53;
    }

    private record Sampler(
            DensitySampler offset,
            DensitySampler factor,
            boolean offsetPart,
            boolean amplified,
            int axes,
            SellacityMask mask,
            SellacityDepthNoise depth)
            implements DensitySampler {
        @Override
        public float sampleValue(SamplerContext context, int x, int y, int z) {
            int qx = Math.floorDiv(x, 4), qz = Math.floorDiv(z, 4);
            boolean affected = false;
            for (int dx = -2; dx <= 2 && !affected; dx++)
                for (int dz = -2; dz <= 2 && !affected; dz++)
                    affected = mask.at(qx + dx, qz + dz) != 0;
            if (!affected) return (offsetPart ? offset : factor).sampleValue(context, x, y, z);
            double shapedDepth = depth.shaped(qx, qz);
            float center = height(mask.at(qx, qz), context, qx, y, qz, shapedDepth);
            float sumH = 0, sumV = 0, sumW = 0;
            for (int dx = -2; dx <= 2; dx++)
                for (int dz = -2; dz <= 2; dz++) {
                    int nx = qx + dx, nz = qz + dz, kind = mask.at(nx, nz);
                    float h = height(kind, context, nx, y, nz, shapedDepth);
                    float variation;
                    if (kind == 0) {
                        float nativeFactor = factor.sampleValue(context, nx * 4, y, nz * 4);
                        if (!(nativeFactor > 0))
                            throw new IllegalStateException(
                                    "Sellacity encountered a nonpositive native terrain factor");
                        variation = (.75F / nativeFactor - .1F) / .9F;
                    } else {
                        variation = biome(kind).variation;
                        if (amplified) variation = 1F + variation * 4F;
                    }
                    float weight = SellacityHeightMath.weight(dx, dz) / (h + 2F);
                    if (h > center) weight /= 2F;
                    sumH += h * weight;
                    sumV += variation * weight;
                    sumW += weight;
                }
            if (!(sumW > 0))
                throw new IllegalStateException(
                        "Sellacity terrain profile has nonpositive total weight");
            float h = sumH / sumW, v = sumV / sumW;
            return offsetPart
                    ? (float) (SellacityHeightMath.mean(h, shapedDepth) / 128D - 1D)
                    : (float) SellacityHeightMath.factor(v);
        }

        private float height(
                int kind, SamplerContext context, int qx, int y, int qz, double shapedDepth) {
            if (kind == 0) {
                double mean = (offset.sampleValue(context, qx * 4, y, qz * 4) + 1D) * 128D;
                return (float) ((mean - 63.75D - 6.8D * shapedDepth) / 17D);
            }
            float h = biome(kind).baseHeight;
            return amplified ? 1F + h * 2F : h;
        }

        private static CursedBiomes.Natural biome(int kind) {
            return switch (kind) {
                case 1 -> CursedBiomes.Natural.BARRENS;
                case 2 -> CursedBiomes.Natural.RUINS;
                case 3 -> CursedBiomes.Natural.DESOLATION;
                default ->
                        throw new IllegalArgumentException("Unknown Sellacity height kind " + kind);
            };
        }

        @Override
        public void sampleVolume(
                SamplerContext context, DensityBuffer output, DensityVolume volume) {
            if ((axes & AXIS_Y) != 0) {
                DensitySampler.sampleVolumeNaive(context, output, volume, this);
                return;
            }
            for (int z = 0; z < volume.sizeZ(); z++)
                for (int x = 0; x < volume.sizeX(); x++) {
                    float value =
                            sampleValue(
                                    context,
                                    volume.blockX(x),
                                    volume.minBlockY(),
                                    volume.blockZ(z));
                    for (int y = 0; y < volume.sizeY(); y++)
                        output.set(volume.indexUnchecked(x, y, z), value);
                }
        }
    }
}
