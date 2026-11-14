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
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedDenseBuildingBlocks {

    private CursedDenseBuildingBlocks() {}

    public static void register() {
        Identifier anchor = Identifier.parse("hbm:meltdown_tool");
        for (var block :
                List.of(CursedBlocks.BLOCK_WELDED_OSMIRIDIUM, CursedBlocks.BLOCK_XANAXIUM)) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.CONTROL, anchor, () -> new ItemStack(block.get()));
            anchor = block.id();
        }
    }
}
