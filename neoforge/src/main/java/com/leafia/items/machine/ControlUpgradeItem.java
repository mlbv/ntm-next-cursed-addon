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

import com.hbm.handler.radio.RadioChannel;
import com.hbm.handler.radio.RadioSystem;
import com.hbm.items.CreativeContents;
import com.hbm.items.machine.upgrade.MachineUpgradeItem;
import com.hbm.util.TooltipStyle;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.CursedItems;
import com.leafia.packet.ControlUpgradePayload;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public final class ControlUpgradeItem extends MachineUpgradeItem {
    public static final int NO_CAP = Integer.MAX_VALUE;
    public static Consumer<ItemStack> OPEN_SCREEN = stack -> {};

    public ControlUpgradeItem(Properties properties) {
        super(properties);
    }

    public static String frequency(ItemStack stack) {
        return stack.getOrDefault(CursedDataComponents.FREQUENCY.get(), "");
    }

    public static int cap(Level level, Container container, int start, int end) {
        int cap = NO_CAP;
        for (int slot = start; slot <= end; slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.getItem() instanceof ControlUpgradeItem)
                cap = Math.min(cap, signal(level, frequency(stack)));
        }
        return cap;
    }

    private static int signal(Level level, String frequency) {
        RadioChannel channel = RadioSystem.read(level, frequency);
        if (channel == null) return 0;
        try {
            return Math.max(0, Integer.parseInt(channel.text()));
        } catch (NumberFormatException malformed) {
            return 0;
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.FAIL;
        if (level.isClientSide()) OPEN_SCREEN.accept(player.getMainHandItem());
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag) {
        tooltip.accept(Component.translatable(getDescriptionId() + ".freq", frequency(stack)));
        tooltip.accept(Component.empty());
        TooltipStyle.lines(Component.translatable(getDescriptionId() + ".desc")).forEach(tooltip);
    }

    public static void register() {
        ControlUpgradePayload.register();
        CreativeContents.insertAfter(
                CreativeContents.Tab.CONTROL,
                Identifier.parse("leafia:grenade_pink_cloud"),
                () -> new ItemStack(CursedItems.UPGRADE_CONTROL.get()));
    }
}
