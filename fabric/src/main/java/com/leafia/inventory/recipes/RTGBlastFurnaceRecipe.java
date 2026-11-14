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

import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class RTGBlastFurnaceRecipe extends GenericRecipe {
    public static final MapCodec<RTGBlastFurnaceRecipe> MAP_CODEC =
            GenericRecipe.mapCodec(RTGBlastFurnaceRecipe::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, RTGBlastFurnaceRecipe> STREAM_CODEC =
            GenericRecipe.streamCodec(RTGBlastFurnaceRecipe::new);
    public static final RecipeSerializer<RTGBlastFurnaceRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public RTGBlastFurnaceRecipe(String name) {
        super(name);
    }

    @Override
    public GenericRecipes<?, ?> table() {
        return RTGBlastFurnaceRecipes.INSTANCE;
    }

    @Override
    public void materialize() {
        super.materialize();
        if (inputItem.length != 2
                || inputFluid.length != 0
                || outputFluid.length != 0
                || duration != 0
                || power != 0
                || outputItems().length != 1
                || outputItems()[0].unwrap().size() != 1
                || result().isEmpty())
            throw new IllegalArgumentException(
                    "RTG blast furnace requires two inputs and one deterministic output: "
                            + getInternalName());
    }

    private boolean direct(ItemStack first, ItemStack second) {
        return inputItem[0].matchesItem(first) && inputItem[1].matchesItem(second);
    }

    public boolean matches(ItemStack first, ItemStack second) {
        return direct(first, second) || direct(second, first);
    }

    public int cost0(ItemStack first, ItemStack second) {
        return inputItem[direct(first, second) ? 0 : 1].count();
    }

    public int cost1(ItemStack first, ItemStack second) {
        return inputItem[direct(first, second) ? 1 : 0].count();
    }

    public boolean hasAmounts(ItemStack first, ItemStack second) {
        return first.getCount() >= cost0(first, second)
                && second.getCount() >= cost1(first, second);
    }

    public ItemStack result() {
        return outputItems()[0].unwrap().getFirst().value();
    }
}
