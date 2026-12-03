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

package com.leafia.blocks.generic;

import com.hbm.blocks.ModBlocks;
import com.leafia.blocks.CursedBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CursedWasteGrassBlock extends VegetationBlock {
    public static final MapCodec<CursedWasteGrassBlock> CODEC =
            simpleCodec(CursedWasteGrassBlock::new);

    @Override
    protected MapCodec<? extends CursedWasteGrassBlock> codec() {
        return CODEC;
    }

    private static final VoxelShape SHAPE =
            Shapes.box(
                    .09999999403953552,
                    0,
                    .09999999403953552,
                    .8999999761581421,
                    .800000011920929,
                    .8999999761581421);

    public CursedWasteGrassBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CursedWasteBlock.CONTAMINATION, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CursedWasteBlock.CONTAMINATION);
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && super.canSurvive(state, level, pos);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return supports(state);
    }

    private static boolean supports(BlockState state) {
        return state.is(ModBlocks.WASTE_EARTH.get()) || state.is(ModBlocks.WASTE_MYCELIUM.get());
    }

    public static boolean wither(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(Blocks.GRASS_BLOCK)) {
            pos = pos.above();
            state = level.getBlockState(pos);
        }
        boolean doublePlant = state.getBlock() instanceof DoublePlantBlock;
        if (!doublePlant && !(state.getBlock() instanceof TallGrassBlock)) return false;
        BlockPos lower =
                doublePlant && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER
                        ? pos.below()
                        : pos.immutable();
        BlockPos soilPos = lower.below();
        BlockState soil = level.getBlockState(soilPos);
        if (soil.is(Blocks.GRASS_BLOCK)) soil = ModBlocks.WASTE_EARTH.get().defaultBlockState();
        else if (soil.is(Blocks.MYCELIUM))
            soil = ModBlocks.WASTE_MYCELIUM.get().defaultBlockState();
        else if (!supports(soil)) return false;

        int staged = UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE;
        level.setBlock(soilPos, soil, staged);
        if (doublePlant) level.setBlock(lower.above(), Blocks.AIR.defaultBlockState(), staged);
        level.setBlock(
                lower, CursedBlocks.WASTE_GRASS_TALL.get().defaultBlockState(), UPDATE_CLIENTS);
        return true;
    }
}
