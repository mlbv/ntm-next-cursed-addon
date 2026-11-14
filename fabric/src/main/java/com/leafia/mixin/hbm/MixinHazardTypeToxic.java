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

import com.hbm.data.RadiationData;
import com.hbm.handler.ArmorUtil;
import com.hbm.hazard.helper.HazardHelper;
import com.hbm.hazard.type.HazardTypeToxic;
import com.leafia.hazard.CursedAdvisorWarnings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(HazardTypeToxic.class)
public abstract class MixinHazardTypeToxic {
    @Overwrite
    public void onUpdate(LivingEntity target, float base, ItemStack stack) {
        double level = base;
        if (RadiationData.DISABLE_TOXIC.get()) return;
        boolean reacher = HazardHelper.isHoldingReacher(target),
                hazmat = target instanceof Player player && ArmorUtil.checkForHazmat(player);
        if (!hazmat && !reacher) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 110, (int) (level - 1)));
            if (level > 2)
                target.addEffect(
                        new MobEffectInstance(
                                MobEffects.SLOWNESS, 110, (int) Math.min(4, level - 4)));
            if (level > 4)
                target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 110, (int) level));
            if (target instanceof ServerPlayer player) CursedAdvisorWarnings.emit(player, 3);
        }
        if (!hazmat || !reacher) {
            if (level > 6 && target instanceof ServerPlayer player)
                CursedAdvisorWarnings.emit(player, 4);
            if (level > 6 && target.getRandom().nextInt((int) (2000 / level)) == 0)
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 110, (int) (level - 4)));
            if (level > 8)
                target.addEffect(
                        new MobEffectInstance(MobEffects.MINING_FATIGUE, 110, (int) (level - 8)));
            if (level > 16)
                target.addEffect(
                        new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 110, (int) (level - 16)));
        }
    }
}
