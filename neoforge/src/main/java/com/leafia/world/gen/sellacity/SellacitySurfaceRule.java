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

package com.leafia.world.gen.sellacity;

import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.generic.CursedWasteContent;
import com.leafia.blocks.generic.PWRFalloutContent;
import com.leafia.world.biome.CursedBiomes;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;

public record SellacitySurfaceRule(MaterialRule original) implements MaterialRule {
    @Override
    public RuleEvaluator compile(MaterialRuleContext context) {
        var delegate = original.compile(context);
        return (x, y, z) -> {
            var state = delegate.tryApply(x, y, z);
            if (state == null) return null;
            var biome = context.getBiome();
            int grade =
                    biome.is(CursedBiomes.BARRENS)
                            ? 4
                            : biome.is(CursedBiomes.DESOLATION)
                                    ? 2
                                    : biome.is(CursedBiomes.RUINS) ? 5 : -1;
            if (grade < 0) return state;
            if (state.is(Blocks.GRASS_BLOCK)) return PWRFalloutContent.state(false, grade);
            if (state.is(Blocks.DIRT))
                return CursedWasteContent.state(CursedBlocks.WASTE_DIRT, grade);
            return state;
        };
    }

    @Override
    public MapCodec<SellacitySurfaceRule> codec() {
        throw new UnsupportedOperationException(
                "Runtime Sellacity surface adapter cannot be serialized");
    }
}
