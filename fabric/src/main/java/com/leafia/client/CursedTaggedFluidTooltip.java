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

package com.leafia.client;

import com.hbm.client.ModifierKeys;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.FluidTraitRegistry;
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.lftr.MSRFuel;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.inventory.fluid.trait.FT_LFTRCoolant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class CursedTaggedFluidTooltip {
    private CursedTaggedFluidTooltip() {}

    public static List<Component> lines(TaggedFluidTank tank, Fluid emptyType) {
        var stack = tank.contents();
        var fluid = stack.isEmpty() ? emptyType : stack.fluid();
        var lines = new ArrayList<Component>();
        lines.add(
                fluid == Fluids.EMPTY
                        ? NTMFluidProperties.getDisplayName(fluid)
                        : NTMFluidProperties.isOwn(fluid)
                                ? NTMFluidProperties.getDisplayName(fluid)
                                : CursedTaggedFluidCapabilities.nativeName(fluid));
        lines.add(
                Component.translatable("leafia.gui.fluid_amount", stack.amount(), tank.capacity()));
        if (fluid == Fluids.EMPTY) return List.copyOf(lines);
        var property = NTMFluidProperties.get(fluid);
        boolean lftr = property != null && property.hasTrait(FT_LFTRCoolant.class);
        int base =
                NTMFluidProperties.isOwn(fluid)
                        ? property.temperature()
                        : CursedTaggedFluidCapabilities.nativeTemperatureCelsius(fluid);
        int temperature = (int) (base + (lftr ? LftrFluidData.heat(stack.data()) : 0));
        if (temperature != 27)
            lines.add(
                    Component.translatable("desc.leafia.msr.temperature", temperature)
                            .withStyle(
                                    temperature < -130
                                            ? ChatFormatting.DARK_AQUA
                                            : temperature < 0
                                                    ? ChatFormatting.AQUA
                                                    : temperature < 100
                                                            ? ChatFormatting.YELLOW
                                                            : temperature < 300
                                                                    ? ChatFormatting.GOLD
                                                                    : temperature < 1000
                                                                            ? ChatFormatting.RED
                                                                            : temperature < 3000
                                                                                    ? ChatFormatting
                                                                                            .DARK_RED
                                                                                    : temperature
                                                                                                    < 20000
                                                                                            ? ChatFormatting
                                                                                                    .DARK_PURPLE
                                                                                            : ChatFormatting
                                                                                                    .LIGHT_PURPLE));
        var hidden = new ArrayList<Component>();
        boolean details = ModifierKeys.detailsHeld();
        if (property != null)
            for (var type : FluidTraitRegistry.kinds()) {
                var trait = property.getTrait(type);
                if (trait != null) {
                    trait.describe(lines::add);
                    if (details) trait.describeDetails(lines::add);
                    trait.describeDetails(hidden::add);
                }
            }
        if (lftr) {
            var mixture = LftrFluidData.mixture(stack.data());
            if (!mixture.isEmpty())
                lines.add(
                        Component.translatable("tile.msr.mixture")
                                .withStyle(ChatFormatting.LIGHT_PURPLE));
            for (var entry : mixture.entrySet()) {
                lines.add(
                        Component.translatable(
                                        "desc.leafia.msr.component",
                                        Component.translatable("tile.msr.fuel." + entry.getKey()),
                                        String.format(Locale.ROOT, "%01.3f", entry.getValue()))
                                .withStyle(ChatFormatting.LIGHT_PURPLE));
                var fuel = MSRFuel.named(entry.getKey());
                if (fuel != null) {
                    lines.add(
                            Component.translatable(
                                            "desc.leafia.msr.heat_function", fuel.functionString())
                                    .withStyle(ChatFormatting.LIGHT_PURPLE));
                    if (fuel.decayRate > 0)
                        lines.add(
                                Component.translatable(
                                                "desc.leafia.msr.decay_function", fuel.decayRate)
                                        .withStyle(ChatFormatting.DARK_PURPLE));
                }
            }
        }
        if (!hidden.isEmpty() && !details) lines.add(TooltipStyle.holdDetails());
        return List.copyOf(lines);
    }
}
