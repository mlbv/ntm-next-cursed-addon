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

package com.leafia.blocks.machine.apr;

import com.hbm.items.CreativeContents;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.BlockState;

public final class APRComponentContent {

    private APRComponentContent() {}

    public static BlockState state(APRComponentBlock.Type type) {
        return CursedBlocks.APR_COMPONENT
                .get()
                .defaultBlockState()
                .setValue(APRComponentBlock.TYPE, type);
    }

    public static ItemStack stack(APRComponentBlock.Type type) {
        return stack(type, 1);
    }

    public static ItemStack stack(APRComponentBlock.Type type, int count) {
        var stack = new ItemStack(CursedBlocks.APR_COMPONENT.get(), count);
        stack.set(
                DataComponents.BLOCK_STATE,
                BlockItemStateProperties.EMPTY.with(APRComponentBlock.TYPE, type));
        return stack;
    }

    public static APRComponentBlock.Type type(ItemStack stack) {
        var data = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        String value = data.properties().getOrDefault("variant", "support");
        return APRComponentBlock.TYPE
                .getValue(value)
                .orElseThrow(
                        () ->
                                new IllegalArgumentException(
                                        "Unknown APR component variant " + value));
    }

    public static void register() {
        for (var type : APRComponentBlock.Type.values())
            CursedCreativeContents.append(CreativeContents.Tab.MACHINES, () -> stack(type));
    }
}
