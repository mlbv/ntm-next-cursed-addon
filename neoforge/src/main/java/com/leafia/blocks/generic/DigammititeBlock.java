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

import com.leafia.hazard.CursedDigamma;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class DigammititeBlock extends Block {
    public static final MapCodec<DigammititeBlock> CODEC = simpleCodec(DigammititeBlock::new);

    @Override
    protected MapCodec<? extends DigammititeBlock> codec() {
        return CODEC;
    }

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 5);

    public DigammititeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    protected ItemStack getCloneItemStack(
            LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return CursedDigammitite.stack(state.getValue(LEVEL));
    }

    @Override
    protected void randomTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int heat = level.getBlockState(pos).getValue(LEVEL);
        if (heat == 0) return;
        if (random.nextInt(50) == 0)
            level.setBlock(pos, CursedDigammitite.state(heat - 1), UPDATE_CLIENTS);
        CursedDigamma.radiate(
                level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 32, 5F * (heat + 1));
    }
}
