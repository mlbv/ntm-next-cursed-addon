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

package com.leafia.blocks.machine.apr;

import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.interfaces.ToolInteractionHandler;
import com.hbm.interfaces.ToolType;
import com.hbm.inventory.material.MaterialTagRegistry;
import com.hbm.inventory.recipes.ingredient.CountIngredient;
import com.hbm.util.InventoryUtil;
import com.leafia.client.APRComponentOverlay;
import com.leafia.items.CursedItems;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class APRComponentBlock extends Block
        implements ToolInteractionHandler, LookOverlayProvider {
    public static final MapCodec<APRComponentBlock> CODEC = simpleCodec(APRComponentBlock::new);

    @Override
    protected MapCodec<? extends APRComponentBlock> codec() {
        return CODEC;
    }

    public enum Type implements StringRepresentable {
        SUPPORT,
        HULL,
        HULL_ASSEMBLED,
        PLATING,
        PLATING_DARK,
        BLADES,
        MECHANICAL,
        COIL;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Type> TYPE = EnumProperty.create("variant", Type.class);

    public APRComponentBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TYPE, Type.SUPPORT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE);
    }

    @Override
    protected ItemStack getCloneItemStack(
            LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return APRComponentContent.stack(state.getValue(TYPE));
    }

    public static List<CountIngredient> assemblyCost() {
        return List.of(
                CountIngredient.of(MaterialTagRegistry.STEEL.bolt(), 1),
                CountIngredient.of(CursedItems.BLANKET_MYSTICITE.get()));
    }

    @Override
    public boolean onToolUse(
            Level level,
            Player player,
            BlockPos pos,
            @Nullable Direction side,
            Vec3 hit,
            ToolType tool) {
        if (tool != ToolType.TORCH || level.isClientSide()) return false;
        BlockState state = level.getBlockState(pos);
        if (!state.is(this) || state.getValue(TYPE) != Type.HULL) return false;
        if (!InventoryUtil.takeIngredients(player, assemblyCost(), true)) return false;
        level.setBlockAndUpdate(pos, state.setValue(TYPE, Type.HULL_ASSEMBLED));
        return true;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos pos, LookOverlay info) {
        APRComponentOverlay.build(level, pos, info);
    }
}
