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
import com.leafia.items.CursedItems;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import static com.hbm.inventory.material.MaterialShape.*;
import static com.leafia.items.CursedMaterials.*;

public final class ZetaliteContent {

    private ZetaliteContent() {}

    public static void register() {
        for (var handle :
                List.of(
                        CursedItems.INGOT_NC279,
                        CursedItems.POWDER_NC279,
                        CursedItems.BILLET_NC279))
            CursedCreativeContents.insertBefore(
                    CreativeContents.Tab.PARTS,
                    Identifier.parse("leafia:ingot_taintium"),
                    () -> new ItemStack(handle.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.BLOCKS,
                () -> new ItemStack(CursedBlocks.ORE_CORIUM_ZETALITE.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.CONTROL,
                Identifier.parse("leafia:pellet_rtg_fissium"),
                () -> new ItemStack(CursedItems.PELLET_RTG_NC279.get()));
    }
}
