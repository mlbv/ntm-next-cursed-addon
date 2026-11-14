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

package com.leafia.items.weapon;

import com.hbm.entity.projectile.BulletBaseMK4Entity;
import com.hbm.entity.projectile.BulletBeamBaseEntity;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.util.ContaminationUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class ShieldImpacts {
    public static final TagKey<EntityType<?>> BYPASSES_MYSTICITE =
            TagKey.create(
                    Registries.ENTITY_TYPE, Identifier.parse("leafia:bypasses_mysticite_shield"));

    private ShieldImpacts() {}

    public static boolean intercept(
            ServerLevel level, Player player, DamageSource source, float amount) {
        Entity cause = source.getDirectEntity();
        if (cause == null || !player.isBlocking()) return false;
        ItemStack stack = player.getItemBlockingWith();
        if (!(stack.getItem() instanceof CursedShieldItem shield)) return false;
        var fromCause =
                player.position().subtract(cause.getX(), cause.getEyeY(), cause.getZ()).normalize();
        var horizontal = new Vec3(fromCause.x, 0, fromCause.z);
        if (horizontal.dot(player.getViewVector(1)) >= 0) return false;
        if (shield.kind().absorbsBullets()
                && !cause.getType().builtInRegistryHolder().is(BYPASSES_MYSTICITE)
                && (cause instanceof BulletEntity
                        || cause instanceof BulletBaseMK4Entity
                        || cause instanceof BulletBeamBaseEntity)) {
            if (stack.isDamageableItem())
                stack.setDamageValue(
                        Math.min(
                                stack.getMaxDamage(),
                                stack.getDamageValue() + (int) Math.sqrt(amount)));
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.SHIELD_BLOCK,
                    SoundSource.PLAYERS,
                    1,
                    1);
            return true;
        }
        if (shield.kind() == CursedShieldKind.FISSITE && cause instanceof LivingEntity living)
            ContaminationUtil.contaminate(
                    living,
                    ContaminationUtil.HazardType.RADIATION,
                    ContaminationUtil.ContaminationType.CREATIVE,
                    70);
        if (shield.kind() == CursedShieldKind.PU238) {
            cause.igniteForSeconds(5);
            if (cause instanceof LivingEntity living)
                ContaminationUtil.contaminate(
                        living,
                        ContaminationUtil.HazardType.RADIATION,
                        ContaminationUtil.ContaminationType.CREATIVE,
                        10);
        }
        return false;
    }
}
