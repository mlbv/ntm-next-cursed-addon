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

import com.leafia.entity.effect.LeafiaTorexEntity;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

public record LeafiaTorexFrame(
        float[] x,
        float[] y,
        float[] z,
        float[] size,
        int[] additive,
        int[] smoke,
        int[] additiveLight,
        int[] smokeLight,
        float[] flareX,
        float[] flareY,
        float[] flareZ,
        float flareSize,
        int flareColor,
        int flareLight,
        boolean flash,
        float flashSize,
        float flashY,
        int flashColor,
        float extent) {
    public static LeafiaTorexFrame extract(LeafiaTorexEntity entity, float partial) {
        var sorted = new ArrayList<>(entity.lceCloudlets);
        Vec3 player = Minecraft.getInstance().player.position();
        sorted.removeIf(cloud -> cloud.type == LeafiaTorexEntity.TorexType.CONDENSATION);
        sorted.sort((a, b) -> Double.compare(distance(b, player), distance(a, player)));
        int n = sorted.size();
        float[] x = new float[n], y = new float[n], z = new float[n], size = new float[n];
        int[] additive = new int[n],
                smoke = new int[n],
                additiveLight = new int[n],
                smokeLight = new int[n];
        float extent = 0;
        for (int i = 0; i < n; i++) {
            var cloud = sorted.get(i);
            var position = cloud.getInterpPos(partial);
            x[i] = (float) (position.x - entity.getX());
            y[i] = (float) (position.y - entity.getY());
            z[i] = (float) (position.z - entity.getZ());
            size[i] = cloud.getScale();
            float brightness = .75F * cloud.colorMod;
            Vec3 color = cloud.getInterpColor(partial);
            float alpha = cloud.getAlpha();
            float r = Math.max(0, (float) color.x * brightness),
                    g = Math.max(0, (float) color.y * brightness),
                    b = Math.max(0, (float) color.z * brightness);
            int br = (int) Math.max(48, Math.min((r + g + b) / 3D, 1) * 240);
            additiveLight[i] = br | br << 16;
            r = Math.min(1, r);
            g = Math.min(1, g);
            b = Math.min(1, b);
            additive[i] =
                    ARGB.colorFromFloat(
                            alpha,
                            Math.max(r * 1.2F - .2F, 0),
                            Math.max(g * 1.2F - .2F, 0),
                            Math.max(b * 1.2F - .2F, 0));
            r = Math.max(.35F, (float) color.x * brightness);
            g = Math.max(.35F, (float) color.y * brightness);
            b = Math.max(.35F, (float) color.z * brightness);
            br = (int) Math.max(48, Math.min((r + g + b) / 3D, 1) * 240);
            smokeLight[i] = br | br << 16;
            r = Math.min(1, r);
            g = Math.min(1, g);
            b = Math.min(1, b);
            float br2 = ((r + g + b) / 3 - .25F) * 1.5F;
            smoke[i] = ARGB.colorFromFloat(alpha * Math.max(0, 1 - Math.max(br2, 0)), r, g, b);
            extent =
                    Math.max(
                            extent,
                            (float) Math.sqrt(x[i] * x[i] + y[i] * y[i] + z[i] * z[i])
                                    + 2 * size[i]);
        }
        float scale = (float) entity.getScaleVal(),
                age = entity.age() + partial,
                flareDuration = scale * 600;
        float flareAlpha =
                (float) Math.min(1, (flareDuration - Math.min(age, flareDuration)) / flareDuration);
        int flareCount = entity.age() < flareDuration + 1 ? 3 : 0;
        float[] fx = new float[flareCount], fy = new float[flareCount], fz = new float[flareCount];
        Random random = new Random(entity.getId());
        float flareSize = (float) (10 * entity.rollerSize);
        for (int i = 0; i < flareCount; i++) {
            fx[i] = (float) (random.nextGaussian() * .5F * entity.rollerSize);
            fy[i] =
                    (float)
                            ((float) (random.nextGaussian() * .5F * entity.rollerSize)
                                    + entity.coreHeight);
            fz[i] = (float) (random.nextGaussian() * .5F * entity.rollerSize);
            extent =
                    Math.max(
                            extent,
                            (float) Math.sqrt(fx[i] * fx[i] + fy[i] * fy[i] + fz[i] * fz[i])
                                    + 2 * flareSize);
        }
        float flashDuration = scale * 15;
        boolean flash = age <= flashDuration * 12 / 2;
        double intensity = age / flashDuration * 2;
        float flashSize;
        double flashAlpha;
        if (intensity < 1) {
            double ease = 1 - Math.pow(1 - intensity, 2);
            flashSize = scale * (float) ease;
            flashAlpha = 1;
        } else {
            flashSize = scale * (float) Math.sqrt(Math.min(intensity, 20));
            flashAlpha = Math.max(1 - Math.sqrt((intensity - 1) / 8), 0);
        }
        flashSize *= 50;
        if (flash) extent = Math.max(extent, .8F * (float) entity.coreHeight + 7.1F * flashSize);
        return new LeafiaTorexFrame(
                x,
                y,
                z,
                size,
                additive,
                smoke,
                additiveLight,
                smokeLight,
                fx,
                fy,
                fz,
                flareSize,
                ARGB.colorFromFloat(flareAlpha, 1, 1, 1),
                (int) (flareAlpha * 240) * 0x10001,
                flash,
                flashSize,
                .8F * (float) entity.coreHeight,
                ARGB.colorFromFloat((float) flashAlpha, 1, 1, 1),
                extent);
    }

    private static double distance(LeafiaTorexEntity.Cloudlet cloud, Vec3 player) {
        double x = player.x - cloud.initPosX,
                y = player.y - cloud.initPosY,
                z = player.z - cloud.initPosZ;
        return x * x + y * y + z * z;
    }
}
