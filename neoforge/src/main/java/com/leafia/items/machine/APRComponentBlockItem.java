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

import com.leafia.blocks.machine.apr.APRComponentBlock;
import com.leafia.blocks.machine.apr.APRComponentContent;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TooltipDisplay;

public final class APRComponentBlockItem extends BlockItem {
    public APRComponentBlockItem(APRComponentBlock block, Properties properties) {
        super(
                block,
                properties.component(
                        DataComponents.BLOCK_STATE,
                        BlockItemStateProperties.EMPTY.with(
                                APRComponentBlock.TYPE, APRComponentBlock.Type.SUPPORT)));
    }

    @Override
    public Component getName(ItemStack stack) {
        var type = APRComponentContent.type(stack);
        return Component.translatable(
                getBlock().getDescriptionId()
                        + (type == APRComponentBlock.Type.SUPPORT
                                ? ""
                                : "." + type.getSerializedName()));
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        adder.accept(
                Component.literal("< ")
                        .append(Component.translatable("trait.leafia.machine.multiblock"))
                        .append(" >")
                        .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, adder, flag);
    }
}
