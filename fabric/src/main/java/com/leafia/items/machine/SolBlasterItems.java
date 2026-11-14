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

package com.leafia.items.machine;

import com.hbm.items.CreativeContents;
import com.hbm.registration.Reg;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedItems;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class SolBlasterItems {

    private SolBlasterItems() {}

    public static void register() {
        for (var item : List.of(CursedItems.INGOT_FISSIUM, CursedItems.BILLET_FISSIUM))
            CursedCreativeContents.insertBefore(
                    CreativeContents.Tab.PARTS,
                    Identifier.parse("leafia:ingot_chydalium"),
                    () -> new ItemStack(item.get()));
        for (var item :
                List.<Reg.Handle<? extends Item>>of(
                        CursedItems.INGOT_FISSITE,
                        CursedItems.PLATE_FISSITE,
                        CursedItems.INGOT_MYSTICITE))
            CursedCreativeContents.insertBefore(
                    CreativeContents.Tab.PARTS,
                    Identifier.parse("leafia:plate_mysticite"),
                    () -> new ItemStack(item.get()));
        for (var item :
                List.of(
                        CursedItems.CELLS_FISSITE,
                        CursedItems.CELLS_MYSTICITE,
                        CursedItems.BLANKET_FISSITE))
            CursedCreativeContents.insertBefore(
                    CreativeContents.Tab.PARTS,
                    Identifier.parse("leafia:blanket_mysticite"),
                    () -> new ItemStack(item.get()));
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.PARTS,
                Identifier.parse("leafia:blanket_mysticite_bundle"),
                () -> new ItemStack(CursedItems.BLANKET_FISSITE_BUNDLE.get()));
    }
}
