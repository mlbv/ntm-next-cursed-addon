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

import com.hbm.explosion.vanillant.standard.WeaponExplosionEntityProcessor;
import com.hbm.util.LineOfSight;
import com.leafia.inventory.fluid.CoriumReactions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class SteamEntityProcessor extends WeaponExplosionEntityProcessor {
    private final LoadedView view;

    public SteamEntityProcessor(ServerLevel level) {
        super(0.5, 50);
        piercing(5F, 0.2F);
        view = new LoadedView(level);
    }

    @Override
    protected float nodeExposure(LineOfSight.Batch batch, Vec3 node, Entity entity) {
        return exposure(view, node, entity);
    }

    @Override
    protected float damage(double distance, float exposure, double impact, float range) {
        return (float) (50 * (1 - distance));
    }

    private record LoadedView(ServerLevel level) implements BlockGetter {
        @Override
        public BlockState getBlockState(BlockPos pos) {
            var state = CoriumReactions.loaded(level, pos);
            return state == null ? Blocks.BEDROCK.defaultBlockState() : state;
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
            var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            return chunk == null ? null : chunk.getBlockEntities().get(pos);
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
}
