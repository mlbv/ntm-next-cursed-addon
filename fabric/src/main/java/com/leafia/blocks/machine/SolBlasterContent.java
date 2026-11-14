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

package com.leafia.blocks.machine;

import com.hbm.items.CreativeContents;
import com.leafia.blockentity.machine.SolBlasterEffects;
import com.leafia.blocks.CursedBlocks;
import com.leafia.inventory.recipes.SolBlasterRecipes;
import com.leafia.items.machine.SolBlasterItems;
import com.leafia.items.machine.SolBlasterMaterials;
import com.leafia.items.weapon.CursedShields;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class SolBlasterContent {

    private SolBlasterContent() {}

    public static void register() {
        SolBlasterRecipes.register();
        SolBlasterItems.register();
        SolBlasterMaterials.register();
        SolBlasterEffects.register();
        CursedShields.register();
        CreativeContents.insertAfter(
                CreativeContents.Tab.MACHINES,
                Identifier.parse("leafia:amsp_receiver"),
                () -> new ItemStack(CursedBlocks.SOL_BLASTER.get()));
    }
}
