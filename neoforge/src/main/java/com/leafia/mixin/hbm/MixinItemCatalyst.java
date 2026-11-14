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

import com.hbm.items.machine.CatalystItem;
import com.hbm.util.GameTime;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.DfcCatalyst;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = CatalystItem.class, remap = false)
public abstract class MixinItemCatalyst extends Item implements DfcCatalyst {
    @Unique private long leafia$power;
    @Unique private float leafia$powerModifier;
    @Unique private float leafia$heatModifier;
    @Unique private float leafia$fuelModifier;
    @Unique private int leafia$melting;

    @Shadow
    public abstract int getColor();

    protected MixinItemCatalyst(Properties properties) {
        super(properties);
    }

    @Override
    public void dfc$properties(
            long power, float powerModifier, float heatModifier, float fuelModifier, int melting) {
        leafia$power = power;
        leafia$powerModifier = powerModifier;
        leafia$heatModifier = heatModifier;
        leafia$fuelModifier = fuelModifier;
        leafia$melting = melting;
    }

    @Override
    public long dfc$absolutePower() {
        return leafia$power;
    }

    @Override
    public float dfc$powerModifier() {
        return leafia$powerModifier;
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
    public int dfc$meltingTemperature() {
        if (leafia$melting == 0)
            throw new IllegalStateException(
                    "Missing DFC catalyst properties: " + BuiltInRegistries.ITEM.getKey(this));
        return leafia$melting;
    }

    @Overwrite
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        adder.accept(
                Component.translatable("desc.leafia.dfc.catalyst.melting", dfc$meltingTemperature())
                        .withStyle(ChatFormatting.GOLD));
        modifier(
                adder,
                "desc.leafia.dfc.catalyst.energy",
                leafia$powerModifier,
                leafia$powerModifier >= 1,
                leafia$powerModifier >= 1 ? ChatFormatting.GREEN : ChatFormatting.RED);
        modifier(
                adder,
                "desc.leafia.dfc.catalyst.heat",
                leafia$heatModifier,
                leafia$heatModifier > 1,
                leafia$heatModifier > 1 ? ChatFormatting.RED : ChatFormatting.GREEN);
        modifier(
                adder,
                "desc.leafia.dfc.catalyst.fuel",
                leafia$fuelModifier,
                leafia$fuelModifier > 1,
                leafia$fuelModifier > 1 ? ChatFormatting.RED : ChatFormatting.GREEN);
        adder.accept(Component.empty());
        adder.accept(
                Component.translatable("desc.leafia.dfc.catalyst.containment")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Unique
    private static void modifier(
            Consumer<Component> adder,
            String key,
            float value,
            boolean plus,
            ChatFormatting color) {
        double difference = Math.round(value * 1000) * .10 - 100;
        adder.accept(
                Component.translatable(
                        key,
                        Component.translatable("unit.percent", (plus ? "+" : "") + difference)
                                .withStyle(color)));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int)
                Math.round(
                        13
                                - stack.getOrDefault(CursedDataComponents.CATALYST_DAMAGE.get(), 0D)
                                        * .13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        double damage = stack.getOrDefault(CursedDataComponents.CATALYST_DAMAGE.get(), 0D) / 100;
        if (damage > .666 && Math.floorMod(GameTime.millis(), 400) >= 200) return 0xFF0000;
        int color = getColor();
        int red =
                (int)
                        Math.round(
                                (((color >>> 16) & 255) / 255D
                                                + (.1 - ((color >>> 16) & 255) / 255D) * damage)
                                        * 255);
        int green =
                (int)
                        Math.round(
                                (((color >>> 8) & 255) / 255D
                                                + (.1 - ((color >>> 8) & 255) / 255D) * damage)
                                        * 255);
        int blue =
                (int)
                        Math.round(
                                ((color & 255) / 255D + (.1 - (color & 255) / 255D) * damage)
                                        * 255);
        return red << 16 | green << 8 | blue;
    }
}
