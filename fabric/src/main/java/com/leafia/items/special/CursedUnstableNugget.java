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

package com.leafia.items.special;

import com.hbm.entity.effect.NukeTorexEntity;
import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.hbm.items.special.UnstableItem;
import com.hbm.sound.ModSounds;
import com.hbm.util.GameTime;
import com.leafia.data.CursedExplosionData;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

public final class CursedUnstableNugget extends UnstableItem {
    public static final int FUSE_TICKS = 2000;
    public static final int BASE_RADIUS = 60;

    public CursedUnstableNugget(Properties properties) {
        super(properties, FUSE_TICKS);
    }

    public static int radiusForCount(int count) {
        return count <= 1
                ? BASE_RADIUS
                : (int) Math.max(1, Math.round(BASE_RADIUS * Math.cbrt(count)));
    }

    @Override
    public void expire(
            ServerLevel level, double x, double y, double z, int count, @Nullable Entity carrier) {
        int radius = radiusForCount(count);
        Entity detonator = carrier instanceof ItemEntity drop ? drop.getOwner() : carrier;
        level.addFreshEntity(
                NukeExplosionMK5Entity.statFac(level, radius, x, y, z).setDetonator(detonator));
        if (CursedExplosionData.EMIT_NUKE_CLOUDS.get())
            NukeTorexEntity.statFac(level, x, y, z, radius);
        level.playSound(
                null,
                BlockPos.containing(x, y, z),
                ModSounds.OLD_EXPLOSION.get(),
                SoundSource.PLAYERS,
                1F,
                1F);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        adder.accept(
                Component.translatable("trait.leafia.unstable").withStyle(ChatFormatting.DARK_RED));
        adder.accept(
                Component.translatable(
                                "desc.leafia.unstable.timing",
                                FUSE_TICKS / 20,
                                radiusForCount(stack.getCount()))
                        .withStyle(ChatFormatting.RED));
        adder.accept(
                Component.translatable(
                                "desc.item.unstable.decay",
                                elapsedTicks(stack, GameTime.ticks()) * 100 / FUSE_TICKS + "%")
                        .withStyle(ChatFormatting.RED));
    }
}
