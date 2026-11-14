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

import com.hbm.client.ModifierKeys;
import com.hbm.util.TooltipStyle;
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
import com.leafia.blocks.machine.pwr.PWRComponentBlock;
import com.leafia.blocks.machine.pwr.PWRPassiveBlock;
import com.leafia.blocks.machine.pwr.PWRPortBlock;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public final class PWRBasicItem extends BlockItem {
    public PWRBasicItem(Block block, Properties properties) {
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
        if (getBlock() instanceof PWRPassiveBlock || getBlock() instanceof PWRComponentBlock) {
            lines.accept(
                    Component.literal("< ")
                            .append(Component.translatable("trait.leafia.machine.multiblock"))
                            .append(" >")
                            .withStyle(ChatFormatting.GRAY)
                            .append(
                                    Component.literal(" -")
                                            .append(
                                                    Component.translatable(
                                                            "trait.leafia.machine.modular"))
                                            .withStyle(ChatFormatting.GREEN)));
            if (getBlock() instanceof PWRPassiveBlock part
                    && part.kind != PWRPassiveBlock.Kind.EXCHANGER)
                lines.accept(
                        Component.literal("< ")
                                .append(
                                        Component.translatable(
                                                "trait.leafia.machine.heat_exchanger"))
                                .append(" >")
                                .withStyle(ChatFormatting.GOLD));
            if (getBlock() instanceof PWRPassiveBlock part
                    && part.kind == PWRPassiveBlock.Kind.CONDUCTOR)
                lines.accept(
                        Component.translatable(
                                        "leafia.pwr.formerly_two",
                                        Component.translatable("block.hbm.reactor_conductor"),
                                        Component.translatable("block.hbm.reactor_computer"))
                                .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (ModifierKeys.detailsHeld())
            for (var line :
                    TooltipStyle.lines(Component.translatable(getDescriptionId() + ".desc")))
                lines.accept(line.copy().withStyle(ChatFormatting.YELLOW));
        else lines.accept(TooltipStyle.holdDetails());
        if (getBlock() instanceof PWRColumnBlock column
                && column.kind == PWRColumnBlock.Kind.FUEL) {
            lines.accept(
                    Component.translatable("trait.leafia.machine.nuclear")
                            .withStyle(ChatFormatting.DARK_GREEN));
            lines.accept(
                    Component.translatable(
                                    "leafia.pwr.formerly_one",
                                    Component.translatable("block.hbm.reactor_element"))
                            .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (getBlock() instanceof PWRColumnBlock column
                && column.kind == PWRColumnBlock.Kind.CONTROL)
            lines.accept(
                    Component.translatable(
                                    "leafia.pwr.formerly_one",
                                    Component.translatable("block.hbm.reactor_control"))
                            .withStyle(ChatFormatting.DARK_PURPLE));
        if (getBlock() instanceof PWRPortBlock
                || !(getBlock() instanceof PWRComponentBlock)
                        && !(getBlock() instanceof PWRPassiveBlock))
            lines.accept(
                    Component.translatable("trait.leafia.radshield")
                            .withStyle(ChatFormatting.DARK_GREEN));
        if (getBlock().getExplosionResistance() > 50)
            lines.accept(
                    Component.translatable("trait.blastres", getBlock().getExplosionResistance())
                            .withStyle(ChatFormatting.GOLD));
    }
}
