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

package com.leafia.blocks.machine.elevator;

import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class ElevatorLightBlock extends Block {
    public static final MapCodec<ElevatorLightBlock> CODEC = simpleCodec(ElevatorLightBlock::new);

    @Override
    protected MapCodec<? extends ElevatorLightBlock> codec() {
        return CODEC;
    }

    public ElevatorLightBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos position, BlockState previous, boolean moved) {
        super.onPlace(state, level, position, previous, moved);
        if (!level.isClientSide()) level.scheduleTick(position, this, 20);
    }

    private static boolean occupied(
            ServerLevel level, BlockPos position, @Nullable ElevatorCabinEntity excluded) {
        var area =
                new AABB(
                        position.getX() - 2,
                        position.getY() - 2,
                        position.getZ() - 2,
                        position.getX() + 3,
                        position.getY() + 1,
                        position.getZ() + 3);
        for (var cabin : level.getEntitiesOfClass(ElevatorCabinEntity.class, area))
            if (cabin != excluded
                    && cabin.hasPower()
                    && BlockPos.containing(cabin.getX(), cabin.getY() + 1.5, cabin.getZ())
                            .equals(position)) return true;
        return false;
    }

    public static void retire(ServerLevel level, BlockPos position, ElevatorCabinEntity excluded) {
        var state = ChunkUtil.blockStateIfLoaded(level, position);
        if (state != null
                && state.is(CursedBlocks.ELEVATOR_LIGHT.get())
                && !occupied(level, position, excluded))
            level.setBlock(position, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }

    @Override
    protected void tick(
            BlockState state, ServerLevel level, BlockPos position, RandomSource random) {
        if (occupied(level, position, null)) level.scheduleTick(position, this, 20);
        else level.setBlock(position, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }
}
