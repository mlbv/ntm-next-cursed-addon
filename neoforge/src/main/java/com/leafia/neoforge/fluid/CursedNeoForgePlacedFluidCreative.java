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

package com.leafia.neoforge.fluid;

import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedItems;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class CursedNeoForgePlacedFluidCreative {
    private CursedNeoForgePlacedFluidCreative() {}

    public static void register(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS))
            event.accept(new ItemStack(CursedBlocks.POSTER_SLIZE.get()));
        if (!event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) return;
        ItemStack anchor = new ItemStack(Items.LAVA_BUCKET);
        for (var bucket : CursedItems.PLACED_FLUID_BUCKETS) {
            ItemStack next = new ItemStack(bucket.get());
            event.insertAfter(anchor, next, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            anchor = next;
        }
    }
}
