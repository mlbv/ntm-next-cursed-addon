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

package com.leafia.items.weapon;

import com.hbm.inventory.material.MaterialTags;
import com.hbm.items.CreativeContents;
import com.leafia.items.CursedItems;
import com.leafia.items.CursedMaterials;
import net.minecraft.world.item.ItemStack;

public final class AMRifleParts {
    public static final MaterialTags ULTRA_ALLOY =
            MaterialTags.anyOf("any_ultra_alloy", CursedMaterials.MYSTICITE);

    private AMRifleParts() {}

    public static void register() {
        CreativeContents.insertAfter(
                CreativeContents.Tab.PARTS,
                CursedItems.CELLS_MYSTICITE.id(),
                () -> new ItemStack(CursedItems.CELLS_MYSTICITE_FILLED.get()));
    }
}
