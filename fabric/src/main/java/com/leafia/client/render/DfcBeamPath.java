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

import com.hbm.render.util.Vertices;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.minecraft.util.Mth;

public final class DfcBeamPath {
    public enum Wave {
        STRAIGHT,
        SPIRAL,
        RANDOM
    }

    private final Random random = new Random();
    double[] x = new double[0], y = new double[0], z = new double[0];
    int count;
    private double previousLength = -1;
    private int previousSegments = -1, previousSeed;
    private float previousRadius;
    private Wave previousWave;

    public boolean update(double length, int segments, int seed, float radius, Wave wave) {
        if (length == previousLength
                && segments == previousSegments
                && seed == previousSeed
                && radius == previousRadius
                && wave == previousWave) return false;
        previousLength = length;
        previousSegments = segments;
        previousSeed = seed;
        previousRadius = radius;
        previousWave = wave;
        if (segments <= 0 || length <= 0) throw new IllegalArgumentException("Empty DFC beam");
        if (x.length <= segments) {
            x = new double[segments + 1];
            y = new double[segments + 1];
            z = new double[segments + 1];
        }
        count = 0;
        random.setSeed(seed);
        double step = length / segments;
        for (int i = 0; i <= segments; i++) {
            double px = 0, pz = 0;
            if (wave != Wave.STRAIGHT && !(wave == Wave.RANDOM && (i == 0 || i == segments))) {
                if (wave == Wave.SPIRAL) {
                    float a = (float) Math.PI * seed / 180F, b = (float) Math.PI * 45F / 180F * i;
                    double firstX = (double) radius * Mth.cos(a),
                            firstZ = -(double) radius * Mth.sin(a);
                    px = firstX * Mth.cos(b) + firstZ * Mth.sin(b);
                    pz = firstZ * Mth.cos(b) - firstX * Mth.sin(b);
                } else {
                    float multiplier = random.nextFloat();
                    double scaled = radius * (double) multiplier;
                    float angle = (float) (Math.PI * 2 * random.nextFloat());
                    if (random.nextInt(3) == 0) continue;
                    px = scaled * Mth.cos(angle);
                    pz = -scaled * Mth.sin(angle);
                }
            }
            x[count] = px;
            y[count] = step * i;
            z[count] = pz;
            count++;
        }
        return true;
    }

    public void write(
            PoseStack.Pose pose,
            VertexConsumer buffer,
            int layers,
            float thickness,
            int outer,
            int inner) {
        for (int point = 1; point < count; point++)
            for (int layer = 1; layer <= layers; layer++) {
                float radius = thickness / layers * layer;
                int color =
                        layers == 1
                                ? outer
                                : interpolate(inner, outer, (float) (layer - 1) / (layers - 1));
                color |= 0xFF000000;
                double ax = x[point - 1],
                        ay = y[point - 1],
                        az = z[point - 1],
                        bx = x[point],
                        by = y[point],
                        bz = z[point];
                Vertices.emitOpenPrism(buffer, pose, ax, ay, az, bx, by, bz, radius, color);
            }
    }

    private static int interpolate(int a, int b, float fraction) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            float first = (a >> shift) & 255, second = (b >> shift) & 255;
            out |= ((int) (first + (second - first) * fraction) & 255) << shift;
        }
        return out;
    }
}
