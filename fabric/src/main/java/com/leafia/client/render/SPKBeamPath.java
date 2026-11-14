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

final class SPKBeamPath {
    private final Random random = new Random();
    double[] x = new double[0], y = new double[0], z = new double[0];
    int count;
    private int previousSeed = -1;
    private int previousSegments = -1;
    private double previousLength = -1;
    private boolean previousImproved;

    boolean update(double length, int segments, int seed) {
        return update(length, segments, seed, true);
    }

    boolean update(double length, int segments, int seed, boolean improved) {
        if (length == previousLength
                && segments == previousSegments
                && seed == previousSeed
                && improved == previousImproved) return false;
        previousLength = length;
        previousSegments = segments;
        previousSeed = seed;
        previousImproved = improved;
        if (segments <= 0 || length <= 0) throw new IllegalArgumentException("Empty SPK beam");
        if (x.length <= segments) {
            x = new double[segments + 1];
            y = new double[segments + 1];
            z = new double[segments + 1];
        }
        count = 0;
        random.setSeed(seed);
        double step = length / segments;
        for (int index = 0; index <= segments; index++) {
            double px = 0, pz = 0;
            if (!improved || index != 0 && index != segments) {
                float multiplier = improved ? random.nextFloat() : 1;
                float angle = (float) (Math.PI * 2 * random.nextFloat());
                if (improved && random.nextInt(3) == 0) continue;
                px = 1 / 16D * multiplier * Mth.cos(angle);
                pz = -1 / 16D * multiplier * Mth.sin(angle);
            }
            x[count] = px;
            y[count] = step * index;
            z[count] = pz;
            count++;
        }
        return true;
    }

    void write(PoseStack.Pose pose, VertexConsumer buffer) {
        for (int point = 1; point < count; point++) {
            for (int layer = 1; layer <= 2; layer++) {
                float radius = (.666F / 16F) / 2 * layer;
                int color = layer == 1 ? 0xFF9A9A9A : 0xFF64001E;
                double ax = x[point - 1], ay = y[point - 1], az = z[point - 1];
                double bx = x[point], by = y[point], bz = z[point];
                Vertices.emitOpenPrism(buffer, pose, ax, ay, az, bx, by, bz, radius, color);
            }
        }
    }
}
