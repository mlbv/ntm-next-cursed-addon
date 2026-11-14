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
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.LeafiaFuelItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class LeafiaFuelUnpacking extends HbmCustomRecipe {
    public static final LeafiaFuelUnpacking INSTANCE = new LeafiaFuelUnpacking();
    public static final RecipeSerializer<LeafiaFuelUnpacking> SERIALIZER =
            new RecipeSerializer<>(
                    MapCodec.unit(INSTANCE),
                    StreamCodec.<RegistryFriendlyByteBuf, LeafiaFuelUnpacking>unit(INSTANCE));

    private static ItemStack ingredient(CraftingInput input) {
        if (input.ingredientCount() != 1) return ItemStack.EMPTY;
        for (int slot = 0; slot < input.size(); slot++)
            if (!input.getItem(slot).isEmpty()) return input.getItem(slot);
        return ItemStack.EMPTY;
    }

    @Override
    protected boolean matchesInput(CraftingInput input, Level level) {
        ItemStack stack = ingredient(input);
        return stack.getItem() instanceof LeafiaFuelItem fuel && fuel.canUnpack(stack);
    }

    @Override
    public boolean acceptsInputState(CraftingInput input, int slot, ItemStack output) {
        return RecipeInputState.only(input.getItem(slot), CursedDataComponents.THERMAL.get());
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack stack = ingredient(input);
        return stack.getItem() instanceof LeafiaFuelItem fuel
                ? fuel.unpack(stack)
                : ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<LeafiaFuelUnpacking> getSerializer() {
        return SERIALIZER;
    }
}
