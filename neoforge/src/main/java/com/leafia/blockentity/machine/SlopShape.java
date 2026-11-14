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

import com.hbm.blocks.ModBlocks;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class SlopShape {
    public enum Role {
        CONTROLLER,
        CASING,
        GLASS,
        INTERIOR
    }

    public record Scan(boolean readable, boolean formed, int sources) {}

    private SlopShape() {}

    public static BlockPos center(BlockPos core, Direction facing) {
        return core.relative(facing.getOpposite(), 2).above(2);
    }

    public static void visit(BlockPos core, Direction facing, BiConsumer<BlockPos, Role> visitor) {
        var center = center(core, facing);
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++)
                for (int y = -2; y <= 2; y++) {
                    var position = center.offset(x, y, z);
                    visitor.accept(position, role(core, position, x, y, z));
                }
    }

    private static Role role(BlockPos core, BlockPos position, int x, int y, int z) {
        return position.equals(core)
                ? Role.CONTROLLER
                : Math.abs(x) <= 1 && Math.abs(y) <= 1 && Math.abs(z) <= 1
                        ? Role.INTERIOR
                        : (Math.abs(x) == 2 && Math.abs(y) == 2)
                                        || (Math.abs(z) == 2 && Math.abs(y) == 2)
                                        || (Math.abs(x) == 2 && Math.abs(z) == 2)
                                ? Role.CASING
                                : Role.GLASS;
    }

    public static Scan scan(Level level, BlockPos core, Direction facing) {
        var center = center(core, facing);
        var forward = facing.getOpposite();
        var right = forward.getClockWise();
        boolean readable = true, formed = true;
        int sources = 0;
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++)
                for (int y = -2; y <= 2; y++) {
                    var position = center.offset(x, y, z);
                    var role = role(core, position, x, y, z);
                    var state = ChunkUtil.blockStateIfLoaded(level, position);
                    if (state == null) readable = false;
                    else if (!accepts(role, state)) formed = false;
                    if (role == Role.INTERIOR && source(state)) {
                        int dx = position.getX() - core.getX(),
                                dz = position.getZ() - core.getZ(),
                                depth = dx * forward.getStepX() + dz * forward.getStepZ(),
                                across = dx * right.getStepX() + dz * right.getStepZ();
                        sources |=
                                1
                                        << ((position.getY() - core.getY() - 1) * 9
                                                + (across + 1) * 3
                                                + depth
                                                - 1);
                    }
                }
        return new Scan(readable, formed, sources);
    }

    public static boolean accepts(Role role, @Nullable BlockState state) {
        if (state == null) return false;
        return switch (role) {
            case CONTROLLER -> state.is(CursedBlocks.SLOP_REACTOR.get());
            case CASING -> state.is(CursedBlocks.SLOP_REACTOR_CASING.get());
            case GLASS -> state.is(CursedBlocks.SLOP_REACTOR_GLASS.get());
            case INTERIOR -> state.isAir() || state.is(ModBlocks.TOXIC_BLOCK.get());
        };
    }

    public static BlockPos fuelCell(BlockPos core, Direction facing, int height, int cell) {
        return core.relative(facing.getOpposite(), 1 + cell % 3)
                .relative(facing.getOpposite().getClockWise(), cell / 3 - 1)
                .above(height);
    }

    public static boolean source(@Nullable BlockState state) {
        return state != null
                && state.is(ModBlocks.TOXIC_BLOCK.get())
                && state.getValue(LiquidBlock.LEVEL) == 0;
    }

    public static int fuelSources(Level level, BlockPos core, Direction facing) {
        int result = 0;
        for (int height = 1; height <= 3; height++)
            for (int cell = 0; cell < 9; cell++)
                if (source(
                        ChunkUtil.blockStateIfLoaded(level, fuelCell(core, facing, height, cell))))
                    result |= 1 << ((height - 1) * 9 + cell);
        return result;
    }
}
