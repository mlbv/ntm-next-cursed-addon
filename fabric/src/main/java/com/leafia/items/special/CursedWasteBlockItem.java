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

package com.leafia.items.special;

import com.leafia.blocks.generic.CursedWasteBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;

public final class CursedWasteBlockItem extends BlockItem {
    public CursedWasteBlockItem(Block block, Properties properties) {
        super(
                block,
                properties.component(
                        DataComponents.BLOCK_STATE,
                        BlockItemStateProperties.EMPTY.with(CursedWasteBlock.CONTAMINATION, 0)));
    }

    @Override
    public Component getName(ItemStack stack) {
        String text =
                stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                        .properties()
                        .getOrDefault("contamination", "0");
        int grade = Integer.parseInt(text);
        if (grade < 0 || grade > 6)
            throw new IllegalArgumentException("Waste item contamination outside0..6: " + grade);
        return Component.translatable(getBlock().getDescriptionId() + "." + grade);
    }
}
