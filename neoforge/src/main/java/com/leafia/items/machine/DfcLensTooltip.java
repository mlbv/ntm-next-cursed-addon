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

import com.hbm.items.machine.LensItem;
import com.leafia.items.CursedDataComponents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class DfcLensTooltip {
    private DfcLensTooltip() {}

    public static long wear(ItemStack stack) {
        return stack.getItem() instanceof LensItem
                ? stack.getDamageValue()
                : stack.getOrDefault(CursedDataComponents.LENS_WEAR.get(), 0L);
    }

    public static void wear(ItemStack stack, long wear) {
        if (wear < 0) throw new IllegalArgumentException("Negative DFC lens wear");
        if (stack.getItem() instanceof LensItem) stack.setDamageValue(Math.toIntExact(wear));
        else if (wear == 0) stack.remove(CursedDataComponents.LENS_WEAR.get());
        else stack.set(CursedDataComponents.LENS_WEAR.get(), wear);
    }

    public static void append(ItemStack stack, Consumer<Component> adder) {
        DfcLens lens = (DfcLens) stack.getItem();
        long maximum = lens.dfc$maximumWear(), left = maximum - wear(stack);
        double percentage = (int) (left * 100000000D / maximum) / 1000000D;
        adder.accept(
                Component.translatable("desc.leafia.dfc.lens.ticks")
                        .append(Component.literal(" " + left + " / " + maximum))
                        .withStyle(ChatFormatting.DARK_AQUA));
        adder.accept(
                Component.translatable("desc.leafia.dfc.lens.remaining_percent")
                        .append(Component.literal(" "))
                        .append(Component.translatable("unit.percent", percentage))
                        .withStyle(ChatFormatting.DARK_AQUA));
        modifier(
                adder,
                "desc.leafia.dfc.lens.field",
                lens.dfc$fieldModifier(),
                lens.dfc$fieldModifier() >= 1 ? ChatFormatting.GREEN : ChatFormatting.RED,
                lens.dfc$fieldModifier() >= 1);
        modifier(
                adder,
                "desc.leafia.dfc.lens.drain",
                lens.dfc$drainModifier(),
                lens.dfc$drainModifier() >= 1 ? ChatFormatting.RED : ChatFormatting.GREEN,
                lens.dfc$drainModifier() >= 1);
        modifier(
                adder,
                "desc.leafia.dfc.lens.energy",
                lens.dfc$energyModifier(),
                lens.dfc$energyModifier() > 1 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY,
                lens.dfc$energyModifier() >= 1);
    }

    private static void modifier(
            Consumer<Component> adder,
            String key,
            float modifier,
            ChatFormatting color,
            boolean plus) {
        double difference = Math.round(modifier * 1000) * .10 - 100;
        adder.accept(
                Component.translatable(key)
                        .append(Component.literal(" "))
                        .append(
                                Component.translatable(
                                                "unit.percent", (plus ? "+" : "") + difference)
                                        .withStyle(color))
                        .withStyle(ChatFormatting.YELLOW));
    }

    public static int width(ItemStack stack) {
        return (int)
                Math.round(13D - 13D * wear(stack) / ((DfcLens) stack.getItem()).dfc$maximumWear());
    }

    public static int color(ItemStack stack) {
        return Mth.hsvToRgb(
                Math.max(
                                0,
                                1
                                        - (float)
                                                (wear(stack)
                                                        / (double)
                                                                ((DfcLens) stack.getItem())
                                                                        .dfc$maximumWear()))
                        / 3,
                1,
                1);
    }
}
