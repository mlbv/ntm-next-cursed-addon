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

package com.leafia.blockentity.machine.turbine;

import com.hbm.inventory.recipes.ShredderRecipes;
import net.minecraft.world.item.ItemStack;

public final class TurbineShredding {
    private TurbineShredding() {}

    public static ItemStack product(ItemStack stack) {
        var recipe =
                ShredderRecipes.INSTANCE.findByItem(
                        stack, row -> row.input().ingredient().test(stack));
        if (recipe == null) return ItemStack.EMPTY;
        ItemStack output = recipe.output();
        if (output.isEmpty() || output.is(TurbineDustTag.GENERIC_DUST)) return ItemStack.EMPTY;
        return output.copy();
    }
}
