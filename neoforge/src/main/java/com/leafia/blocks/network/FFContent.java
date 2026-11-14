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
import com.leafia.blockentity.network.FFPipeSelectionPredicate;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public final class FFContent {

    private FFContent() {}

    public static void register() {
        FFPipeSelectionPredicate.register();
        for (int style = 0; style < 3; style++) {
            int selected = style;
            CursedCreativeContents.append(
                    CreativeContents.Tab.TEMPLATES, () -> FFDuctStandardBlock.stack(selected));
        }
        for (var block :
                List.of(
                        CursedBlocks.FF_PUMP,
                        CursedBlocks.FF_CONVERTER,
                        CursedBlocks.FF_FILTER,
                        CursedBlocks.FF_DUCT_SOLID_SHIELDED))
            CursedCreativeContents.append(
                    CreativeContents.Tab.TEMPLATES, () -> new ItemStack(block.get()));
    }
}
