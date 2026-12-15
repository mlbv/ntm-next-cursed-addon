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

package com.leafia.entity.effect;

import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.explosion.vanillant.standard.CellDestruction;
import com.hbm.explosion.vanillant.standard.SinglePointExplosionEntityProcessor;
import com.hbm.util.ChunkUtil;
import com.leafia.data.CursedExplosionData;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public final class DfcFaultBlast {
    private DfcFaultBlast() {}

    public static void explode(
            ServerLevel level,
            BlockPos origin,
            float size,
            int resolution,
            int iterationLimit,
            float maximumResistance,
            boolean falling) {
        if (!CursedExplosionData.allowsDestruction(level)) return;
        var fall = new HashSet<BlockPos>();
        var blast =
                new ComposableExplosion(level, origin, size)
                        .blockSelector(
                                (explosion, world, x, y, z, strength) -> {
                                    var affected = new HashSet<BlockPos>();
                                    for (int i = 0; i < resolution; i++)
                                        for (int j = 0; j < resolution; j++)
                                            for (int k = 0; k < resolution; k++) {
                                                if (i != 0
                                                        && i != resolution - 1
                                                        && j != 0
                                                        && j != resolution - 1
                                                        && k != 0
                                                        && k != resolution - 1) continue;
                                                double
                                                        dx =
                                                                (float) i
                                                                                / ((float)
                                                                                                resolution
                                                                                        - 1)
                                                                                * 2
                                                                        - 1,
                                                        dy =
                                                                (float) j
                                                                                / ((float)
                                                                                                resolution
                                                                                        - 1)
                                                                                * 2
                                                                        - 1,
                                                        dz =
                                                                (float) k
                                                                                / ((float)
                                                                                                resolution
                                                                                        - 1)
                                                                                * 2
                                                                        - 1;
                                                double length =
                                                        Math.sqrt(dx * dx + dy * dy + dz * dz);
                                                dx /= length;
                                                dy /= length;
                                                dz /= length;
                                                float power =
                                                        strength
                                                                * (.7F
                                                                        + world.getRandom()
                                                                                        .nextFloat()
                                                                                * .6F);
                                                double px = x, py = y, pz = z;
                                                BlockState
                                                        previous = Blocks.AIR.defaultBlockState(),
                                                        beforePrevious = previous;
                                                int steps = 0;
                                                for (float step = .3F;
                                                        power > 0;
                                                        power -= step * .75F) {
                                                    var at =
                                                            new BlockPos(
                                                                    Mth.floor(px),
                                                                    Mth.floor(py),
                                                                    Mth.floor(pz));
                                                    px += dx * step;
                                                    py += dy * step;
                                                    pz += dz * step;
                                                    if (at.equals(origin)) continue;
                                                    if (++steps > iterationLimit
                                                            && iterationLimit >= 0) break;
                                                    if (level.isOutsideBuildHeight(at)) break;
                                                    BlockState state = world.getBlockState(at);
                                                    if (!state.isAir()) {
                                                        float resistance =
                                                                explosion.resistance(
                                                                        world, at, state);
                                                        if (maximumResistance >= 0
                                                                && resistance
                                                                        > maximumResistance
                                                                                * 3F
                                                                                / 5F) power = 0;
                                                        power -= (resistance + .3F) * step;
                                                        if (falling && power > 0) {
                                                            if (previous.isAir()
                                                                    || beforePrevious.isAir())
                                                                fall.add(at);
                                                            else {
                                                                beforePrevious = previous;
                                                                previous = state;
                                                                continue;
                                                            }
                                                        }
                                                    }
                                                    if (power > 0
                                                            && explosion.shouldExplodeBlock(
                                                                    world, at, state, power))
                                                        affected.add(at);
                                                    beforePrevious = previous;
                                                    previous = state;
                                                }
                                            }
                                    return affected;
                                })
                        .entityProcessor(new SinglePointExplosionEntityProcessor());
        if (falling)
            blast.blockProcessor(
                    (explosion, world, x, y, z, affected) -> {
                        for (BlockPos at : fall) {
                            BlockState state = world.getBlockState(at);
                            boolean canFall = true;
                            BlockPos down = at;
                            while (true) {
                                if (!fall.contains(down)) {
                                    canFall = false;
                                    break;
                                }
                                if (world.getBlockState(down.below()).canBeReplaced()) break;
                                down = down.below();
                            }
                            boolean visible =
                                    state.is(BlockTags.BLOCKS_MOTION)
                                            && !state.canBeReplaced()
                                            && state.getRenderShape() == RenderShape.MODEL
                                            && state.isCollisionShapeFullBlock(world, at);
                            if (canFall
                                    && visible
                                    && !state.hasBlockEntity()
                                    && world.getRandom().nextInt(5) > 0) {
                                var entity = FallingBlockEntity.fall(level, at, state);
                                entity.time = 1;
                            } else
                                ChunkUtil.replaceEmptied(
                                        level,
                                        at,
                                        Blocks.AIR.defaultBlockState(),
                                        Block.UPDATE_ALL);
                        }
                    });
        else blast.blockProcessor(CellDestruction.decay());
        blast.explode();
        level.playSound(
                null,
                origin,
                SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.BLOCKS,
                4,
                (1 + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * .2F) * .7F);
        if (falling) ignite(level, blast.getBlockSnapshot(), RandomSource.create());
    }

    public static void ignite(ServerLevel level, Iterable<BlockPos> affected, RandomSource random) {
        for (BlockPos at : affected) {
            boolean replace = random.nextInt(3) == 0;
            if (level.getBlockState(at).isAir()
                    && level.getBlockState(at.below()).isCollisionShapeFullBlock(level, at.below())
                    && replace) level.setBlockAndUpdate(at, Blocks.FIRE.defaultBlockState());
        }
    }
}
