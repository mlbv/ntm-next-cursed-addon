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

package com.leafia.explosion;

import com.hbm.explosion.vanillant.ComposableExplosion;
import com.leafia.inventory.fluid.CoriumReactions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class SteamExplosion {
    private SteamExplosion() {}

    public static boolean contact(ServerLevel level, BlockPos pos, Block source) {
        var state = CoriumReactions.loaded(level, pos);
        if (state == null || !state.is(source)) return false;
        boolean water = false;
        for (Direction direction : Direction.VALUES) {
            var neighbor = CoriumReactions.loaded(level, pos.relative(direction));
            if (neighbor != null && neighbor.getFluidState().is(FluidTags.WATER)) {
                water = true;
                break;
            }
        }
        if (!water) return false;
        int count = waterCells(level, pos);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        float radius = count / 40F + 12;
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        level.playSound(
                null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4, pitch(level));
        level.playSound(
                null, x, y, z, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 9, pitch(level));
        new ComposableExplosion(level, pos, radius)
                .blockSelector(new SteamBlastAllocator(32))
                .blockProcessor(new SteamBlockProcessor())
                .entityProcessor(new SteamEntityProcessor(level))
                .effects(new SteamExplosionEffects())
                .explode();
        return true;
    }

    public static int waterCells(ServerLevel level, BlockPos center) {
        int count = 0;
        var cursor = new BlockPos.MutableBlockPos();
        for (int x = -10; x <= 10; x++)
            for (int y = -10; y <= 10; y++)
                for (int z = -10; z <= 10; z++) {
                    cursor.setWithOffset(center, x, y, z);
                    var state = CoriumReactions.loaded(level, cursor);
                    if (state != null && state.getFluidState().is(FluidTags.WATER)) count++;
                }
        return count;
    }

    private static float pitch(ServerLevel level) {
        return (1 + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F) * 0.7F;
    }
}
