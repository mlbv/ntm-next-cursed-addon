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
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class SaltSeparatorRecipes extends SimpleGenericRecipes<SaltSeparatorRecipe> {
    public static final SaltSeparatorRecipes INSTANCE = new SaltSeparatorRecipes();

    private SaltSeparatorRecipes() {}

    @Override
    protected String registryName() {
        return "leafia:salt_separator";
    }

    @Override
    protected RecipeSerializer<SaltSeparatorRecipe> serializer() {
        return SaltSeparatorRecipe.SERIALIZER;
    }

    public static void register() {
        ModRecipes.addon(INSTANCE);
    }
}
