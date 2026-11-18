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
import com.hbm.registration.Reg;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.special.CursedMixedMaterials.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedBuildingBlocks {
    public record Mixed(Material a, Material b, Reg.Handle<MixedConcreteBlock> block) {
        public String id() {
            return "concrete__mixed_" + a.alias() + "_" + b.alias();
        }
    }

    private CursedBuildingBlocks() {}

    public static void register() {
        for (Mixed mixed : CursedBlocks.MIXED) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.BLOCKS,
                    Identifier.parse("hbm:brick_concrete"),
                    () -> new ItemStack(mixed.block().get()));
        }
        CreativeContents.insertAfter(
                CreativeContents.Tab.BLOCKS,
                Identifier.parse("hbm:brick_concrete"),
                () -> new ItemStack(CursedBlocks.DECO_TURBINE.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.BLOCKS,
                Identifier.parse("hbm:deco_rbmk_smooth"),
                () -> new ItemStack(CursedBlocks.DECO_RBMK_PANEL.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.BLOCKS,
                Identifier.parse("hbm:deco_rbmk_smooth"),
                () -> new ItemStack(CursedBlocks.DECO_RBMK_SMOOTH_PANEL.get()));
    }
}
