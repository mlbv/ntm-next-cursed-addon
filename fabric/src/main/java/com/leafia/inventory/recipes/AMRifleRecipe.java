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

import com.hbm.inventory.material.MaterialTagRegistry;
import com.hbm.inventory.recipes.crafting.HbmCustomRecipe;
import com.hbm.items.ModItems;
import com.leafia.items.CursedItems;
import com.leafia.items.weapon.AMRifleParts;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class AMRifleRecipe extends HbmCustomRecipe {
    public static final AMRifleRecipe INSTANCE = new AMRifleRecipe();
    public static final RecipeSerializer<AMRifleRecipe> SERIALIZER =
            new RecipeSerializer<>(
                    MapCodec.unit(INSTANCE),
                    StreamCodec.<RegistryFriendlyByteBuf, AMRifleRecipe>unit(INSTANCE));

    @Override
    protected boolean matchesInput(CraftingInput input, Level level) {
        if (input.width() != 3 || input.height() != 3) return false;
        return input.getItem(0).is(MaterialTagRegistry.SRN.crystal())
                && input.getItem(1).is(ModItems.CIRCUIT_BISMOID.get())
                && input.getItem(2).isEmpty()
                && input.getItem(3).is(MaterialTagRegistry.ANY_BISMOIDBRONZE.barrelLight())
                && input.getItem(4).is(AMRifleParts.ULTRA_ALLOY.receiverLight())
                && input.getItem(5).is(CursedItems.CELLS_MYSTICITE_FILLED.get())
                && input.getItem(6).is(MaterialTagRegistry.BIGMT.mechanism())
                && input.getItem(7).is(MaterialTagRegistry.ANY_HARDPLASTIC.grip())
                && input.getItem(8).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return new ItemStack(CursedItems.GUN_LEAFIA_AMRIFLE.get());
    }

    @Override
    public RecipeSerializer<AMRifleRecipe> getSerializer() {
        return SERIALIZER;
    }
}
