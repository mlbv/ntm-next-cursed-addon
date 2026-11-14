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

package com.leafia.items.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class CursedItemAiming {
    private CursedItemAiming() {}

    public static BlockHitResult lastAir(Vec3 from, Vec3 to) {
        Vec3 delta = to.subtract(from);
        double x = Math.abs(delta.x), y = Math.abs(delta.y), z = Math.abs(delta.z);
        Direction forward;
        double major;
        if (x >= y && x >= z) {
            major = x;
            forward = delta.x > 0 ? Direction.EAST : Direction.WEST;
        } else if (y >= x && y >= z) {
            major = y;
            forward = delta.y > 0 ? Direction.UP : Direction.DOWN;
        } else {
            major = z;
            forward = delta.z > 0 ? Direction.SOUTH : Direction.NORTH;
        }
        double step = Math.floor(major);
        double pivotX =
                forward.getAxis() == Direction.Axis.X
                        ? step * Math.signum(delta.x)
                        : delta.x / major * step;
        double pivotY =
                forward.getAxis() == Direction.Axis.Y
                        ? step * Math.signum(delta.y)
                        : delta.y / major * step;
        double pivotZ =
                forward.getAxis() == Direction.Axis.Z
                        ? step * Math.signum(delta.z)
                        : delta.z / major * step;
        Vec3 intended = from.add(pivotX, pivotY, pivotZ);
        Vec3 snapped =
                from.add(
                        Math.ceil(Math.abs(pivotX)) * Math.signum(delta.x),
                        Math.ceil(Math.abs(pivotY)) * Math.signum(delta.y),
                        Math.ceil(Math.abs(pivotZ)) * Math.signum(delta.z));
        return BlockHitResult.miss(intended, forward, BlockPos.containing(snapped));
    }
}
