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
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CoriumContent {

    private CoriumContent() {}

    public static void register() {
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.BLOCKS,
                Identifier.parse("leafia:ore_corium_zetalite"),
                () -> new ItemStack(CursedBlocks.ORE_CORIUM_CHERNOBYLITE.get()));
        for (int heat = 0; heat < 6; heat++) {
            int value = heat;
            CursedCreativeContents.insertBefore(
                    CreativeContents.Tab.BLOCKS,
                    Identifier.parse("leafia:digammitite"),
                    () -> CursedBlocks.BALEONITE.get().stack(value));
        }
    }
}
