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

import com.hbm.client.render.flywheel.PackedQuadMesh;
import dev.engine_room.flywheel.api.model.Mesh;
import net.minecraft.util.ARGB;

public final class RainbowGeometry {
    public static final float[] OFFSETS = new float[9];
    public static final float[][] VERTICES = new float[9][];

    static {
        float offset = 0;
        for (int shell = 0; shell < 9; shell++, offset += .12F / 8) {
            OFFSETS[shell] = offset;
            VERTICES[shell] =
                    new float[] {
                        offset, -offset, 0, offset, offset, 0, offset, offset, 4, offset, -offset,
                                4,
                        -offset, -offset, 0, offset, -offset, 0, offset, -offset, 4, -offset,
                                -offset, 4,
                        -offset, offset, 0, -offset, -offset, 0, -offset, -offset, 4, -offset,
                                offset, 4,
                        offset, offset, 0, -offset, offset, 0, -offset, offset, 4, offset, offset, 4
                    };
        }
    }

    private RainbowGeometry() {}

    public static int color(int flags, int shell) {
        return ARGB.colorFromFloat(
                1, channel(flags, 0, shell), channel(flags, 1, shell), channel(flags, 2, shell));
    }

    private static float channel(int flags, int channel, int shell) {
        return (flags & 1 << channel) != 0 ? 1 : Math.max(0, 1 - OFFSETS[shell] * 8.333F);
    }

    public static Mesh mesh(int shell) {
        var mesh = PackedQuadMesh.builder(4);
        var vertices = VERTICES[shell];
        for (int v = 0; v < vertices.length; v += 3)
            mesh.vertex(vertices[v], vertices[v + 1], vertices[v + 2], -1);
        return mesh.build();
    }
}
