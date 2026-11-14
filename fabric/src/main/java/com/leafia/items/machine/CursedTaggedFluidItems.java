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

package com.leafia.items.machine;

import com.hbm.platform.Platform;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.TaggedFluidTank;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

public final class CursedTaggedFluidItems {
    private CursedTaggedFluidItems() {}

    public static int loadInto(
            Container inventory,
            int inputSlot,
            int outputSlot,
            TaggedFluidTank tank,
            Predicate<Fluid> filter) {
        var input = inventory.getItem(inputSlot);
        if (input.isEmpty()) return 0;
        var itemCopy = new SimpleContainer(input.copyWithCount(1));
        var tankCopy = new TaggedFluidTank(tank.capacity(), () -> {});
        tankCopy.replace(tank.contents());
        int accepted = CursedTaggedFluidCapabilities.itemToTank(itemCopy, tankCopy, filter);
        if (accepted == 0) return 0;
        var result = itemCopy.getItem(0);
        var existing = inventory.getItem(outputSlot);
        if (!result.isEmpty()
                && (!Platform.canFitInsideContainerItems(result)
                        || (!existing.isEmpty()
                                && !ItemStack.isSameItemSameComponents(existing, result))
                        || result.getCount() + existing.getCount()
                                > inventory.getMaxStackSize(result))) return 0;
        tank.replace(tankCopy.contents());
        inventory.removeItem(inputSlot, 1);
        if (!result.isEmpty()) {
            var merged = result.copyWithCount(result.getCount() + existing.getCount());
            inventory.setItem(outputSlot, merged);
        }
        return accepted;
    }
}
