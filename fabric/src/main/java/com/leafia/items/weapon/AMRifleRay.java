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

package com.leafia.items.weapon;

import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jspecify.annotations.Nullable;

public final class AMRifleRay {
    private AMRifleRay() {}

    public static BlockHitResult clip(Level level, ClipContext context) {
        Vec3 from = context.getFrom(), to = context.getTo(), direction = from.subtract(to);
        var view = new LoadedView(level);
        return BlockGetter.traverseBlocks(
                from,
                to,
                context,
                (ray, pos) -> {
                    if (ChunkUtil.chunkIfLoaded(level, pos) == null) {
                        var hit = Shapes.block().clip(from, to, pos);
                        return hit != null
                                ? hit
                                : new BlockHitResult(
                                        from,
                                        Direction.getApproximateNearest(
                                                direction.x, direction.y, direction.z),
                                        pos,
                                        true);
                    }
                    return ray.getBlockShape(view.getBlockState(pos), view, pos)
                            .clip(from, to, pos);
                },
                ray ->
                        BlockHitResult.miss(
                                to,
                                Direction.getApproximateNearest(
                                        direction.x, direction.y, direction.z),
                                BlockPos.containing(to)));
    }

    private record LoadedView(Level level) implements BlockGetter {
        public BlockState getBlockState(BlockPos pos) {
            var state = ChunkUtil.blockStateIfLoaded(level, pos);
            return state == null ? Blocks.BARRIER.defaultBlockState() : state;
        }

        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            return ChunkUtil.blockEntityIfLoaded(level, pos);
        }

        public int getHeight() {
            return level.getHeight();
        }

        public int getMinY() {
            return level.getMinY();
        }
    }
}
