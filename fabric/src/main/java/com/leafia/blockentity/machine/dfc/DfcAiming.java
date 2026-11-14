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

package com.leafia.blockentity.machine.dfc;

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

public final class DfcAiming {
    private static final UnknownCell UNLOADED = new UnknownCell();

    private DfcAiming() {}

    public static Vec3 direction(BlockPos origin, BlockPos target) {
        return new Vec3(
                        (double) target.getX() - origin.getX(),
                        (double) target.getY() - origin.getY(),
                        (double) target.getZ() - origin.getZ())
                .normalize();
    }

    public static Direction front(BlockPos origin, BlockPos target) {
        long x = (long) target.getX() - origin.getX();
        long y = (long) target.getY() - origin.getY();
        long z = (long) target.getZ() - origin.getZ();
        long largest = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));
        if (largest == x) return Direction.EAST;
        if (largest == -x) return Direction.WEST;
        if (largest == z) return Direction.SOUTH;
        if (largest == -z) return Direction.NORTH;
        if (largest == y) return Direction.UP;
        return Direction.DOWN;
    }

    public static double yaw(BlockPos origin, BlockPos target) {
        return Math.toDegrees(
                Math.atan2(
                        (double) origin.getX() - target.getX(),
                        (double) origin.getZ() - target.getZ()));
    }

    public static double pitch(BlockPos origin, BlockPos target) {
        double x = (double) target.getX() - origin.getX();
        double y = (double) target.getY() - origin.getY();
        double z = (double) target.getZ() - origin.getZ();
        return Math.toDegrees(Math.atan2(y, Math.hypot(x, z)));
    }

    public static boolean opensFace(Direction face, Vec3 unit) {
        double component =
                face.getAxis().choose(unit.x, unit.y, unit.z) * face.getAxisDirection().getStep();
        return component > .15;
    }

    public static @Nullable DfcChamberBlockEntity core(
            Level level, BlockPos origin, BlockPos target, int range) {
        BlockHitResult hit = ray(level, origin, target, range);
        if (hit.getType() == HitResult.Type.MISS) return null;
        return ChunkUtil.blockEntityIfLoaded(level, hit.getBlockPos())
                        instanceof DfcChamberBlockEntity core
                ? core
                : null;
    }

    public static BlockHitResult ray(Level level, BlockPos origin, BlockPos target, int range) {
        if (range <= 0) throw new IllegalArgumentException("Nonpositive DFC component range");
        Vec3 from = Vec3.atCenterOf(origin),
                direction = direction(origin, target),
                to = from.add(direction.scale(range));
        return segment(level, from, to, origin, ClipContext.Fluid.SOURCE_ONLY);
    }

    public static BlockHitResult segment(
            Level level, Vec3 from, Vec3 to, @Nullable BlockPos ignored, ClipContext.Fluid fluids) {
        return segment(level, from, to, ignored, ClipContext.Block.OUTLINE, fluids);
    }

    public static BlockHitResult segment(
            Level level,
            Vec3 from,
            Vec3 to,
            @Nullable BlockPos ignored,
            ClipContext.Block blocks,
            ClipContext.Fluid fluids) {
        Vec3 direction = to.subtract(from).normalize();
        var view = new LoadedView(level);
        var context = new ClipContext(from, to, blocks, fluids, CollisionContext.empty());
        try {
            return BlockGetter.traverseBlocks(
                    from,
                    to,
                    context,
                    (ray, position) -> {
                        if (position.equals(ignored)) return null;
                        BlockState state = view.getBlockState(position);
                        BlockHitResult block =
                                ray.getBlockShape(state, view, position).clip(from, to, position);
                        BlockHitResult fluid =
                                ray.getFluidShape(state.getFluidState(), view, position)
                                        .clip(from, to, position);
                        double blockDistance =
                                block == null
                                        ? Double.POSITIVE_INFINITY
                                        : from.distanceToSqr(block.getLocation());
                        double fluidDistance =
                                fluid == null
                                        ? Double.POSITIVE_INFINITY
                                        : from.distanceToSqr(fluid.getLocation());
                        return blockDistance <= fluidDistance ? block : fluid;
                    },
                    ray ->
                            BlockHitResult.miss(
                                    to,
                                    Direction.getApproximateNearest(
                                            -direction.x, -direction.y, -direction.z),
                                    BlockPos.containing(to)));
        } catch (UnknownCell expected) {
            return BlockHitResult.miss(
                    Vec3.atCenterOf(view.missing),
                    Direction.getApproximateNearest(-direction.x, -direction.y, -direction.z),
                    view.missing);
        }
    }

    private static final class LoadedView implements BlockGetter {
        private final Level level;
        private BlockPos missing;

        private LoadedView(Level level) {
            this.level = level;
        }

        @Override
        public BlockState getBlockState(BlockPos position) {
            var chunk = ChunkUtil.chunkIfLoaded(level, position);
            if (chunk == null) {
                missing = position.immutable();
                throw UNLOADED;
            }
            return chunk.getBlockState(position);
        }

        @Override
        public FluidState getFluidState(BlockPos position) {
            return getBlockState(position).getFluidState();
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos position) {
            var chunk = ChunkUtil.chunkIfLoaded(level, position);
            if (chunk == null) {
                missing = position.immutable();
                throw UNLOADED;
            }
            return chunk.getBlockEntity(position);
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinY() {
            return level.getMinY();
        }
    }

    private static final class UnknownCell extends RuntimeException {
        private UnknownCell() {
            super(null, null, false, false);
        }
    }
}
