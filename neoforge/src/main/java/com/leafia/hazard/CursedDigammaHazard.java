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

import com.hbm.config.RadiationConfig;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardTypeDigamma;
import com.hbm.util.ContaminationUtil;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CursedDigammaHazard extends HazardTypeDigamma {
    @Override
    public void onUpdate(LivingEntity target, float base, ItemStack stack) {
        double level = base;
        if (level > 0)
            ContaminationUtil.applyDigammaData(
                    target, (level * stack.getCount() / 20D) * RadiationConfig.hazardRate);
    }

    @Override
    public void appendTooltip(
            Player player,
            List<Component> lines,
            float base,
            ItemStack stack,
            List<HazardModifier> modifiers) {
        double level = HazardModifier.evalAllModifiers(stack, player, base, modifiers);
        if (level <= 0) return;
        double display = Math.round(level * 10000D) / 10D;
        lines.add(
                Component.literal("[")
                        .append(Component.translatable("trait.digamma"))
                        .append("]")
                        .withStyle(ChatFormatting.RED));
        lines.add(
                Component.translatable("desc.leafia.digamma.rate", display)
                        .withStyle(ChatFormatting.DARK_RED));
        if (stack.getCount() > 1)
            lines.add(
                    Component.translatable(
                                    "desc.misc.hazardTypeDigamma.stack",
                                    Component.translatable(
                                            "desc.leafia.digamma.rate", display * stack.getCount()))
                            .withStyle(ChatFormatting.DARK_RED));
    }
}
