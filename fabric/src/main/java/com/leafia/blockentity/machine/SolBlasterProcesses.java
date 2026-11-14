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

package com.leafia.blockentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.RTGPelletItem;
import com.leafia.hazard.type.CursedRadiationHazard;
import com.leafia.inventory.recipes.SolBlasterRecipes;
import com.leafia.items.CursedItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class SolBlasterProcesses {
    public static final TagKey<Block> ORGANIC_BLOCKS =
            TagKey.create(Registries.BLOCK, Identifier.parse("leafia:sol_blaster_organics"));

    private SolBlasterProcesses() {}

    public static ItemStack process(ItemStack input) {
        if (input.isEmpty()) return input;
        input.remove(ModDataComponents.CONTAGION.get());
        var recipe = SolBlasterRecipes.INSTANCE.explicit(input);
        if (recipe != null) return recipe.result();
        if (input.is(CursedItems.FISSITE_SHIELD.get()))
            return new ItemStack(CursedItems.MYSTICITE_SHIELD.get());
        if (input.getItem() instanceof RTGPelletItem rtg) {
            ItemStack next = rtg.getDecayItem();
            if (next != null) return next;
        } else if (input.getItem() instanceof SolBlasterReprocessable fuel) {
            ItemStack next = fuel.reprocessingProduct(input);
            if (!next.isEmpty()) return next;
        }
        if (input.has(DataComponents.FOOD)) return ItemStack.EMPTY;
        if (input.getItem() instanceof BlockItem block
                && block.getBlock().defaultBlockState().is(ORGANIC_BLOCKS)) return ItemStack.EMPTY;
        for (var hazard : HazardSystem.getHazardsFromStack(input))
            if (hazard.type instanceof HazardTypeRadiation
                    || hazard.type instanceof CursedRadiationHazard)
                return new ItemStack(ModBlocks.SELLAFIELD_SLAKED.get());
        return input;
    }
}
