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
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedItems;
import net.minecraft.world.item.ItemStack;

public final class CursedAPRItems {

    private CursedAPRItems() {}

    public static void register() {
        CursedCreativeContents.append(
                CreativeContents.Tab.PARTS,
                () -> new ItemStack(CursedItems.BLANKET_MYSTICITE.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.PARTS,
                () -> new ItemStack(CursedItems.BLANKET_MYSTICITE_BUNDLE.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.CONTROL,
                () -> new ItemStack(CursedItems.PARTICLE_CHYDALIUM.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.CONTROL,
                () -> new ItemStack(CursedItems.PARTICLE_ABSORPTION.get()));
    }
}
