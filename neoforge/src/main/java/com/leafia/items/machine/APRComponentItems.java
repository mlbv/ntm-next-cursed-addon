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

import com.hbm.inventory.material.MaterialShape;
import com.hbm.items.CreativeContents;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedItems;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class APRComponentItems {
    public static final TagKey<Item> ULTRA_ALLOY_PLATES =
            MaterialShape.PLATE.privateTag("any_ultra_alloy");

    private APRComponentItems() {}

    public static void register() {
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.PARTS,
                Identifier.parse("leafia:ingot_tnalloy"),
                () -> new ItemStack(CursedItems.PLATE_MYSTICITE.get()));
    }
}
