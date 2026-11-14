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

package com.leafia.blockentity.machine.elevator;

import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.util.ChunkUtil;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ElevatorLinks {
    private ElevatorLinks() {}

    public static @Nullable ElevatorPulleyBlockEntity pulley(Level level, BlockPos position) {
        return ChunkUtil.blockEntityIfLoaded(level, position)
                        instanceof ElevatorPulleyBlockEntity pulley
                ? pulley
                : null;
    }

    public static @Nullable ElevatorPulleyBlockEntity above(Level level, BlockPos center) {
        if (level instanceof ServerLevel server) return ElevatorPulleyIndex.above(server, center);
        for (int y = Math.max(center.getY(), level.getMinY()); y <= level.getMaxY(); y++) {
            var position = new BlockPos(center.getX(), y, center.getZ());
            if (ChunkUtil.chunkIfLoaded(level, position) == null) return null;
            var pulley = pulley(level, position);
            if (pulley != null) return pulley;
        }
        return null;
    }

    public static @Nullable ElevatorFloorBlockEntity floor(Level level, BlockPos position) {
        var state = ChunkUtil.blockStateIfLoaded(level, position);
        if (state == null) return null;
        var core = MultiblockSurface.coreOfAny(level, position, state);
        if (core == null) return null;
        return ChunkUtil.blockEntityIfLoaded(level, core) instanceof ElevatorFloorBlockEntity floor
                ? floor
                : null;
    }

    public static OptionalInt floorAt(Level level, BlockPos center) {
        for (var direction : Direction.Plane.HORIZONTAL) {
            var at = center.relative(direction);
            var floor = floor(level, at);
            if (floor != null && floor.getBlockPos().equals(at))
                return OptionalInt.of(floor.floor());
        }
        return OptionalInt.empty();
    }

    public static @Nullable BlockPos exterior(Level level, Vec3 position, float yaw, int side) {
        Vec3 offset = new Vec3(0, 0, -1).yRot((float) Math.toRadians(side * 90 - yaw));
        var at = BlockPos.containing(position.add(offset).add(0, .5, 0));
        var floor = floor(level, at);
        return floor == null || !floor.getBlockPos().equals(at) ? null : floor.getBlockPos();
    }

    public static boolean loaded(Level level, AABB bounds) {
        for (int x = ((int) Math.floor(bounds.minX)) >> 4;
                x <= ((int) Math.floor(bounds.maxX)) >> 4;
                x++)
            for (int z = ((int) Math.floor(bounds.minZ)) >> 4;
                    z <= ((int) Math.floor(bounds.maxZ)) >> 4;
                    z++)
                if (ChunkUtil.chunkIfLoaded(level, new BlockPos(x << 4, level.getMinY(), z << 4))
                        == null) return false;
        return true;
    }
}
