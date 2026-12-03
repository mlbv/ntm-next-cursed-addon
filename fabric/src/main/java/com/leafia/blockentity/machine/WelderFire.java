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

package com.leafia.blockentity.machine;

import com.hbm.platform.Platform;
import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

public final class WelderFire {
    private WelderFire() {}

    public static void spread(ServerLevel level, BlockPos origin) {
        spread(level, origin, 2);
    }

    public static void spread(ServerLevel level, BlockPos origin, int radius) {
        if (!level.canSpreadFireAround(origin)) return;
        var random = level.getRandom();
        int steps = random.nextInt(3);
        if (steps > 0) {
            BlockPos at = origin;
            for (int i = 0; i < steps; i++) {
                at =
                        at.offset(
                                random.nextInt(radius * 2 + 1) - radius,
                                1,
                                random.nextInt(radius * 2 + 1) - radius);
                var state = ChunkUtil.blockStateIfLoaded(level, at);
                if (state == null) return;
                if (state.isAir()) {
                    for (Direction side : Direction.values())
                        if (burns(level, at.relative(side))) {
                            level.setBlockAndUpdate(at, Blocks.FIRE.defaultBlockState());
                            return;
                        }
                } else if (state.is(BlockTags.BLOCKS_MOTION)) return;
                Firestorm.ignite(level, at);
            }
        } else
            for (int i = 0; i < 3; i++) {
                BlockPos at =
                        origin.offset(
                                random.nextInt(radius * 2 + 1) - radius,
                                0,
                                random.nextInt(radius * 2 + 1) - radius);
                var above = ChunkUtil.blockStateIfLoaded(level, at.above());
                if (above == null) return;
                if (above.isAir() && burns(level, at))
                    level.setBlockAndUpdate(at.above(), Blocks.FIRE.defaultBlockState());
                Firestorm.ignite(level, at);
            }
    }

    private static boolean burns(ServerLevel level, BlockPos at) {
        var state = ChunkUtil.blockStateIfLoaded(level, at);
        if (state == null) return false;
        for (Direction side : Direction.values())
            if (Platform.isFlammable(level, at, state, side)) return true;
        return false;
    }
}
