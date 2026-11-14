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

import com.hbm.items.machine.RTGPelletItem;
import com.hbm.items.machine.RtgFuelHandler;
import com.leafia.items.CursedItems;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class NucliumRTGPellet extends RTGPelletItem {
    public NucliumRTGPellet(Properties properties) {
        super(properties, 120);
        setDecays(null, 2_000_000L, 4);
    }

    private double remainingFraction(ItemStack stack) {
        return Math.pow(0.5, (double) (getMaxLifespan() - getLifespan(stack)) / getHalfLife());
    }

    @Override
    public short power(ItemStack stack, RtgFuelHandler policy) {
        return (short) Math.ceil(getHeat(policy.decays()) * remainingFraction(stack));
    }

    @Override
    public ItemStack getDecayItem() {
        return new ItemStack(CursedItems.PELLET_RTG_FISSIUM.get());
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13F - (float) (1D - remainingFraction(stack)) * 13F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(
                Math.max(0F, (float) (1F - (1D - remainingFraction(stack)))) / 3F, 1F, 1F);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        lines.accept(
                Component.translatable("desc.item.rtgHeat", power(stack, RtgFuelHandler.current()))
                        .withStyle(ChatFormatting.RED));
        lines.accept(
                Component.translatable(
                                "desc.leafia.rtg.fuelLeft",
                                ((int) (remainingFraction(stack) * 100000000D)) / 1000000D)
                        .withStyle(ChatFormatting.GREEN));
        lines.accept(Component.translatable("desc.item.rtgDecay", getDecayItem().getHoverName()));
        lines.accept(Component.empty());
        lines.accept(
                Component.translatable(
                        "desc.leafia.rtg.ticks", getLifespan(stack), getMaxLifespan()));
        lines.accept(
                time("desc.leafia.rtg.halfLife", getHalfLife()).withStyle(ChatFormatting.GREEN));
        lines.accept(time("desc.leafia.rtg.remainingTime", getLifespan(stack)));
        lines.accept(time("desc.leafia.rtg.decayTime", getMaxLifespan()));
    }

    private static MutableComponent time(String key, long ticks) {
        long year = Math.floorDiv(ticks, 8_760_000L);
        long day = Math.floorDiv(ticks - year * 8_760_000L, 24_000L);
        long hour = Math.floorDiv(ticks - year * 8_760_000L - day * 24_000L, 1000L);
        double minutes = (ticks - year * 8_760_000L - day * 24_000L - hour * 1000L) / (1000 / 60D);
        int minute = (int) Math.floor(minutes);
        int second =
                (int)
                        Math.floor(
                                (ticks
                                                - year * 8_760_000L
                                                - day * 24_000L
                                                - hour * 1000L
                                                - minute * (1000 / 60D))
                                        / (1000 / 3600D));
        return Component.translatable(key, year, day, hour, minute, second);
    }
}
