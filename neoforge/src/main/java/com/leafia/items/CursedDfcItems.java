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

package com.leafia.items;

import com.hbm.items.CreativeContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedDfcItems {

    private CursedDfcItems() {}

    public static void register() {
        CreativeContents.insertAfter(
                CreativeContents.Tab.PARTS,
                Identifier.parse("hbm:nugget_u238"),
                () -> new ItemStack(CursedItems.NUGGET_U238M2.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.PARTS,
                Identifier.parse("hbm:nugget_australium_greater"),
                () -> new ItemStack(CursedItems.NUGGET_UNOBTAINIUM_LESSER.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.PARTS,
                Identifier.parse("hbm:nugget_australium_greater"),
                () -> new ItemStack(CursedItems.NUGGET_UNOBTAINIUM_GREATER.get()));
    }
}
