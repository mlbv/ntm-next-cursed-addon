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

package com.leafia.hazard;

import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.hbm.util.NtmMath;
import com.leafia.client.SludgeUnits;
import com.leafia.hazard.type.CursedRadiationHazard;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class CursedHazardTooltip {
    private CursedHazardTooltip() {}

    public static void append(ItemStack stack, @Nullable Player player, List<Component> lines) {
        if (CursedHazardData.ENABLE_CONTAMINATION_ON_GROUND.get()
                && stack.getItem() instanceof BlockItem item
                && CursedContaminationTerrain.isClean(item.getBlock())) {
            lines.add(
                    Component.literal("[")
                            .append(Component.translatable("trait.cleanroom"))
                            .append("]")
                            .withStyle(ChatFormatting.DARK_AQUA));
            lines.add(
                    Component.literal(" ")
                            .append(Component.translatable("trait.cleanroom.desc"))
                            .withStyle(ChatFormatting.AQUA));
        }
        double alpha = 0,
                beta = 0,
                xray = 0,
                gamma = 0,
                neutrons = 0,
                activation = 0,
                radon = 0,
                total = 0;
        for (HazardEntry entry : HazardSystem.getHazardsFromStack(stack)) {
            if (!(entry.type instanceof HazardTypeRadiation)
                    && !(entry.type instanceof CursedRadiationHazard)) continue;
            double value =
                    HazardModifier.evalAllModifiers(
                            stack, player, entry.baseLevel, entry.getMods());
            total += value * stack.getCount();
            if (entry.type instanceof HazardTypeRadiation) activation += value;
            else
                switch ((CursedRadiationHazard) entry.type) {
                    case ALPHA -> alpha += value;
                    case BETA -> beta += value;
                    case XRAY -> xray += value;
                    case GAMMA -> gamma += value;
                    case NEUTRONS -> neutrons += value;
                    case RADON -> radon += value;
                }
        }
        if (total <= 0) return;
        lines.add(
                Component.literal("[")
                        .append(Component.translatable("trait.radioactive"))
                        .append("]")
                        .withStyle(ChatFormatting.GREEN));
        if (alpha > 0)
            lines.add(line("trait._hazarditem.radioactive.alpha", alpha, ChatFormatting.RED));
        if (beta > 0)
            lines.add(line("trait._hazarditem.radioactive.beta", beta, ChatFormatting.AQUA));
        if (xray > 0)
            lines.add(line("trait._hazarditem.radioactive.x", xray, ChatFormatting.DARK_AQUA));
        if (gamma > 0)
            lines.add(
                    line("trait._hazarditem.radioactive.gamma", gamma, ChatFormatting.DARK_GREEN));
        if (neutrons > 0)
            lines.add(
                    line(
                            "trait._hazarditem.radioactive.neutrons",
                            neutrons,
                            ChatFormatting.YELLOW));
        if (activation > 0)
            lines.add(
                    line(
                            "trait._hazarditem.radioactive.activation",
                            activation,
                            ChatFormatting.DARK_GRAY));
        if (stack.getCount() > 1) lines.add(line("desc.stack", total, ChatFormatting.GOLD));
        if (radon > 0)
            lines.add(line("trait._hazarditem.radioactive.radon", radon, ChatFormatting.GREEN));
    }

    private static Component line(String key, double value, ChatFormatting color) {
        if (SludgeUnits.enabled()) value = SludgeUnits.radToExam(value);
        Component number =
                Component.literal(
                        Float.toString(
                                NtmMath.roundFloat(HazardTypeRadiation.getNewValue(value), 3)));
        if (value >= 1_000_000_000D)
            number = Component.empty().append(number).append(Component.translatable("desc.bil"));
        else if (value >= 1_000_000D)
            number = Component.empty().append(number).append(Component.translatable("desc.mil"));
        MutableComponent content =
                Component.translatable(
                                "leafia.hazard.radiation_line",
                                Component.translatable(key),
                                number,
                                Component.translatable(
                                        SludgeUnits.enabled()
                                                ? "leafia.hazard.expie"
                                                : "leafia.hazard.rad"))
                        .withStyle(color);
        return Component.literal(" -::").withStyle(ChatFormatting.GREEN).append(content);
    }
}
