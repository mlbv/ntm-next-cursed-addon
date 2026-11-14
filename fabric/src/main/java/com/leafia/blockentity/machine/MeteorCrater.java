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
import com.hbm.blocks.generic.SellafieldSlakedBlock;
import com.hbm.entity.projectile.MeteorEntity;
import com.leafia.packet.MeteorImpactPayload;
import com.leafia.packet.MeteorShakePayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class MeteorCrater {
    private static final int RADIUS = 13;
    private static final int MAX_DEPTH = 8;

    private MeteorCrater() {}

    private record Debris(BlockPos at, BlockState state) {}

    public static void falling(ServerLevel level, MeteorEntity meteor) {
        if (!meteor.safe && level.getGameTime() % 5 == 0)
            MeteorShakePayload.send(level, meteor.blockPosition(), false);
    }

    public static void impact(ServerLevel level, MeteorEntity meteor) {
        double offset = meteor.getDeltaMovement().z * 4;
        BlockPos center =
                BlockPos.containing(meteor.getX() + offset, meteor.getY(), meteor.getZ() + offset);
        MeteorImpactPayload.send(
                level, meteor.getX() + offset, meteor.getY(), meteor.getZ() + offset);
        MeteorShakePayload.send(level, center, true);
        carve(level, center, level.getRandom());
    }

    public static void carve(ServerLevel level, BlockPos center, RandomSource random) {
        List<Debris> debris = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        double lavaLine = center.getY() - MAX_DEPTH + MAX_DEPTH * .3;
        for (int ox = -RADIUS; ox <= RADIUS; ox++) {
            for (int oz = -RADIUS; oz <= RADIUS; oz++) {
                double horizontal = Math.sqrt(ox * ox + oz * oz);
                double ratio = horizontal / RADIUS;
                int depth = (int) Math.ceil(MAX_DEPTH * Math.max(1 - ratio, 0)) - random.nextInt(2);
                if (depth <= 0) continue;
                int x = center.getX() + ox, z = center.getZ() + oz;
                if (!level.hasChunksAt(x - 1, z - 1, x + 1, z + 1)) continue;
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
                for (int y = top; y > top - depth; y--) {
                    if (y <= level.getMinY()) break;
                    cursor.set(x, y, z);
                    if (random.nextInt(5) == 0) {
                        BlockState state = level.getBlockState(cursor);
                        if (state.getRenderShape() != RenderShape.INVISIBLE && !state.liquid()) {
                            double move = 1 - Math.sqrt(cursor.distSqr(center)) / RADIUS * .5;
                            if (move > 0) {
                                double amount =
                                        move * move * RADIUS * (.95 * random.nextDouble() * .5)
                                                + RADIUS / 2D;
                                if (horizontal > 0)
                                    debris.add(
                                            new Debris(
                                                    BlockPos.containing(
                                                            x + ox / horizontal * amount,
                                                            y,
                                                            z + oz / horizontal * amount),
                                                    state));
                            }
                        }
                    }
                    if (y < lavaLine) {
                        level.setBlock(cursor, Blocks.LAVA.defaultBlockState(), Block.UPDATE_ALL);
                    } else {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                        if (y == top - depth + 1 && random.nextInt(8) == 0)
                            level.setBlock(
                                    cursor, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
                int shade = (int) (Math.pow(Math.max(1 - ratio * 1.1, 0), .65) * 8);
                for (int y = top - depth; y > top - depth - 3; y--) {
                    if (y <= level.getMinY()) break;
                    cursor.set(x, y, z);
                    if (!solidVisibleCube(level, cursor)) continue;
                    BlockState shell =
                            shade >= 6
                                    ? (random.nextInt(50) == 0
                                                    ? ModBlocks.ORE_TEKTITE_OSMIRIDIUM
                                                    : ModBlocks.TEKTITE)
                                            .get()
                                            .defaultBlockState()
                                    : ModBlocks.SELLAFIELD_SLAKED
                                            .get()
                                            .defaultBlockState()
                                            .setValue(SellafieldSlakedBlock.SHADE, shade);
                    level.setBlock(cursor, shell, Block.UPDATE_ALL);
                }
            }
        }
        for (Debris piece : debris) {
            int x = piece.at().getX(), z = piece.at().getZ();
            if (level.hasChunksAt(x - 1, z - 1, x + 1, z + 1))
                level.setBlock(
                        level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, piece.at()),
                        piece.state(),
                        Block.UPDATE_ALL);
        }
    }

    private static boolean solidVisibleCube(ServerLevel level, BlockPos position) {
        BlockState state = level.getBlockState(position);
        return state.isCollisionShapeFullBlock(level, position)
                && state.isSolid()
                && !state.canBeReplaced()
                && state.getRenderShape() == RenderShape.MODEL;
    }
}
