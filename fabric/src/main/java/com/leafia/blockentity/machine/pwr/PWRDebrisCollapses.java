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

package com.leafia.blockentity.machine.pwr;

import com.leafia.blocks.machine.pwr.RBMKSmokeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class PWRDebrisCollapses {
    private final ServerLevel level;
    private long[] positions = new long[32];
    private int[] depths = new int[32];
    private double[] vx = new double[32], vy = new double[32], vz = new double[32];
    private int head, size;

    public PWRDebrisCollapses(ServerLevel level) {
        this.level = level;
    }

    public static void tick(ServerLevel level) {
        if (!level.tickRateManager().runsNormally()) return;
        var queue =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                        .leafia$pwrCollapsesIfPresent();
        if (queue != null) queue.drain();
    }

    public static boolean impact(ServerLevel level, BlockPos position, Vec3 velocity) {
        BlockState state = PWRDebrisRay.state(level, position);
        if (state == null || state.getBlock() instanceof RBMKSmokeBlock) return false;
        boolean immediate = level.getRandom().nextInt(5) == 0;
        boolean changed =
                level.setBlock(position, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        var queue =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level)).leafia$pwrCollapses();
        if (immediate) queue.collapse(position.above(), 0, velocity.x, velocity.y, velocity.z);
        else queue.add(position.above(), 0, velocity.x, velocity.y, velocity.z);
        return changed;
    }

    public static BlockHitResult trace(ServerLevel level, ClipContext context) {
        var hit = PWRDebrisRay.clip(level, context);
        if (hit != null) return hit;
        var delta = context.getFrom().subtract(context.getTo());
        return BlockHitResult.miss(
                context.getTo(),
                Direction.getApproximateNearest(delta.x, delta.y, delta.z),
                BlockPos.containing(context.getTo()));
    }

    private void add(BlockPos position, int depth, double x, double y, double z) {
        if (level.isOutsideBuildHeight(position)) return;
        if (size == positions.length) grow();
        int i = (head + size++) % positions.length;
        positions[i] = position.asLong();
        depths[i] = depth;
        vx[i] = x;
        vy[i] = y;
        vz[i] = z;
    }

    private void grow() {
        int capacity = positions.length * 2;
        long[] nextPositions = new long[capacity];
        int[] nextDepths = new int[capacity];
        double[] nextX = new double[capacity],
                nextY = new double[capacity],
                nextZ = new double[capacity];
        for (int n = 0; n < size; n++) {
            int i = (head + n) % positions.length;
            nextPositions[n] = positions[i];
            nextDepths[n] = depths[i];
            nextX[n] = vx[i];
            nextY[n] = vy[i];
            nextZ[n] = vz[i];
        }
        positions = nextPositions;
        depths = nextDepths;
        vx = nextX;
        vy = nextY;
        vz = nextZ;
        head = 0;
    }

    private void drain() {
        int count = size;
        for (int n = 0; n < count; n++) {
            int i = head;
            long position = positions[i];
            int depth = depths[i];
            double x = vx[i], y = vy[i], z = vz[i];
            head = (head + 1) % positions.length;
            size--;
            collapse(BlockPos.of(position), depth, x, y, z);
        }
    }

    private void collapse(BlockPos position, int depth, double x, double y, double z) {
        BlockState state = PWRDebrisRay.state(level, position),
                below = PWRDebrisRay.state(level, position.below());
        if (state == null || below == null) {
            add(position, depth, x, y, z);
            return;
        }
        if (below.isSolid() || state.isAir()) return;
        boolean falling = false;
        if (depth < 5
                && state.isSolid()
                && !state.canBeReplaced()
                && state.getRenderShape() == RenderShape.MODEL) {
            var shape = PWRDebrisRay.outline(level, position, state);
            if (shape == null) {
                add(position, depth, x, y, z);
                return;
            }
            falling = Block.isShapeFullBlock(shape);
        }
        FallingBlockEntity entity = null;
        if (falling) {
            entity = new FallingBlockEntity(EntityTypes.FALLING_BLOCK, level);
            entity.blockState =
                    state.hasProperty(BlockStateProperties.WATERLOGGED)
                            ? state.setValue(BlockStateProperties.WATERLOGGED, false)
                            : state;
            entity.blocksBuilding = true;
            entity.setPos(position.getX() + .5, position.getY(), position.getZ() + .5);
            entity.setDeltaMovement(x, y, z);
            entity.xo = entity.getX();
            entity.yo = entity.getY();
            entity.zo = entity.getZ();
            entity.setStartPos(position);
            entity.time = 1;
        }
        level.setBlock(position, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        if (entity != null && !level.addFreshEntity(entity))
            throw new IllegalStateException("Could not admit collapsed PWR block at " + position);
        add(position.above(), depth + 1, 0, 0, 0);
    }

    int pending() {
        return size;
    }
}
