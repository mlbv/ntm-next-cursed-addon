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

import com.hbm.config.BalanceConfig;
import com.hbm.config.RadiationConfig;
import com.hbm.handler.ArmorUtil;
import com.hbm.hazard.Exposure;
import com.hbm.hazard.helper.HazardHelper;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardKind;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.NtmMath;
import com.leafia.hazard.CursedHazardData;
import com.leafia.potion.CursedSkinDamage;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public enum CursedRadiationHazard implements HazardKind {
    ALPHA,
    BETA,
    GAMMA,
    NEUTRONS,
    XRAY,
    RADON;

    public static double exposure(LivingEntity target, double level, int count) {
        level *= count;
        if (HazardHelper.isHoldingReacher(target))
            level =
                    BalanceConfig.enable528
                            ? level * 20 / 49D
                            : NtmMath.dampedSqrt(level * 20) / 20;
        return level;
    }

    @Override
    public void onUpdate(LivingEntity target, float base, ItemStack stack) {
        if ((this == ALPHA || this == BETA) && base <= 0) return;
        if (this == RADON && !CursedHazardData.ENABLE_RADON.get()) return;
        double level = exposure(target, base, stack.getCount());
        ContaminationUtil.HazardType type = ContaminationUtil.HazardType.RADIATION;
        ContaminationUtil.ContaminationType contamination =
                ContaminationUtil.ContaminationType.CREATIVE;
        double dose;
        switch (this) {
            case ALPHA -> {
                int skin = CursedSkinDamage.getSkinDamage(target);
                float health = target.getHealth() / target.getMaxHealth();
                double div = health / 4.0 * 3.0 + 0.25D;
                if (skin >= 2
                        && target.getRandom()
                                        .nextInt(
                                                2000
                                                        - Math.min(
                                                                (int)
                                                                                Math.floor(
                                                                                        Math.pow(
                                                                                                level
                                                                                                        / 10.0,
                                                                                                0.8))
                                                                        * 100,
                                                                950))
                                == 0) CursedSkinDamage.hurtSkin(target, 3);
                dose = level * CursedHazardData.accountConfig(skin >= 3 ? 1.5 / div : 0.0);
            }
            case BETA -> {
                int skin = CursedSkinDamage.getSkinDamage(target);
                float health = target.getHealth() / target.getMaxHealth();
                if (target.getRandom().nextInt(2000) == 0) CursedSkinDamage.hurtSkin(target, 2);
                dose =
                        level
                                * CursedHazardData.accountConfig(
                                        skin >= 2
                                                ? (health < 0.5 ? 0.9 : 0.6)
                                                : (skin + 1) * (skin + 1) * 0.01);
            }
            case GAMMA -> dose = level * 0.05;
            case XRAY -> dose = level * 0.2;
            case NEUTRONS -> {
                type = ContaminationUtil.HazardType.NEUTRON;
                dose = level * 1.3;
            }
            case RADON -> {
                if (ArmorRegistry.hasProtection(
                        target, EquipmentSlot.HEAD, Exposure.PARTICLE_FINE)) {
                    ArmorUtil.damageGasMaskFilter(target, RadiationConfig.hazardRate);
                    return;
                }
                contamination = ContaminationUtil.ContaminationType.RAD_BYPASS;
                dose = level * RadiationConfig.hazardRate;
            }
            default -> throw new AssertionError(this);
        }
        ContaminationUtil.contaminate(target, type, contamination, dose);
    }

    @Override
    public void onDropped(ItemEntity item, float level) {}

    @Override
    public void appendTooltip(
            Player player,
            List<Component> lines,
            float level,
            ItemStack stack,
            List<HazardModifier> modifiers) {}
}
