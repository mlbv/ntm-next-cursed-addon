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

package com.leafia.blockentity.machine.apr;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.minecraft.core.BlockPos;

final class APRRequirements {
    static final byte SUPPORT = 0,
            HULL = 1,
            HULL_ASSEMBLED = 2,
            PLATING = 3,
            PLATING_DARK = 4,
            BLADES = 5,
            MECHANICAL = 6,
            COIL = 7,
            AIR = 8,
            OUTLET = 9;

    private APRRequirements() {}

    static void rebuild(Long2ByteOpenHashMap roles, int[] radii) {
        roles.clear();
        roles.defaultReturnValue((byte) -1);
        if (radii.length == 0) return;
        int largest = radii[radii.length - 1];
        for (int x = -largest; x <= largest; x++)
            for (int z = -largest; z <= largest; z++) {
                if (Math.sqrt((double) x * x + (double) z * z) > largest) continue;
                byte cover = x == 0 || z == 0 ? PLATING_DARK : PLATING;
                if (x == 0 && z == 0) cover = OUTLET;
                roles.put(BlockPos.asLong(x, -1, z), cover);
                roles.put(BlockPos.asLong(x, -2, z), MECHANICAL);
                roles.put(BlockPos.asLong(x, -3, z), MECHANICAL);
                roles.put(BlockPos.asLong(x, -4, z), MECHANICAL);
                roles.put(BlockPos.asLong(x, -5, z), cover);
            }
        for (int x = -1; x <= 1; x++)
            for (int y = -1; y >= -4; y--) {
                roles.put(BlockPos.asLong(x, y, 2), COIL);
                roles.put(BlockPos.asLong(x, y, -2), COIL);
            }
        for (int z = -1; z <= 1; z++)
            for (int y = -1; y >= -4; y--) {
                roles.put(BlockPos.asLong(2, y, z), COIL);
                roles.put(BlockPos.asLong(-2, y, z), COIL);
            }
        for (int x = -1; x <= 1; x++)
            for (int z = -1; z <= 1; z++)
                for (int y = -1; y >= -4; y--) roles.put(BlockPos.asLong(x, y, z), AIR);
        for (int radius : radii) {
            circle(roles, radius + .5, -1, 3, false);
            circle(roles, radius - .5, -1, 3, false);
            circle(roles, radius + 1D, -1, 3, false);
            circle(roles, radius - 1D, -1, 3, false);
            circle(roles, radius, 0, 5, true);
        }
    }

    private static void circle(
            Long2ByteOpenHashMap roles, double radius, int centerY, int depth, boolean inner) {
        double subdivisions = Math.floor(radius * 2 * Math.PI / 4);
        for (int index = 0; index <= subdivisions; index++) {
            double angle = Math.toRadians(index / subdivisions * 90);
            double distance = radius - .25;
            int x = (int) Math.floor(.5 - Math.sin(angle) * distance),
                    z = (int) Math.floor(.5 - Math.cos(angle) * distance);
            byte surface = x == 0 || z == 0 ? SUPPORT : HULL_ASSEMBLED;
            for (int y = 0; y >= -depth; y--) {
                byte role = inner && y < 0 && y > -depth ? BLADES : surface;
                roles.put(BlockPos.asLong(x, centerY + y, z), role);
                roles.put(BlockPos.asLong(-x, centerY + y, z), role);
                roles.put(BlockPos.asLong(x, centerY + y, -z), role);
                roles.put(BlockPos.asLong(-x, centerY + y, -z), role);
            }
        }
    }
}
