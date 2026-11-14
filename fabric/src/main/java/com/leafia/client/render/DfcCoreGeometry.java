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
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;

public final class DfcCoreGeometry {
    private DfcCoreGeometry() {}

    public static void flare(PoseStack.Pose pose, VertexConsumer buffer, int color) {
        float[] v = DfcFlareGeometry.VERTICES;
        for (int i = 0; i < v.length; i += 4) {
            int tint = v[i + 3] == 0 ? -1 : color & 0xFFFFFF;
            Vertices.emit(
                    buffer,
                    pose,
                    v[i],
                    v[i + 1],
                    v[i + 2],
                    tint,
                    0,
                    0,
                    LightCoordsUtil.FULL_BRIGHT,
                    0,
                    1,
                    0);
        }
    }

    static void tube(PoseStack.Pose pose, VertexConsumer buffer, DfcCoreSnapshot.Tube tube) {
        for (int segment = 0; segment < 6; segment++)
            for (int radial = 0; radial < 8; radial++)
                for (int corner = 0; corner < 4; corner++) {
                    boolean far = corner < 2;
                    int edge = corner == 1 || corner == 2 ? radial + 1 : radial;
                    double ratio = (segment + (far ? 1 : 0)) / 6D,
                            radius =
                                    tube.startRadius()
                                            + (tube.endRadius() - tube.startRadius())
                                                    * Math.sqrt(ratio),
                            angle = edge / (double) 8 * Math.PI * 2;
                    Vertices.emit(
                            buffer,
                            pose,
                            (float) (-Math.sin(angle) * radius),
                            (float) (Math.cos(angle) * radius),
                            (float) (-tube.distance() * ratio),
                            ARGB.colorFromFloat((float) ratio, .173F, .549F, .788F),
                            corner == 1 || corner == 2 ? 1 : 0,
                            (far ? 1 : 0) + tube.scroll(),
                            LightCoordsUtil.FULL_BRIGHT,
                            0,
                            1,
                            0);
                }
    }
}
