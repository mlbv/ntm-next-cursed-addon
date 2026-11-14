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

package com.leafia.hazard.type;

import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardKind;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CursedSharpHazard implements HazardKind {
    public static final float STACK_NERF = 0.75F;

    @Override
    public void onUpdate(LivingEntity entity, float level, ItemStack stack) {}

    @Override
    public void onDropped(ItemEntity entity, float level) {}

    @Override
    public void appendTooltip(
            Player player,
            List<Component> lines,
            float base,
            ItemStack stack,
            List<HazardModifier> modifiers) {
        double level = base;
        lines.add(
                Component.literal("[")
                        .append(Component.translatable("trait._hazarditem.sharp"))
                        .append("]")
                        .withStyle(ChatFormatting.DARK_RED));
        lines.add(
                Component.literal(" -::")
                        .withStyle(ChatFormatting.DARK_RED)
                        .append(
                                Component.translatable(
                                                "trait._hazarditem.sharp.add",
                                                Math.round(level) + "%")
                                        .withStyle(ChatFormatting.RED)));
        if (stack.getCount() > 1)
            lines.add(
                    Component.literal(" -::")
                            .withStyle(ChatFormatting.DARK_RED)
                            .append(
                                    Component.translatable(
                                                    "leafia.hazard.sharp_stack",
                                                    Component.translatable("desc.stack"),
                                                    Math.round(
                                                            level
                                                                            * stack.getCount()
                                                                            * (1 - STACK_NERF)
                                                                    + level * STACK_NERF))
                                            .withStyle(ChatFormatting.RED)));
    }
}
