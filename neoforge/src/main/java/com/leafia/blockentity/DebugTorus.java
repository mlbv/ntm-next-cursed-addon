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

package com.leafia.blockentity;

import com.hbm.util.ChunkUtil;
import com.leafia.blocks.machine.apr.APRComponentBlock;
import com.leafia.blocks.machine.apr.APRComponentContent;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class DebugTorus {
    private DebugTorus() {}

    public static Map<BlockPos, BlockState> sourceStates(BlockPos pos) {
        var result = new HashMap<BlockPos, BlockState>();
        circle(result, pos.below(), 6.5, 3, false);
        circle(result, pos.below(), 5.5, 3, false);
        circle(result, pos.below(), 7, 3, false);
        circle(result, pos.below(), 5, 3, false);
        circle(result, pos, 6, 5, true);
        return result;
    }

    private static void circle(
            Map<BlockPos, BlockState> result,
            BlockPos center,
            double radius,
            int depth,
            boolean inner) {
        double subdivisions = Math.floor(radius * 2 * Math.PI / 4);
        for (int i = 0; i <= subdivisions; i++) {
            double angle = Math.toRadians(i / subdivisions * 90);
            int x = (int) Math.floor(.5 - Math.sin(angle) * (radius - .25));
            int z = (int) Math.floor(.5 - Math.cos(angle) * (radius - .25));
            var hull =
                    APRComponentContent.state(
                            x == 0 || z == 0
                                    ? APRComponentBlock.Type.SUPPORT
                                    : APRComponentBlock.Type.HULL_ASSEMBLED);
            for (int y = 0; y >= -depth; y--) {
                var state =
                        inner && y < 0 && y > -depth
                                ? APRComponentContent.state(APRComponentBlock.Type.BLADES)
                                : hull;
                result.put(center.offset(x, y, z), state);
                result.put(center.offset(-x, y, z), state);
                result.put(center.offset(x, y, -z), state);
                result.put(center.offset(-x, y, -z), state);
            }
        }
    }

    public static boolean place(ServerLevel level, BlockPos pos) {
        var states = sourceStates(pos);
        for (var position : states.keySet())
            if (ChunkUtil.blockStateIfLoaded(level, position) == null) return false;
        for (var entry : states.entrySet())
            level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_ALL);
        return true;
    }
}
