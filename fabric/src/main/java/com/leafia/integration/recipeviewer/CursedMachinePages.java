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

package com.leafia.integration.recipeviewer;

import com.hbm.integration.recipeviewer.RecipePage;
import com.hbm.integration.recipeviewer.RecipePages;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public final class CursedMachinePages {
    private CursedMachinePages() {}

    public static void register() {
        replace(RecipePages.CENTRIFUGE, CursedMachinePage.Kind.CENTRIFUGE);
        replace(RecipePages.CHEMICAL_PLANT, CursedMachinePage.Kind.CHEMPLANT);
        replace(RecipePages.ASSEMBLY, CursedMachinePage.Kind.ASSEMBLER);
        replace(RecipePages.REFINERY, CursedMachinePage.Kind.REFINERY);
        replace(RecipePages.VACUUM_REFINERY, CursedMachinePage.Kind.VACUUM);
        replace(RecipePages.CRACKING, CursedMachinePage.Kind.CRACKING);
        replace(RecipePages.REFORMING, CursedMachinePage.Kind.REFORMER);
        replace(RecipePages.HYDROTREATING, CursedMachinePage.Kind.HYDROTREATER);
        replace(RecipePages.ARC_WELDER, CursedMachinePage.Kind.ARC_WELDER);
        replace(RecipePages.SOLDERING, CursedMachinePage.Kind.SOLDERING);
        replace(RecipePages.CRYSTALLIZER, CursedMachinePage.Kind.ACIDIZER);
        replace(RecipePages.PUREX, CursedMachinePage.Kind.PUREX);
        replace(RecipePages.PLASMA_FORGE, CursedMachinePage.Kind.PLASMA_FORGE);
    }

    private static <T extends GenericRecipe> void replace(
            RecipePage<T> original, CursedMachinePage.Kind kind) {
        CursedRecipePages.replace(new CursedMachinePage<>(original, kind));
    }

    static List<ItemStack> batteries() {
        return ModItems.BATTERIES.stream().map(handle -> new ItemStack(handle.get())).toList();
    }
}
