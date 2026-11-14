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

package com.leafia.blocks.machine.pwr;

import com.hbm.blocks.ModBlocks;
import com.hbm.itempool.ItemPool;
import com.leafia.blockentity.machine.pwr.PWRContentConfig;
import com.leafia.blocks.CursedBlocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class PWRGeneratedContent {
    private PWRGeneratedContent() {}

    public static BlockState palette(BlockState original) {
        if (!PWRContentConfig.enabled()) return original;
        if (original.is(ModBlocks.PWR_FUEL.get()))
            return CursedBlocks.REACTOR_ELEMENT.get().defaultBlockState();
        if (original.is(ModBlocks.PWR_CONTROL.get()))
            return CursedBlocks.LWR_CONTROL.get().defaultBlockState();
        if (original.is(ModBlocks.PWR_CHANNEL.get()))
            return CursedBlocks.LWR_CHANNEL.get().defaultBlockState();
        return original;
    }

    public static ItemStack loot(ItemStack original) {
        if (!PWRContentConfig.enabled() || !original.is(ModBlocks.PWR_FUEL.get().asItem()))
            return original;
        return new ItemStack(
                CursedBlocks.LWR_ELEMENT.get().asItem().builtInRegistryHolder(),
                original.getCount(),
                original.getComponentsPatch());
    }

    public static ItemPool.Entry loot(ItemPool.Entry original) {
        if (!PWRContentConfig.enabled()
                || original.isEmpty()
                || original.item().value() != ModBlocks.PWR_FUEL.get().asItem()) return original;
        return new ItemPool.Entry(
                CursedBlocks.LWR_ELEMENT.get().asItem().builtInRegistryHolder(),
                original.patch(),
                original.min(),
                original.max(),
                original.weight());
    }
}
