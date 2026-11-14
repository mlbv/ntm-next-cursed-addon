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

package com.leafia.entity.effect;

import net.minecraft.util.Mth;

public final class TorexMotion {
    private TorexMotion() {}

    public record Vector(double x, double y, double z) {}

    public static Vector toroidal(
            double centerX,
            double centerY,
            double centerZ,
            double particleX,
            double particleY,
            double particleZ,
            double roller,
            float yaw,
            double speed) {
        double deltaX = centerX - particleX;
        double deltaY = centerY - particleY;
        double deltaZ = centerZ - particleZ;
        double distance = (float) Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
        double perimeterDistance = distance / roller - 1D;
        double curve = 1D - Math.pow(Math.E, -perimeterDistance);
        float turn = (float) (curve * Math.PI * 0.5D);
        double radialX = -deltaX / perimeterDistance;
        double radialY = -deltaY / perimeterDistance;
        double radialZ = -deltaZ / perimeterDistance;
        float cosine = Mth.cos(turn), sine = Mth.sin(turn);
        double x = centerX + (radialX * cosine + radialY * sine) - particleX;
        double y = centerY + (radialY * cosine - radialX * sine) - particleY;
        double z = centerZ + radialZ - particleZ;
        double length = (float) Math.sqrt(x * x + y * y + z * z);
        if (length < 1.0E-4D) {
            x = 0;
            y = 0;
            z = 0;
        } else {
            x /= length;
            y /= length;
            z /= length;
        }
        float yawCosine = Mth.cos(yaw), yawSine = Mth.sin(yaw);
        return new Vector(
                (x * yawCosine + z * yawSine) * speed,
                y * speed,
                (z * yawCosine - x * yawSine) * speed);
    }
}
