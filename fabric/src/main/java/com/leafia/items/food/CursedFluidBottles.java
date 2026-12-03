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

package com.leafia.items.food;

import com.hbm.extprop.LivingHazards;
import com.hbm.handler.pollution.PollutionType;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluidProperty;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.trait.CorrosiveTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Delicious;
import com.hbm.inventory.fluid.trait.PollutingTrait;
import com.hbm.inventory.fluid.trait.RadiationReleaseTrait;
import com.hbm.inventory.fluid.trait.ToxinTrait;
import com.hbm.items.CreativeContents;
import com.hbm.particle.EffectKinds.VomitMode;
import com.hbm.particle.helper.ParticleCreators;
import com.hbm.platform.ServerEvents;
import com.hbm.sound.ModSounds;
import com.hbm.util.ContaminationUtil;
import com.leafia.Cursed;
import com.leafia.items.CursedCreativeContents;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluid;

public final class CursedFluidBottles {
    public static final ResourceKey<DamageType> DRINK_HOT = key("drink_hot");
    public static final ResourceKey<DamageType> DRINK_CRYO = key("drink_cryo");
    public static final ResourceKey<DamageType> DRINK_ACID = key("drink_acid");
    public static final ResourceKey<DamageType> POISON = key("poison");

    private CursedFluidBottles() {}

    private static ResourceKey<DamageType> key(String path) {
        return ResourceKey.create(
                Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Cursed.MOD_ID, path));
    }

    public static void register() {
        CursedCreativeContents.insertAllBefore(
                CreativeContents.Tab.CONTROL,
                Identifier.parse("leafia:particle_dineutron"),
                out -> {
                    for (Fluid fluid : NTMFluids.displayOrder())
                        if (FluidBottleItem.holds(fluid)) out.accept(FluidBottleItem.of(fluid));
                });
        final Consumer<MinecraftServer> callback = CursedFluidBottles::tick;
        ServerEvents.TICK_PRE.add(callback);
    }

    public static void tick(MinecraftServer server) {
        if (!server.tickRateManager().runsNormally()) return;
        for (ServerLevel level : server.getAllLevels()) {
            var retching = ((com.leafia.extprop.CursedLevelState) (level)).leafia$retching();
            for (var iterator = retching.iterator(); iterator.hasNext(); ) {
                LivingEntity entity = iterator.next();
                var bursts = ((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$retches();
                for (int i = bursts.size() - 1; i >= 0; i--) {
                    ParticleCreators.vomit(level, entity, VomitMode.NORMAL, 15);
                    int left = bursts.getInt(i) - 1;
                    if (left == 0) bursts.removeInt(i);
                    else bursts.set(i, left);
                }
                if (bursts.isEmpty()) iterator.remove();
            }
        }
    }

    public static void left(LivingEntity entity, Entity.RemovalReason reason) {
        var bursts = ((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$retches();
        if (bursts.isEmpty()) return;
        ((com.leafia.extprop.CursedLevelState) (((ServerLevel) entity.level())))
                .leafia$retching()
                .remove(entity);
        if (reason != Entity.RemovalReason.CHANGED_DIMENSION) bursts.clear();
    }

    public static void arrived(ServerLevel level, LivingEntity entity) {
        if (!((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$retches().isEmpty())
            ((com.leafia.extprop.CursedLevelState) (level)).leafia$retching().add(entity);
    }

    public static void drink(ServerLevel level, LivingEntity entity, Fluid fluid) {
        NTMFluidProperty property = NTMFluidProperties.get(fluid);
        if (property == null) return;
        int temperature = property.temperature();
        if (temperature > 60) {
            entity.hurtServer(
                    level, level.damageSources().source(DRINK_HOT), (temperature - 60) / 400F * 20);
            if (temperature > 300) entity.igniteForSeconds((int) ((temperature - 300) / 50F + 3));
        } else if (temperature < -20) {
            entity.hurtServer(
                    level,
                    level.damageSources().source(DRINK_CRYO),
                    -(temperature + 20) / 200F * 20);
        }
        ToxinTrait toxin = property.getTrait(ToxinTrait.class);
        if (toxin != null) {
            for (ToxinTrait.Dose entry : toxin.doses()) {
                if (!(entry instanceof ToxinTrait.Afflict effects)) continue;
                for (MobEffectInstance effect : effects.effects())
                    entity.addEffect(
                            new MobEffectInstance(
                                    effect.getEffect(),
                                    effect.getDuration(),
                                    effect.getAmplifier()));
            }
        }
        CorrosiveTrait corrosive = property.getTrait(CorrosiveTrait.class);
        if (corrosive != null)
            entity.hurtServer(
                    level, level.damageSources().source(DRINK_ACID), corrosive.rating() / 3F);
        RadiationReleaseTrait radiation = property.getTrait(RadiationReleaseTrait.class);
        if (radiation != null)
            ContaminationUtil.contaminate(
                    entity,
                    ContaminationUtil.HazardType.RADIATION,
                    ContaminationUtil.ContaminationType.CREATIVE,
                    radiation.perMb() * FluidBottleItem.CAPACITY);
        if (entity instanceof Player player) {
            int fill = property.hasTrait(FT_Delicious.class) ? 5 : 2;
            player.getFoodData().eat(fill, fill);
        }
        float damage = property.nfpaHealth() * 5;
        PollutingTrait polluting = property.getTrait(PollutingTrait.class);
        if (polluting != null) {
            float poisoning = 0, coal = 0, asbestos = 0;
            for (Map.Entry<PollutionType, Float> entry : polluting.spilled().entrySet()) {
                float value = entry.getValue() * 1000;
                switch (entry.getKey()) {
                    case POISON -> poisoning += value * 50;
                    case SOOT -> {
                        poisoning += value * 10;
                        coal += value * 20;
                    }
                    case FALLOUT -> {
                        poisoning += value * 20;
                        asbestos += value * 20;
                    }
                    case HEAVYMETAL -> poisoning += value * 70;
                }
            }
            if (coal >= 1) LivingHazards.addBlackLung(entity, (int) coal);
            if (asbestos >= 1) LivingHazards.addAsbestos(entity, (int) asbestos);
            damage = Math.max(damage, poisoning);
        }
        damage *= 1.5F;
        boolean fatal = entity.getHealth() <= damage / 1.5;
        if (damage >= 12.5 && !fatal) {
            damage /= 1.5F;
            ((com.leafia.hazard.CursedDeferredHazards) (entity)).cursed$retches().add(10);
            ((com.leafia.extprop.CursedLevelState) (level)).leafia$retching().add(entity);
            level.playSound(
                    null,
                    Mth.floor(entity.getX()),
                    Mth.floor(entity.getY()),
                    Mth.floor(entity.getZ()),
                    ModSounds.PLAYER_VOMIT.get(),
                    SoundSource.NEUTRAL,
                    1.0F,
                    1.0F);
            entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 19));
        }
        if (damage >= 0.05) {
            entity.hurtServer(level, level.damageSources().source(POISON), damage);
            entity.addEffect(
                    new MobEffectInstance(
                            MobEffects.POISON,
                            (int) (damage * 20),
                            (int) Math.max(0, damage / 5 - 1)));
        }
    }
}
