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

package com.leafia.blocks.generic;

import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardSystem;
import com.hbm.items.CreativeContents;
import com.leafia.blocks.CursedBlocks;
import com.leafia.hazard.CursedDigamma;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.BlockState;

public final class CursedDigammitite {

    private CursedDigammitite() {}

    public static BlockState state(int level) {
        return CursedBlocks.DIGAMMITITE
                .get()
                .defaultBlockState()
                .setValue(DigammititeBlock.LEVEL, level);
    }

    public static ItemStack stack(int level) {
        var stack = new ItemStack(CursedBlocks.DIGAMMITITE.get());
        stack.set(
                DataComponents.BLOCK_STATE,
                BlockItemStateProperties.EMPTY.with(DigammititeBlock.LEVEL, level));
        return stack;
    }

    public static int level(ItemStack stack) {
        Integer value =
                stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                        .get(DigammititeBlock.LEVEL);
        return value == null ? 0 : value;
    }

    private static double carryLevel(ItemStack stack) {
        return switch (level(stack)) {
            case 0 -> 0F;
            case 1 -> .2F;
            case 2 -> .4F;
            case 3 -> .6F;
            case 4 -> .8F;
            case 5 -> 1F;
            default -> throw new IllegalArgumentException("Digammitite level outside0..5");
        };
    }

    public static void register() {
        for (int level = 0; level < 6; level++) {
            int selected = level;
            CursedCreativeContents.append(CreativeContents.Tab.BLOCKS, () -> stack(selected));
        }
        CursedCreativeContents.append(
                CreativeContents.Tab.PARTS,
                () -> new ItemStack(CursedItems.POWDER_DIGAMMITITE.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.PARTS,
                () -> new ItemStack(CursedItems.POWDER_DIGAMMITITE_TINY.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.CONTROL,
                () -> new ItemStack(CursedItems.PARTICLE_DINEUTRON.get()));
        HazardSystem.addon(
                () -> {
                    HazardSystem.register(
                            CursedBlocks.DIGAMMITITE.get(),
                            new HazardData()
                                    .setMutex(1)
                                    .addEntry(
                                            new HazardEntry(CursedDigamma.CARRY, 1)
                                                    .addMod(
                                                            (stack, holder, amount) ->
                                                                    amount * carryLevel(stack))));
                    HazardSystem.register(
                            CursedItems.POWDER_DIGAMMITITE.get(),
                            new HazardData().setMutex(1).addEntry(CursedDigamma.CARRY, .1));
                    HazardSystem.register(
                            CursedItems.POWDER_DIGAMMITITE_TINY.get(),
                            new HazardData().setMutex(1).addEntry(CursedDigamma.CARRY, .01));
                });
    }
}
