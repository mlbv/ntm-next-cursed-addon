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

import com.hbm.inventory.recipes.ModRecipes;
import com.hbm.inventory.recipes.loader.SimpleGenericRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jspecify.annotations.Nullable;

public final class SolBlasterRecipes extends SimpleGenericRecipes<SolBlasterRecipe> {
    public static final SolBlasterRecipes INSTANCE = new SolBlasterRecipes();

    private SolBlasterRecipes() {}

    @Override
    protected String registryName() {
        return "leafia:sol_blaster";
    }

    @Override
    protected RecipeSerializer<SolBlasterRecipe> serializer() {
        return SolBlasterRecipe.SERIALIZER;
    }

    public @Nullable SolBlasterRecipe primary(ItemStack input) {
        return findByItem(
                input,
                recipe ->
                        recipe.kind() == SolBlasterRecipe.Kind.PRIMARY
                                && recipe.inputItem[0].ingredient().test(input));
    }

    public @Nullable SolBlasterRecipe explicit(ItemStack input) {
        var primary = primary(input);
        return primary != null
                ? primary
                : findByItem(
                        input,
                        recipe ->
                                recipe.kind() != SolBlasterRecipe.Kind.PRIMARY
                                        && recipe.inputItem[0].ingredient().test(input));
    }

    public boolean validAutomaticInput(ItemStack input) {
        return primary(input) != null;
    }

    public static void register() {
        ModRecipes.addon(INSTANCE);
    }
}
