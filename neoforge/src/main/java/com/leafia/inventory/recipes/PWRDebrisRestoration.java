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

package com.leafia.inventory.recipes;

import com.hbm.inventory.recipes.crafting.HbmCustomRecipe;
import com.hbm.inventory.recipes.ingredient.RecipeInputState;
import com.leafia.blockentity.machine.pwr.PWRDebrisOrigin;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.PWRDebrisItem;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jspecify.annotations.Nullable;

public final class PWRDebrisRestoration extends HbmCustomRecipe {
    public static final PWRDebrisRestoration INSTANCE = new PWRDebrisRestoration();
    public static final RecipeSerializer<PWRDebrisRestoration> SERIALIZER =
            new RecipeSerializer<>(
                    MapCodec.unit(INSTANCE),
                    StreamCodec.<RegistryFriendlyByteBuf, PWRDebrisRestoration>unit(INSTANCE));

    private static @Nullable PWRDebrisOrigin origin(CraftingInput input) {
        if (input.width() != 3 || input.height() != 3 || input.ingredientCount() != 9) return null;
        ItemStack first = input.getItem(0);
        if (!(first.getItem() instanceof PWRDebrisItem debris) || !debris.canRestore) return null;
        var source = first.get(CursedDataComponents.ORIGIN.get());
        if (source == null || source.state().getBlock().asItem() == Items.AIR) return null;
        for (int slot = 1; slot < 9; slot++)
            if (!ItemStack.isSameItemSameComponents(first, input.getItem(slot))) return null;
        return source;
    }

    @Override
    protected boolean matchesInput(CraftingInput input, Level level) {
        return origin(input) != null;
    }

    @Override
    public boolean acceptsInputState(CraftingInput input, int slot, ItemStack output) {
        return RecipeInputState.only(input.getItem(slot), CursedDataComponents.ORIGIN.get());
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        var origin = origin(input);
        if (origin == null) return ItemStack.EMPTY;
        var state = origin.state();
        var result = new ItemStack(state.getBlock());
        var properties = new HashMap<String, String>();
        for (var property : state.getProperties())
            properties.put(property.getName(), name(state, property));
        if (!properties.isEmpty())
            result.set(DataComponents.BLOCK_STATE, new BlockItemStateProperties(properties));
        return result;
    }

    private static <T extends Comparable<T>> String name(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    @Override
    public RecipeSerializer<PWRDebrisRestoration> getSerializer() {
        return SERIALIZER;
    }
}
