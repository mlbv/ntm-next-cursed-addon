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
import com.hbm.lib.ModifiedDamageSource;
import com.leafia.hazard.type.CursedSharpHazard;
import com.leafia.lib.CursedHazardDamageTypes;
import com.leafia.particle.CursedParticleEmitters;
import com.leafia.sound.CursedSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class CursedSharpDamage {
    private CursedSharpDamage() {}

    public static void attack(LivingEntity target, DamageSource source, float damage) {
        if (source.getDirectEntity() instanceof LivingEntity attacker)
            queue(
                    target,
                    damage,
                    List.of(
                            attacker.getItemBySlot(EquipmentSlot.MAINHAND),
                            attacker.getItemBySlot(EquipmentSlot.OFFHAND)));
    }

    public static List<ItemStack> carried(LivingEntity entity) {
        List<ItemStack> stacks = new ArrayList<>();
        if (entity instanceof Player player) {
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++)
                stacks.add(player.getInventory().getItem(slot));
        } else
            for (EquipmentSlot slot : EquipmentSlot.values())
                stacks.add(entity.getItemBySlot(slot));
        return stacks;
    }

    public static float additionalDamage(float baseDamage, List<ItemStack> stacks) {
        float modifier = 0, max = 0;
        for (ItemStack stack : stacks)
            if (!stack.isEmpty())
                for (HazardEntry hazard : HazardSystem.getHazardsFromStack(stack)) {
                    if (hazard.type instanceof CursedSharpHazard) {
                        modifier += (float) (hazard.baseLevel / 100 * stack.getCount());
                        max = Math.max(max, (float) hazard.baseLevel / 100);
                    }
                }
        return baseDamage
                * (modifier * (1 - CursedSharpHazard.STACK_NERF)
                        + max * CursedSharpHazard.STACK_NERF);
    }

    public static void queue(LivingEntity target, float baseDamage, List<ItemStack> stacks) {
        float damage = additionalDamage(baseDamage, stacks);
        if (damage > 0 && target.level() instanceof ServerLevel level) {
            ((com.leafia.hazard.CursedDeferredHazards) (target)).cursed$sharpHits().add(damage);
            ((com.leafia.extprop.CursedLevelState) (level)).leafia$sharpTargets().add(target);
        }
    }

    public static void left(LivingEntity entity, Entity.RemovalReason reason) {
        var hits = ((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$sharpHits();
        if (hits.isEmpty()) return;
        ((com.leafia.extprop.CursedLevelState) (((ServerLevel) entity.level())))
                .leafia$sharpTargets()
                .remove(entity);
        if (reason != Entity.RemovalReason.CHANGED_DIMENSION) hits.clear();
    }

    public static void arrived(ServerLevel level, LivingEntity entity) {
        if (!((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$sharpHits().isEmpty())
            ((com.leafia.extprop.CursedLevelState) (level)).leafia$sharpTargets().add(entity);
    }

    public static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            var targets = ((com.leafia.extprop.CursedLevelState) (level)).leafia$sharpTargets();
            if (targets.isEmpty()) continue;
            for (LivingEntity entity : targets.toArray(LivingEntity[]::new)) {
                if (!targets.remove(entity)) continue;
                if (level.tickRateManager().isEntityFrozen(entity)) {
                    targets.add(entity);
                    continue;
                }
                var hits = ((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$sharpHits();
                for (int due = hits.size(); due > 0 && !hits.isEmpty(); due--) {
                    float damage = hits.removeFloat(0);
                    if (!entity.hurtServer(
                            level,
                            ModifiedDamageSource.bypassingCooldown(
                                    CursedHazardDamageTypes.pointed(level)),
                            damage)) continue;
                    level.playSound(
                            null,
                            entity.blockPosition(),
                            CursedSounds.BLOOD_SPLAT.get(),
                            SoundSource.MASTER,
                            0.25F,
                            level.getRandom().nextFloat() * 0.2F + 0.9F);
                    level.playSound(
                            null,
                            entity.blockPosition(),
                            CursedSounds.POINTED.get(),
                            SoundSource.MASTER,
                            0.25F,
                            level.getRandom().nextFloat() * 0.2F + 0.9F);
                    CursedParticleEmitters.sweat(
                            level,
                            entity,
                            Blocks.REDSTONE_BLOCK.defaultBlockState(),
                            level.getRandom().nextInt(4) + 2);
                }
            }
        }
    }
}
