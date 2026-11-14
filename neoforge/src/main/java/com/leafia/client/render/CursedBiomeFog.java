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

import com.leafia.world.CursedWorldClientConfig;
import com.leafia.world.biome.CursedBiomes;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FogType;
import org.jspecify.annotations.Nullable;

public final class CursedBiomeFog {
    private CursedBiomeFog() {}

    public static int sample(ClientLevel level, BlockPos position) {
        int counts = 0;
        boolean forced = CursedWorldClientConfig.schizoMode();
        var sample = new BlockPos.MutableBlockPos();
        for (int x = -3; x <= 3; x++)
            for (int z = -3; z <= 3; z++) {
                var biome =
                        level.getBiome(
                                sample.set(
                                        position.getX() + x * 5,
                                        position.getY(),
                                        position.getZ() + z * 5));
                int kind =
                        biome.is(CursedBiomes.BARRENS)
                                ? 0
                                : biome.is(CursedBiomes.DESOLATION)
                                        ? 1
                                        : biome.is(CursedBiomes.RUINS)
                                                ? 2
                                                : biome.is(CursedBiomes.DIGAMMA_CRATER) || forced
                                                        ? 3
                                                        : -1;
                if (kind >= 0) counts += 1 << (kind * 6);
            }
        return counts;
    }

    public static int count(int samples, int kind) {
        return (samples >>> (kind * 6)) & 63;
    }

    public static boolean atmospheric(Camera camera) {
        var type = camera.getFluidInCamera();
        if (type == FogType.NONE) type = FogType.ATMOSPHERIC;
        for (var environment : FogRenderer.FOG_ENVIRONMENTS)
            if (environment.isApplicable(type, camera.entity()))
                return environment instanceof AtmosphericFogEnvironment;
        throw new IllegalStateException("No native fog environment applies to the camera");
    }

    public static FogOverrides.@Nullable Selection select(ClientLevel level, Camera camera) {
        if (!atmospheric(camera)) return null;
        int ruins = count(sample(level, camera.entity().blockPosition()), 2);
        if (ruins == 0) return null;
        return FogOverrides.Selection.density(.75F * (ruins / 49F));
    }

    public static void apply(FogData fog, int samples, boolean ranges) {
        if (samples == 0) return;
        if (ranges) {
            fog.environmentalStart = range(fog.environmentalStart, samples, true);
            fog.environmentalEnd = range(fog.environmentalEnd, samples, false);
            fog.renderDistanceStart = range(fog.renderDistanceStart, samples, true);
            fog.renderDistanceEnd = range(fog.renderDistanceEnd, samples, false);
            fog.skyEnd = range(fog.skyEnd, samples, false);
            fog.cloudEnd = range(fog.cloudEnd, samples, false);
        }
        double red = fog.color.x, green = fog.color.y, blue = fog.color.z;
        for (int kind = 0; kind < 4; kind++) {
            int count = count(samples, kind);
            if (count == 0) continue;
            int color =
                    switch (kind) {
                        case 0 -> 0xc05a39;
                        case 1 -> 0x5c5b66;
                        case 2 -> 0x242318;
                        default -> 0;
                    };
            double alpha = count / 49F;
            red += (((color >>> 16) & 255) / 255D - red) * alpha;
            green += (((color >>> 8) & 255) / 255D - green) * alpha;
            blue += ((color & 255) / 255D - blue) * alpha;
        }
        fog.color.x = (float) red;
        fog.color.y = (float) green;
        fog.color.z = (float) blue;
    }

    private static float range(float original, int samples, boolean start) {
        float result = original;
        for (int kind = 0; kind < 4; kind++) {
            int count = count(samples, kind);
            if (count == 0) continue;
            float multiplier =
                    start
                            ? switch (kind) {
                                case 0 -> .2F;
                                case 1 -> .8F;
                                case 2 -> 1;
                                default -> 0;
                            }
                            : switch (kind) {
                                case 0 -> .6F;
                                case 1 -> .9F;
                                case 2 -> 1;
                                default -> .4F;
                            };
            result += (original * multiplier - result) * (count / 49F);
        }
        return result;
    }
}
