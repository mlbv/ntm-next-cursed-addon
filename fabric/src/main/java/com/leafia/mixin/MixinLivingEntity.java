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

package com.leafia.mixin;

import com.leafia.hazard.CursedDeferredHazards;
import com.leafia.hazard.CursedSharpDamage;
import com.leafia.hazard.CursedSharpImpact;
import com.leafia.items.food.CursedFluidBottles;
import com.leafia.lib.CursedHazardDamageTypes;
import com.leafia.potion.CursedSkinDamage;
import com.leafia.world.gen.sellacity.SellacityRain;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Collection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity implements CursedSharpImpact, CursedDeferredHazards {
    @Unique private final FloatArrayList cursed$sharpHits = new FloatArrayList(0);
    @Unique private final IntArrayList cursed$skinRecoveries = new IntArrayList(0);
    @Unique private final IntArrayList cursed$retches = new IntArrayList(0);
    @Unique private float cursed$sharpImpact;
    @Unique private long cursed$sharpImpactTick;
    @Unique private @Nullable DamageSource cursed$sharpImpactSource;

    @Override
    public final FloatArrayList cursed$sharpHits() {
        return cursed$sharpHits;
    }

    @Override
    public final IntArrayList cursed$skinRecoveries() {
        return cursed$skinRecoveries;
    }

    @Override
    public final IntArrayList cursed$retches() {
        return cursed$retches;
    }

    @Inject(method = "onRemoval", at = @At("TAIL"))
    private void cursed$leaveDeferredHazards(Entity.RemovalReason reason, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        CursedSharpDamage.left(entity, reason);
        CursedSkinDamage.left(entity, reason);
        CursedFluidBottles.left(entity, reason);
    }

    @Override
    public final void cursed$recordSharpImpact(DamageSource source, float damage) {
        cursed$sharpImpact = damage;
        cursed$sharpImpactSource = source;
        cursed$sharpImpactTick = ((LivingEntity) (Object) this).level().getGameTime();
    }

    @WrapMethod(method = "hurtServer")
    private boolean cursed$attack(
            ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        boolean accepted = original.call(level, source, damage);
        LivingEntity entity = (LivingEntity) (Object) this;
        if (accepted && !(entity instanceof Player))
            CursedSharpDamage.attack(entity, source, damage);
        return accepted;
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void cursed$resetDamage(
            ServerLevel level, DamageSource source, float damage, CallbackInfo ci) {
        if (!source.is(CursedHazardDamageTypes.POINTED)) cursed$recordSharpImpact(source, 0);
    }

    @ModifyArg(
            method = "actuallyHurt",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V"),
            index = 1)
    private float cursed$actualDamage(float damage, @Local(argsOnly = true) DamageSource source) {
        if (!source.is(CursedHazardDamageTypes.POINTED)) cursed$recordSharpImpact(source, damage);
        if (source.is(DamageTypes.FALL)) {
            LivingEntity entity = (LivingEntity) (Object) this;
            CursedSharpDamage.queue(entity, damage, CursedSharpDamage.carried(entity));
        }
        return damage;
    }

    @Inject(
            method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V",
            at = @At("HEAD"))
    private void cursed$knockback(
            double power,
            double x,
            double z,
            DamageSource source,
            float damage,
            boolean fromEffect,
            CallbackInfo ci) {
        if (power > 0
                && damage > 0
                && source == cursed$sharpImpactSource
                && ((LivingEntity) (Object) this).level().getGameTime() == cursed$sharpImpactTick
                && !source.is(CursedHazardDamageTypes.POINTED)) {
            LivingEntity entity = (LivingEntity) (Object) this;
            CursedSharpDamage.queue(entity, cursed$sharpImpact, CursedSharpDamage.carried(entity));
        }
    }

    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void cursed$fireSkinDamage(
            ServerLevel level, DamageSource source, float damage, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.isInvulnerableTo(level, source)) CursedSkinDamage.fireDamage(entity, source);
    }

    @Inject(method = "onEffectsRemoved", at = @At("TAIL"))
    private void cursed$recoverSkin(Collection<MobEffectInstance> effects, CallbackInfo callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        for (MobEffectInstance effect : effects) CursedSkinDamage.removed(entity, effect);
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    private void leafia$acidRain(CallbackInfo ci) {
        SellacityRain.tick((LivingEntity) (Object) this);
    }
}
