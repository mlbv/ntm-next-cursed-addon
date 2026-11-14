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

package com.leafia.items.block;

import com.leafia.blockentity.machine.lftr.MSRFuel;
import com.leafia.blocks.CursedBlocks;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public final class FFFilterItem extends BlockItem {
    public FFFilterItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static @Nullable MSRFuel filter(ItemStack stack) {
        return MSRFuel.named(
                stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                        .copyTag()
                        .getStringOr("filter", ""));
    }

    private static void filter(ItemStack stack, MSRFuel selected) {
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        data.putString("filter", selected.name());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
    }

    public static ItemStack stack(MSRFuel selected) {
        var stack = new ItemStack(CursedBlocks.FF_FILTER.get());
        filter(stack, selected);
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return filter(context.getItemInHand()) == null
                ? InteractionResult.FAIL
                : super.useOn(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            var stack = player.getItemInHand(hand);
            var before = filter(stack);
            var values = MSRFuel.values();
            var selected = values[before == null ? 0 : (before.ordinal() + 1) % values.length];
            filter(stack, selected);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            player.sendSystemMessage(
                    Component.translatable(
                                    "tile.ff_filter.message",
                                    Component.translatable("tile.msr.fuel." + selected.name()))
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (data.contains("filter")) {
            var selected = filter(stack);
            var value =
                    selected == null
                            ? Component.translatable("gui.leafia.ff.filter_error")
                                    .withStyle(ChatFormatting.RED)
                            : Component.translatable("tile.msr.fuel." + selected.name());
            lines.accept(
                    Component.translatable("tile.ff_filter.filter", value)
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
