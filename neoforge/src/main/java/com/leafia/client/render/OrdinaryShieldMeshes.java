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

import com.hbm.render.loader.GroupObject;
import com.hbm.render.loader.HFRWavefrontObject;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;

public final class OrdinaryShieldMeshes {
    private static final HFRWavefrontObject MESH =
            new HFRWavefrontObject(
                    "shield plate and handle",
                    List.of(
                            box("plate", 0, 0, -6, -11, -2, 12, 22, 1),
                            box("handle", 26, 0, -1, -3, -1, 2, 6, 6)));

    private OrdinaryShieldMeshes() {}

    private static GroupObject box(
            String name,
            int u,
            int v,
            float x,
            float y,
            float z,
            float width,
            float height,
            float depth) {
        var cube =
                new ModelPart.Cube(
                        u,
                        v,
                        x,
                        y,
                        z,
                        width,
                        height,
                        depth,
                        0,
                        0,
                        0,
                        false,
                        64,
                        64,
                        EnumSet.allOf(Direction.class));
        var vertices = new float[6 * 4 * 5];
        int at = 0;
        for (var polygon : cube.polygons)
            for (var vertex : polygon.vertices()) {
                vertices[at++] = vertex.x() / 16;
                vertices[at++] = vertex.y() / 16;
                vertices[at++] = vertex.z() / 16;
                vertices[at++] = vertex.u();
                vertices[at++] = vertex.v();
            }
        return GroupObject.ofPosUv(name, vertices);
    }

    public static HFRWavefrontObject mesh() {
        return MESH;
    }
}
