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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;

public final class TurbineShredding {
    private TurbineShredding() {}

    public static void grind(ServerLevel level, ItemEntity item) {
        var stack = item.getItem();
        var recipe =
                ShredderRecipes.INSTANCE.findByItem(
                        stack, row -> row.input().ingredient().test(stack));
        if (recipe == null) return;
        var output = recipe.output();
        if (output.isEmpty() || output.is(TurbineDustTag.GENERIC_DUST)) return;

        int amount = 0;
        for (int i = 0; i < stack.getCount(); i++) {
            amount = Math.addExact(amount, recipe.roll().getCount());
        }
        while (amount > 0) {
            int count = Math.min(amount, output.getMaxStackSize());
            Containers.dropItemStack(
                    level, item.getX(), item.getY(), item.getZ(), output.copyWithCount(count));
            amount -= count;
        }
        item.discard();
    }
}
