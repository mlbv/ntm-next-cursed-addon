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
import com.hbm.platform.ServerEvents;
import com.leafia.hazard.type.CursedSharpHazard;
import com.leafia.lib.CursedHazardDamageTypes;
import com.leafia.particle.CursedParticleEmitters;
import com.leafia.sound.CursedSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class CursedSharpDamage {
    private record Hit(LivingEntity target, float damage) {}

    private static final ArrayDeque<Hit> HITS = new ArrayDeque<>();

    private CursedSharpDamage() {}

    public static void register() {
        final Consumer<MinecraftServer> callback =
                server -> HITS.removeIf(hit -> hit.target.level().getServer() == server);
        ServerEvents.STOPPING.add(callback);
    }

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
        if (damage > 0 && target.level() instanceof ServerLevel) HITS.add(new Hit(target, damage));
    }

    public static void tick(MinecraftServer server) {
        int count = HITS.size();
        for (int i = 0; i < count; i++) {
            Hit hit = HITS.poll();
            if (hit == null) break;
            if (!(hit.target.level() instanceof ServerLevel level) || level.getServer() != server) {
                HITS.add(hit);
                continue;
            }
            if (level.tickRateManager().isEntityFrozen(hit.target)) {
                HITS.add(hit);
                continue;
            }
            LivingEntity entity = hit.target;
            if (!entity.hurtServer(
                    level,
                    ModifiedDamageSource.bypassingCooldown(CursedHazardDamageTypes.pointed(level)),
                    hit.damage)) continue;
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
