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

import com.hbm.items.CreativeContents;
import com.hbm.platform.BiomeInjection;
import com.hbm.world.BiomeTarget;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import com.leafia.world.placement.OilyCoalPlacement;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class OilyCoalContent {
    public static final ResourceKey<PlacedFeature> ORE =
            ResourceKey.create(Registries.PLACED_FEATURE, Identifier.parse("leafia:ore_coal_oil"));

    private OilyCoalContent() {}

    public static ItemStack stack(boolean burning) {
        var result = new ItemStack(CursedBlocks.ORE_COAL_OIL.get());
        if (burning)
            result.set(
                    DataComponents.BLOCK_STATE,
                    BlockItemStateProperties.EMPTY.with(OilyCoalBlock.BURNING, true));
        return result;
    }

    public static void register() {
        var anchor = Identifier.parse("leafia:waste_terracotta");
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.BLOCKS, anchor, () -> stack(false));
        CursedCreativeContents.insertBefore(CreativeContents.Tab.BLOCKS, anchor, () -> stack(true));
        OilyCoalPlacement.register();
        BiomeInjection.addFeaturesToBiome(
                BiomeTarget.tags(BiomeTags.IS_OVERWORLD),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                ORE);
    }
}
