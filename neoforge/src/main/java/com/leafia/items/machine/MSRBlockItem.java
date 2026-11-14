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
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public final class MSRBlockItem extends BlockItem {
    private final boolean nuclear, shielded;

    public MSRBlockItem(
            Block block, Item.Properties properties, boolean nuclear, boolean shielded) {
        super(block, properties);
        this.nuclear = nuclear;
        this.shielded = shielded;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        var kind =
                Component.literal("< ")
                        .append(Component.translatable("trait.leafia.machine.multiblock"))
                        .append(Component.literal(" >"));
        kind.withStyle(ChatFormatting.GRAY)
                .append(
                        Component.literal(" -")
                                .append(Component.translatable("trait.leafia.machine.modular"))
                                .withStyle(ChatFormatting.GREEN));
        if (nuclear)
            kind.append(
                    Component.literal(" -")
                            .append(Component.translatable("trait.leafia.machine.nuclear"))
                            .withStyle(ChatFormatting.DARK_GREEN));
        lines.accept(kind);
        if (ModifierKeys.detailsHeld())
            for (var line :
                    TooltipStyle.lines(Component.translatable(getDescriptionId() + ".desc")))
                lines.accept(line.copy().withStyle(ChatFormatting.YELLOW));
        else lines.accept(TooltipStyle.holdDetails());
        if (shielded)
            lines.accept(
                    Component.translatable("trait.leafia.radshield")
                            .withStyle(ChatFormatting.DARK_GREEN));
        if (shielded && getBlock().getExplosionResistance() > 50)
            lines.accept(
                    Component.translatable("trait.blastres", getBlock().getExplosionResistance())
                            .withStyle(ChatFormatting.GOLD));
    }
}
