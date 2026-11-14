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

import com.leafia.blocks.machine.ams.AMSBaseBlock;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public final class AMSBlockItem extends BlockItem {
    public AMSBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        var row =
                Component.literal("< ")
                        .append(Component.translatable("trait.leafia.machine.multiblock"))
                        .append(" >")
                        .withStyle(ChatFormatting.GRAY);
        if (getBlock() instanceof AMSBaseBlock)
            row.append(
                    Component.literal(" -")
                            .append(Component.translatable("trait.leafia.machine.core"))
                            .withStyle(ChatFormatting.RED));
        lines.accept(row);
        if (getBlock() instanceof AMSBaseBlock) {
            lines.accept(
                    Component.literal("< ")
                            .append(Component.translatable("trait.leafia.machine.power"))
                            .append(" >")
                            .withStyle(ChatFormatting.AQUA));
            lines.accept(Component.translatable("desc.leafia.ams.base.0"));
            lines.accept(Component.translatable("desc.leafia.ams.base.1"));
        }
    }
}
