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

import com.hbm.items.machine.BatteryItem;
import com.hbm.util.NumberFormatter;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class CursedBatteryPackItem extends BatteryItem {
    public CursedBatteryPackItem(Properties properties, long discharge, long duration) {
        super(
                properties,
                Math.multiplyExact(discharge, duration),
                Math.multiplyExact(discharge, 10),
                discharge);
    }

    @Override
    protected long defaultCharge() {
        return 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getCharge(stack) != maxCharge;
    }

    @Override
    public ItemStack full() {
        var stack = new ItemStack(this);
        setCharge(stack, maxCharge);
        return stack;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        long charge = getCharge(stack);
        double percentage = charge * 1000 / maxCharge / 10D;
        adder.accept(
                Component.translatable(
                                "desc.shared.energyStoredOf",
                                NumberFormatter.formatCompact(charge),
                                NumberFormatter.formatCompact(maxCharge),
                                percentage)
                        .withStyle(ChatFormatting.GREEN));
        adder.accept(
                Component.translatable(
                                "desc.shared.chargeRate", NumberFormatter.formatCompact(chargeRate))
                        .withStyle(ChatFormatting.YELLOW));
        adder.accept(
                Component.translatable(
                                "desc.shared.dischargeRate",
                                NumberFormatter.formatCompact(dischargeRate))
                        .withStyle(ChatFormatting.YELLOW));
        adder.accept(
                Component.translatable(
                                "desc.item.batteryPack.timeForFullCharge",
                                maxCharge / chargeRate / 20 / 60D)
                        .withStyle(ChatFormatting.GOLD));
        adder.accept(
                Component.translatable(
                                "desc.item.batteryPack.chargeLastsFor",
                                maxCharge / dischargeRate / 20 / 60D)
                        .withStyle(ChatFormatting.GOLD));
    }
}
