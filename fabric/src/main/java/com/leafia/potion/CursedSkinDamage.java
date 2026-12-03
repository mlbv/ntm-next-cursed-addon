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

package com.leafia.potion;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.leafia.hazard.CursedAdvisorWarnings;
import com.leafia.particle.CursedParticleEmitters;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

public final class CursedSkinDamage {
    public static final RegistryHandle<MobEffect> EFFECT =
            Registrar.registerMobEffect("leafia:skindamage", SkinDamageEffect::new);
    private static Holder<MobEffect> holder;

    private CursedSkinDamage() {}

    public static Holder<MobEffect> effect() {
        if (holder == null) holder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(EFFECT.get());
        return holder;
    }

    public static void register() {
        CursedAdvisorWarnings.register();
    }

    public static int getSkinDamage(LivingEntity entity) {
        MobEffectInstance effect = entity.getEffect(effect());
        return effect == null ? 0 : effect.getAmplifier() + 1;
    }

    public static void hurtSkin(LivingEntity entity, int maximumLevel) {
        if (maximumLevel < 1 || maximumLevel > 3)
            throw new IllegalArgumentException("Damaged skin maximum level must be1..3");
        int maximum = maximumLevel - 1, amplifier = 0;
        MobEffectInstance current = entity.getEffect(effect());
        if (current != null) {
            if (current.getAmplifier() > maximum) return;
            amplifier = Math.min(current.getAmplifier() + 1, maximum);
        }
        entity.addEffect(new MobEffectInstance(effect(), 9000, amplifier, false, false, true));
        if (entity instanceof ServerPlayer player && amplifier > 0)
            CursedAdvisorWarnings.emit(player, amplifier);
    }

    public static void fireDamage(LivingEntity entity, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FIRE)
                && entity.getRandom().nextInt(5 + 5 * getSkinDamage(entity)) == 0)
            hurtSkin(entity, 3);
    }

    public static void removed(LivingEntity entity, MobEffectInstance effect) {
        if (entity.level() instanceof ServerLevel level
                && effect.getEffect().is(CursedSkinDamage.effect())
                && effect.getAmplifier() > 0) {
            ((com.leafia.hazard.CursedDeferredHazards) (entity))
                    .cursed$skinRecoveries()
                    .add(effect.getAmplifier() - 1);
            ((com.leafia.extprop.CursedLevelState) (level)).leafia$skinRecoveries().add(entity);
        }
    }

    public static void left(LivingEntity entity, Entity.RemovalReason reason) {
        var recoveries =
                ((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$skinRecoveries();
        if (recoveries.isEmpty()) return;
        ((com.leafia.extprop.CursedLevelState) (((ServerLevel) entity.level())))
                .leafia$skinRecoveries()
                .remove(entity);
        if (reason != Entity.RemovalReason.CHANGED_DIMENSION) recoveries.clear();
    }

    public static void arrived(ServerLevel level, LivingEntity entity) {
        if (!((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$skinRecoveries().isEmpty())
            ((com.leafia.extprop.CursedLevelState) (level)).leafia$skinRecoveries().add(entity);
    }

    public static void tick(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            var pending = ((com.leafia.extprop.CursedLevelState) (level)).leafia$skinRecoveries();
            if (pending.isEmpty()) continue;
            for (LivingEntity entity : pending.toArray(LivingEntity[]::new)) {
                if (!pending.remove(entity)) continue;
                if (level.tickRateManager().isEntityFrozen(entity)) {
                    pending.add(entity);
                    continue;
                }
                var recoveries =
                        ((com.leafia.hazard.CursedDeferredHazards) (entity))
                                .cursed$skinRecoveries();
                for (int due = recoveries.size(); due > 0 && !recoveries.isEmpty(); due--) {
                    int amplifier = recoveries.removeInt(0);
                    if (entity.isAlive())
                        entity.addEffect(
                                new MobEffectInstance(
                                        effect(), 6000, amplifier, false, false, true));
                }
            }
        }
    }

    private static final class SkinDamageEffect extends MobEffect {
        private SkinDamageEffect() {
            super(MobEffectCategory.HARMFUL, 0xe11313);
        }

        @Override
        public String getDescriptionId() {
            return "potion.skindamage";
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int tick, int amplifier) {
            return true;
        }

        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
            int stage = Math.min(amplifier, 2);
            if (entity.getRandom().nextInt(50 - stage * 20) == 0)
                CursedParticleEmitters.sweat(
                        level, entity, Blocks.REDSTONE_BLOCK.defaultBlockState(), 1);
            return true;
        }
    }
}
