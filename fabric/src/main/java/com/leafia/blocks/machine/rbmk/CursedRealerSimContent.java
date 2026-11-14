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

package com.leafia.blocks.machine.rbmk;

import com.hbm.items.CreativeContents;
import com.leafia.blockentity.machine.rbmk.CursedRBMKData;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedRealerSimContent {

    private CursedRealerSimContent() {}

    public static void register() {
        CursedRBMKData.register();
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.MACHINES,
                Identifier.parse("leafia:wind_turbine_medium"),
                () -> new ItemStack(CursedBlocks.RBMK_ROD_REALERSIM.get()));
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.MACHINES,
                Identifier.parse("leafia:wind_turbine_medium"),
                () -> new ItemStack(CursedBlocks.RBMK_ROD_REALERSIM_MOD.get()));
    }
}
