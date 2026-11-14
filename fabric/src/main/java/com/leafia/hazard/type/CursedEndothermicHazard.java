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
import com.hbm.util.TooltipStyle;
import com.leafia.explosion.EndothermicExplosion;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class CursedEndothermicHazard implements HazardKind {
    @Override
    public void onUpdate(LivingEntity entity, float level, ItemStack stack) {}

    @Override
    public void onDropped(ItemEntity entity, float level) {}

    @Override
    public void appendTooltip(
            Player player,
            List<Component> lines,
            float level,
            ItemStack stack,
            List<HazardModifier> modifiers) {
        lines.add(
                Component.literal("[")
                        .append(Component.translatable("trait._hazarditem.containment"))
                        .append("]")
                        .withStyle(ChatFormatting.GOLD));
        lines.addAll(
                TooltipStyle.lines(Component.translatable("trait._hazarditem.containment.endo")));
    }

    public static void destroyed(
            ServerLevel level, DamageSource source, Vec3 origin, double yield) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD)) return;
        EndothermicExplosion.detonate(level, origin.x, origin.y, origin.z, yield);
    }
}
