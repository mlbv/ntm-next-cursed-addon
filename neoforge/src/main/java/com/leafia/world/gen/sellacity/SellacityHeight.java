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
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

public final class SellacityHeight implements DensityFunction {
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
    private static final KeyDispatchDataCodec<SellacityHeight> DISPATCH =
            KeyDispatchDataCodec.of(CODEC);
    private final DensityFunction offset, factor;
    private final boolean offsetPart, amplified;
    private final SellacityMask mask;
    private final SellacityDepthNoise depth;

    public SellacityHeight(
            DensityFunction offset, DensityFunction factor, boolean offsetPart, boolean amplified) {
        this(offset, factor, offsetPart, amplified, null, null);
    }

    private SellacityHeight(
            DensityFunction offset,
            DensityFunction factor,
            boolean offsetPart,
            boolean amplified,
            SellacityMask mask,
            SellacityDepthNoise depth) {
        this.offset = offset;
        this.factor = factor;
        this.offsetPart = offsetPart;
        this.amplified = amplified;
        this.mask = mask;
        this.depth = depth;
    }

    public DensityFunction offset() {
        return offset;
    }

    public DensityFunction factor() {
        return factor;
    }

    public boolean offsetPart() {
        return offsetPart;
    }

    public boolean amplified() {
        return amplified;
    }

    public static DensityFunction.Visitor seededVisitor(
            DensityFunction.Visitor original, long seed) {
        return new DensityFunction.Visitor() {
            private SellacityMask mask;
            private SellacityDepthNoise depth;

            @Override
            public DensityFunction apply(DensityFunction function) {
                var wired = original.apply(function);
                if (!(wired instanceof SellacityHeight height)) return wired;
                if (mask == null) {
                    mask = new SellacityMask(seed);
                    depth = new SellacityDepthNoise(seed);
                }
                return new SellacityHeight(
                        height.offset,
                        height.factor,
                        height.offsetPart,
                        height.amplified,
                        mask,
                        depth);
            }

            @Override
            public DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder noise) {
                return original.visitNoise(noise);
            }
        };
    }

    private static DensityFunction nativePart(DensityFunction function, boolean offsetPart) {
        while (function instanceof DensityFunctions.HolderHolder holder)
            function = holder.function().value();
        if (function instanceof SellacityHeight height)
            return nativePart(offsetPart ? height.offset : height.factor, offsetPart);
        return function;
    }

    @Override
    public DensityFunction mapChildren(DensityFunction.Visitor visitor) {
        return new SellacityHeight(
                visitor.apply(nativePart(offset, true)),
                visitor.apply(nativePart(factor, false)),
                offsetPart,
                amplified,
                mask,
                depth);
    }

    @Override
    public double minValue() {
        return Double.NEGATIVE_INFINITY;
    }

    @Override
    public double maxValue() {
        return Double.POSITIVE_INFINITY;
    }

    @Override
    public KeyDispatchDataCodec<SellacityHeight> codec() {
        return DISPATCH;
    }

    @Override
    public void fillArray(double[] output, DensityFunction.ContextProvider provider) {
        provider.fillAllDirectly(output, this);
    }

    @Override
    public double compute(DensityFunction.FunctionContext context) {
        if (!SellacityWorldConfig.enabled()) return (offsetPart ? offset : factor).compute(context);
        int qx = Math.floorDiv(context.blockX(), 4), qz = Math.floorDiv(context.blockZ(), 4);
        boolean affected = false;
        for (int dx = -2; dx <= 2 && !affected; dx++)
            for (int dz = -2; dz <= 2 && !affected; dz++) affected = mask.at(qx + dx, qz + dz) != 0;
        if (!affected) return (offsetPart ? offset : factor).compute(context);
        double shapedDepth = depth.shaped(qx, qz);
        float center = height(mask.at(qx, qz), qx, context.blockY(), qz, shapedDepth);
        float sumH = 0, sumV = 0, sumW = 0;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                int nx = qx + dx, nz = qz + dz, kind = mask.at(nx, nz);
                float h = height(kind, nx, context.blockY(), nz, shapedDepth);
                float variation;
                if (kind == 0) {
                    float nativeFactor =
                            (float)
                                    factor.compute(
                                            new DensityFunction.SinglePointContext(
                                                    nx * 4, context.blockY(), nz * 4));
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
                ? SellacityHeightMath.mean(h, shapedDepth) / 128D - 1D
                : SellacityHeightMath.factor(v);
    }

    private float height(int kind, int qx, int y, int qz, double shapedDepth) {
        if (kind == 0) {
            double mean =
                    (offset.compute(new DensityFunction.SinglePointContext(qx * 4, y, qz * 4)) + 1D)
                            * 128D;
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
            default -> throw new IllegalArgumentException("Unknown Sellacity height kind " + kind);
        };
    }
}
