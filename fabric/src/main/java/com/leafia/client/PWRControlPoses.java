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

package com.leafia.client;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public final class PWRControlPoses {
    private PWRControlPoses() {}

    public static boolean endVisible(double displacement, int cell) {
        return Mth.positiveModulo(displacement, 1) != 0 || displacement - (cell + 1) + 1 > 0;
    }

    public static AABB bounds(BlockPos top, int height, double position, boolean modern) {
        double radius = modern ? 7 / 16D : 5 / 16D, displacement = position * height;
        return new AABB(
                        top.getX() + .5 - radius,
                        top.getY() - height + 1 + displacement,
                        top.getZ() + .5 - radius,
                        top.getX() + .5 + radius,
                        top.getY() + 1 + displacement,
                        top.getZ() + .5 + radius)
                .inflate(1 / 1024D);
    }
}
