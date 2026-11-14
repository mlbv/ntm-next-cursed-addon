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

import java.util.Random;
import org.joml.Matrix4f;
import org.joml.Vector3f;

final class DfcFlareGeometry {
    static final float[] VERTICES = build();

    private DfcFlareGeometry() {}

    private static float[] build() {
        var random = new Random(432L);
        var matrix = new Matrix4f();
        float[] vertices = new float[300 * 3 * 4 * 4];
        int at = 0;
        for (int fan = 0; fan < 300; fan++) {
            matrix.rotateX((float) Math.toRadians(random.nextFloat() * 360))
                    .rotateY((float) Math.toRadians(random.nextFloat() * 360))
                    .rotateZ((float) Math.toRadians(random.nextFloat() * 360))
                    .rotateX((float) Math.toRadians(random.nextFloat() * 360))
                    .rotateY((float) Math.toRadians(random.nextFloat() * 360));
            float length = random.nextFloat() * 20 + 15, width = random.nextFloat() * 2 + 3;
            Vector3f[] points = {
                new Vector3f(),
                new Vector3f(-.866F * width, length, -.5F * width),
                new Vector3f(.866F * width, length, -.5F * width),
                new Vector3f(0, length, width)
            };
            for (var point : points) matrix.transformPosition(point);
            for (int triangle = 0; triangle < 3; triangle++)
                for (int corner : new int[] {0, triangle + 1, (triangle + 1) % 3 + 1, 0}) {
                    var point = points[corner];
                    vertices[at++] = point.x;
                    vertices[at++] = point.y;
                    vertices[at++] = point.z;
                    vertices[at++] = corner == 0 ? 0 : 1;
                }
        }
        return vertices;
    }
}
