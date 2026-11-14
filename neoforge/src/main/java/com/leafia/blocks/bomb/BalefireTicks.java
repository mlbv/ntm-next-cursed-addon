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

package com.leafia.blocks.bomb;

import com.hbm.blocks.bomb.BalefireBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlocks;
import com.leafia.inventory.fluid.CoriumReactions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class BalefireTicks {
    private BalefireTicks() {}

    public static void tick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        var block = (BalefireBlock) state.getBlock();
        if (!level.canSpreadFireAround(pos) || !loadedArea(level, pos)) {
            level.scheduleTick(pos, block, 30 + random.nextInt(35));
            return;
        }
        if (!state.canSurvive(level, pos)) {
            level.removeBlock(pos, false);
            return;
        }
        var below = pos.below();
        boolean permanent = level.getBlockState(below).is(CursedBlocks.BALEONITE.get());
        int age = state.getValue(FireBlock.AGE);
        if (age < 15) {
            state = state.setValue(FireBlock.AGE, age + random.nextInt(3) / 2);
            level.setBlock(pos, state, 4);
        }
        level.scheduleTick(pos, block, 30 + random.nextInt(35));

        var neighbor = new BlockPos.MutableBlockPos();
        if (!permanent) {
            if (!neighborBurns(level, pos, neighbor)) {
                if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP) || age > 3)
                    level.removeBlock(pos, false);
                return;
            }
            if (!Platform.isFlammable(level, below, level.getBlockState(below), Direction.UP)
                    && age == 15
                    && random.nextInt(4) == 0) {
                level.removeBlock(pos, false);
                return;
            }
        }

        boolean humid =
                level.environmentAttributes()
                        .getValue(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, pos);
        int adjustment = humid ? -50 : 0;
        catchFire(
                block,
                level,
                neighbor.setWithOffset(pos, 1, 0, 0),
                100 + adjustment,
                random,
                age,
                Direction.WEST);
        catchFire(
                block,
                level,
                neighbor.setWithOffset(pos, -1, 0, 0),
                100 + adjustment,
                random,
                age,
                Direction.EAST);
        catchFire(
                block,
                level,
                neighbor.setWithOffset(pos, 0, -1, 0),
                80 + adjustment,
                random,
                age,
                Direction.UP);
        catchFire(
                block,
                level,
                neighbor.setWithOffset(pos, 0, 1, 0),
                80 + adjustment,
                random,
                age,
                Direction.DOWN);
        catchFire(
                block,
                level,
                neighbor.setWithOffset(pos, 0, 0, -1),
                100 + adjustment,
                random,
                age,
                Direction.SOUTH);
        catchFire(
                block,
                level,
                neighbor.setWithOffset(pos, 0, 0, 1),
                100 + adjustment,
                random,
                age,
                Direction.NORTH);

        var target = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = -1; y <= 4; y++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    target.setWithOffset(pos, x, y, z);
                    int encouragement = neighborEncouragement(level, target, neighbor);
                    if (encouragement <= 0) continue;
                    int chance =
                            (encouragement + 40 + level.getDifficulty().getId() * 7) / (age + 30);
                    if (humid) chance /= 2;
                    int limit = y > 1 ? 100 + (y - 1) * 100 : 100;
                    if (chance > 0
                            && random.nextInt(limit) <= chance
                            && (!level.isRaining()
                                    || level.getBlockState(target.below())
                                            .is(CursedBlocks.BALEONITE.get()))) {
                        level.setBlock(
                                target,
                                state.setValue(
                                        FireBlock.AGE, Math.min(15, age + random.nextInt(5) / 4)),
                                3);
                    }
                }
            }
        }
    }

    private static boolean loadedArea(ServerLevel level, BlockPos pos) {
        for (int x = (pos.getX() - 2) >> 4; x <= (pos.getX() + 2) >> 4; x++)
            for (int z = (pos.getZ() - 2) >> 4; z <= (pos.getZ() + 2) >> 4; z++)
                if (MultiblockCoreBlock.readableChunk(level, x << 4, z << 4) == null) return false;
        return true;
    }

    private static @Nullable BlockState read(ServerLevel level, BlockPos pos) {
        if (pos.getY() < level.getMinY() || pos.getY() >= level.getMaxY())
            return level.getBlockState(pos);
        return CoriumReactions.loaded(level, pos);
    }

    private static boolean neighborBurns(
            ServerLevel level, BlockPos pos, BlockPos.MutableBlockPos neighbor) {
        for (var direction : Direction.VALUES) {
            neighbor.setWithOffset(
                    pos, direction.getStepX(), direction.getStepY(), direction.getStepZ());
            var state = read(level, neighbor);
            if (state != null
                    && Platform.isFlammable(level, neighbor, state, direction.getOpposite()))
                return true;
        }
        return false;
    }

    private static int neighborEncouragement(
            ServerLevel level, BlockPos pos, BlockPos.MutableBlockPos neighbor) {
        var state = read(level, pos);
        if (state == null || !state.isAir()) return 0;
        int result = 0;
        for (var direction : Direction.VALUES) {
            neighbor.setWithOffset(
                    pos, direction.getStepX(), direction.getStepY(), direction.getStepZ());
            var next = read(level, neighbor);
            if (next != null)
                result =
                        Math.max(
                                result,
                                Platform.igniteOdds(
                                        level, neighbor, next, direction.getOpposite()));
        }
        return result;
    }

    private static void catchFire(
            BalefireBlock block,
            ServerLevel level,
            BlockPos pos,
            int chance,
            RandomSource random,
            int age,
            Direction face) {
        var burnt = read(level, pos);
        int odds = burnt == null ? 0 : burnt.getFlammability((BlockGetter) level, pos, face);
        if (random.nextInt(chance) >= odds) return;
        if (random.nextInt(age + 10) < 8 && !level.isRainingAt(pos)) {
            level.setBlock(
                    pos,
                    block.defaultBlockState()
                            .setValue(FireBlock.AGE, Math.min(15, age + random.nextInt(5) / 4)),
                    3);
        } else {
            level.setBlock(pos, CursedBlocks.ASH_BALEFIRE.get().defaultBlockState(), 3);
        }
        if (burnt.is(Blocks.TNT)) TntBlock.prime(level, pos);
    }
}
