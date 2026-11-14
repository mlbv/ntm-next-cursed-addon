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

package com.leafia.world;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public final class CursedCraterExposure {
    private CursedCraterExposure() {}

    public static boolean underground(Entity entity) {
        var level = entity.level();
        var pos = entity.blockPosition();
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
        while (pos.getY() < level.getMaxY() && level.getBlockState(pos).liquid()) pos = pos.above();
        return pos.getY() <= surface - 8;
    }

    public static boolean underground(Entity entity, LevelChunk column) {
        var pos = entity.blockPosition();
        int surface =
                column.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX() & 15, pos.getZ() & 15)
                        + 1;
        while (pos.getY() < entity.level().getMaxY() && column.getBlockState(pos).liquid())
            pos = pos.above();
        return pos.getY() <= surface - 8;
    }
}
