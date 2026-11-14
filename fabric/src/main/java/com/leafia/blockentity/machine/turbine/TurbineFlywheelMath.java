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

package com.leafia.blockentity.machine.turbine;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class TurbineFlywheelMath {
    private TurbineFlywheelMath() {}

    public static double radius(int size) {
        return (size / 2 * 2 + 1) / 2D + 1;
    }

    public static double damage(double weight, double rps) {
        return Math.max(0, Math.pow(weight, .5D) / 2D * rps);
    }

    public static Vec3 rotateFeet(Vec3 feet, Vec3 center, Direction forward, double deltaAngle) {
        double multiplier = forward == Direction.SOUTH || forward == Direction.WEST ? 1D : -1D;
        var offset = new Vector3d(feet.x - center.x, feet.y - center.y, feet.z - center.z);
        new Quaterniond()
                .rotationAxis(
                        Math.toRadians(deltaAngle * -multiplier),
                        forward.getStepX(),
                        0,
                        forward.getStepZ())
                .transform(offset);
        return new Vec3(offset.x + center.x, offset.y + center.y, offset.z + center.z);
    }

    public static boolean intersects(
            Vec3 feet, double height, double width, Vec3 center, Direction forward, double radius) {
        double horizontal =
                forward.getAxis() == Direction.Axis.X ? feet.z - center.z : feet.x - center.x;
        double vertical = feet.y - center.y, threshold = radius - 1 + .25D + width / 2;
        return Math.hypot(horizontal, vertical) < threshold
                || Math.hypot(horizontal, vertical + height) < threshold;
    }
}
