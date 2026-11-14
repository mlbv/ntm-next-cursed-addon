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

import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.potion.HbmPotion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class BaleoniteBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 5);

    public BaleoniteBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> states) {
        states.add(LEVEL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int heat = state.getValue(LEVEL);
        RadiationSystemNT.incrementRad(level, pos, 5F * (heat + 1));
        if (heat > 0 && random.nextInt(30) == 0)
            level.setBlock(pos, state.setValue(LEVEL, heat - 1), UPDATE_CLIENTS);
    }

    @Override
    protected void randomTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        tick(state, level, pos, random);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide() && entity instanceof LivingEntity living) {
            int heat = state.getValue(LEVEL);
            living.addEffect(
                    new MobEffectInstance(
                            HbmPotion.radiation(), 30 * 20, heat < 5 ? heat + 2 : heat * 4 + 2));
            if (heat >= 3) entity.igniteForSeconds(heat);
        }
        super.stepOn(level, pos, state, entity);
    }

    public ItemStack stack(int heat) {
        var stack = new ItemStack(this);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(LEVEL, heat));
        return stack;
    }

    @Override
    protected ItemStack getCloneItemStack(
            LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return stack(state.getValue(LEVEL));
    }

    public static final class Item extends BlockItem {
        public Item(BaleoniteBlock block, Properties properties) {
            super(
                    block,
                    properties.component(
                            DataComponents.BLOCK_STATE,
                            BlockItemStateProperties.EMPTY.with(LEVEL, 0)));
        }

        @Override
        public Component getName(ItemStack stack) {
            Integer heat =
                    stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                            .get(LEVEL);
            return Component.translatable(
                    heat == null || heat == 0
                            ? getDescriptionId()
                            : getDescriptionId() + "." + heat);
        }
    }
}
