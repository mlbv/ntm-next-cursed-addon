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

package com.leafia.fabric.fluid;

import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedItems;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CursedFabricPlacedFluidCreative {
    private CursedFabricPlacedFluidCreative() {}

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
                .register(
                        entries -> entries.accept(new ItemStack(CursedBlocks.POSTER_SLIZE.get())));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(
                        entries -> {
                            ItemStack anchor = new ItemStack(Items.LAVA_BUCKET);
                            for (var bucket : CursedItems.PLACED_FLUID_BUCKETS) {
                                ItemStack next = new ItemStack(bucket.get());
                                entries.insertAfter(anchor, next);
                                anchor = next;
                            }
                        });
    }
}
