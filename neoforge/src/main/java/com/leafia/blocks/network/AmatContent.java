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

package com.leafia.blocks.network;

import com.hbm.items.CreativeContents;
import com.leafia.blockentity.network.AmatGraph;
import com.leafia.blockentity.network.OrdinaryAntimatter;
import com.leafia.blocks.CursedBlocks;
import net.minecraft.world.item.ItemStack;

public final class AmatContent {

    private AmatContent() {}

    public static void register() {
        AmatGraph.register();
        OrdinaryAntimatter.register();
        CreativeContents.insertAfter(
                CreativeContents.Tab.TEMPLATES,
                CursedBlocks.FF_DUCT_SOLID_SHIELDED.id(),
                () -> new ItemStack(CursedBlocks.AMAT_DUCT.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.TEMPLATES,
                CursedBlocks.AMAT_DUCT.id(),
                () -> new ItemStack(CursedBlocks.AMAT_DUCT_CHARGER.get()));
    }
}
