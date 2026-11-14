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

package com.leafia.mixin.hbm;

import com.hbm.items.special.AMSCoreItem;
import com.hbm.items.special.CustomLoreItem;
import com.hbm.util.NumberFormatter;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.items.machine.DfcCoreItem;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = AMSCoreItem.class, remap = false)
public abstract class MixinItemAMSCore extends CustomLoreItem implements DfcCoreItem {
    protected MixinItemAMSCore(Properties properties) {
        super(properties);
    }

    @Unique private int leafia$power;
    @Unique private float leafia$heatModifier;
    @Unique private float leafia$fuelModifier;

    @Override
    public void dfc$properties(int power, float heatModifier, float fuelModifier) {
        leafia$power = power;
        leafia$heatModifier = heatModifier;
        leafia$fuelModifier = fuelModifier;
    }

    @Override
    public int dfc$power() {
        if (leafia$power == 0)
            throw new IllegalStateException(
                    "Missing DFC core properties: "
                            + BuiltInRegistries.ITEM.getKey((AMSCoreItem) (Object) this));
        return leafia$power;
    }

    @Override
    public float dfc$heatModifier() {
        return leafia$heatModifier;
    }

    @Override
    public float dfc$fuelModifier() {
        return leafia$fuelModifier;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, display, adder, flag);
        if (!DfcRuntimeData.enabled()) return;
        adder.accept(
                Component.translatable("desc.leafia.dfc.core.header")
                        .withStyle(ChatFormatting.DARK_AQUA));
        adder.accept(
                Component.translatable(
                                "desc.leafia.dfc.core.power",
                                NumberFormatter.formatCompact(dfc$power()))
                        .withStyle(ChatFormatting.AQUA));
        leafia$modifier(adder, "desc.leafia.dfc.core.heat", leafia$heatModifier);
        leafia$modifier(adder, "desc.leafia.dfc.core.fuel", leafia$fuelModifier);
    }

    @Unique
    private static void leafia$modifier(Consumer<Component> adder, String key, float value) {
        double delta = Math.round(value * 1000) * .10 - 100;
        adder.accept(
                Component.translatable(
                                key,
                                Component.translatable(
                                                "unit.percent", (value > 1 ? "+" : "") + delta)
                                        .withStyle(
                                                value > 1
                                                        ? ChatFormatting.RED
                                                        : ChatFormatting.GREEN))
                        .withStyle(ChatFormatting.AQUA));
    }
}
