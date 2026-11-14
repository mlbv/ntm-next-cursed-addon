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
import com.leafia.blockentity.FluorescentLightColumns;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;

public final class FluorescentLightContent {

    private FluorescentLightContent() {}

    public static ItemStack stack(boolean lit) {
        var stack = new ItemStack(CursedBlocks.LIGHT_UNLIT.get());
        if (lit)
            stack.set(
                    DataComponents.BLOCK_STATE,
                    BlockItemStateProperties.EMPTY.with(FluorescentLightBlock.LIT, true));
        return stack;
    }

    public static void register() {
        FluorescentLightColumns.init();
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.BLOCKS, CursedBlocks.BROOF.id(), () -> stack(false));
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.BLOCKS, CursedBlocks.BROOF.id(), () -> stack(true));
        CursedCreativeContents.append(
                CreativeContents.Tab.CONTROL,
                () -> new ItemStack(CursedBlocks.LIGHT_EMITTER.get()));
    }
}
