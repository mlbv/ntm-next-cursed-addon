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

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class DfcCrucifixItem extends Item {
    private final boolean survival;

    public DfcCrucifixItem(boolean survival, Properties properties) {
        super(properties);
        this.survival = survival;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        if (survival) {
            adder.accept(
                    Component.translatable("desc.leafia.dfc.crucifix")
                            .withStyle(ChatFormatting.GRAY));
            adder.accept(
                    Component.translatable("desc.leafia.dfc.crucifix.shut_down")
                            .withStyle(ChatFormatting.GRAY));
            adder.accept(
                    Component.translatable("desc.leafia.dfc.crucifix.failure")
                            .withStyle(ChatFormatting.GRAY));
        } else
            adder.accept(
                    Component.translatable("desc.leafia.dfc.crucifix.fix")
                            .withStyle(ChatFormatting.GRAY));
        adder.accept(
                Component.translatable("desc.leafia.dfc.crucifix.boosters")
                        .withStyle(ChatFormatting.RED));
    }
}
