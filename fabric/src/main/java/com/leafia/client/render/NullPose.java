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

import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class NullPose {
    public static final String[] PARTS = {
        "head", "body", "right_arm", "left_arm", "right_leg", "left_leg", "hat"
    };

    private NullPose() {}

    public static Matrix4f[] parts(
            float bodyYaw,
            float headYaw,
            float pitch,
            float age,
            double jitterX,
            double jitterY,
            double jitterZ) {
        Matrix4f root =
                new Matrix4f()
                        .rotateY((180F - bodyYaw) * Mth.DEG_TO_RAD)
                        .scale(-1F, -1F, 1F)
                        .translate(0F, -1.501F, 0F)
                        .translate((float) jitterX, (float) jitterY, (float) jitterZ);
        float idleZ = Mth.cos(age * .09F) * .05F + .05F, idleX = Mth.sin(age * .067F) * .05F;
        float yaw = (headYaw - bodyYaw) * .017453292F, tilt = pitch * .017453292F;
        return new Matrix4f[] {
            part(root, 0, 0, 0, tilt, yaw, 0),
            new Matrix4f(root),
            part(root, -5, 2, 0, idleX, 0, idleZ),
            part(root, 5, 2, 0, -idleX, 0, -idleZ),
            part(root, -1.9F, 12, .1F, 0, 0, 0),
            part(root, 1.9F, 12, .1F, 0, 0, 0),
            part(root, 0, 0, 0, tilt, yaw, 0)
        };
    }

    private static Matrix4f part(
            Matrix4f root, float x, float y, float z, float rx, float ry, float rz) {
        return new Matrix4f(root)
                .translate(x / 16F, y / 16F, z / 16F)
                .rotateZ(rz)
                .rotateY(ry)
                .rotateX(rx);
    }
}
