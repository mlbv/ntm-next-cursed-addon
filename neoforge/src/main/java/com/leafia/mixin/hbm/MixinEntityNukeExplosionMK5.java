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

import com.hbm.config.BombConfig;
import com.hbm.data.ExplosionData;
import com.hbm.entity.effect.FalloutRainEntity;
import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.hbm.explosion.ExplosionNukeRayParallelized;
import com.hbm.interfaces.ExplosionRay;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.effect.DigammaFallout;
import com.leafia.entity.effect.DigammaFalloutRain;
import com.leafia.entity.effect.EndothermicBlast;
import com.leafia.explosion.EndothermicExplosion;
import com.leafia.explosion.EndothermicRay;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NukeExplosionMK5Entity.class, remap = false)
public abstract class MixinEntityNukeExplosionMK5
        implements DigammaFallout.Producer, EndothermicExplosion.Yield {
    @Shadow private int strength;
    @Shadow private int radius;
    @Shadow private int algorithm;
    @Shadow private boolean fallout;
    @Unique private boolean leafia$digamma;

    @Override
    public void leafia$digammaFallout() {
        leafia$digamma = true;
    }

    @Override
    public void leafia$armYield(int radius) {
        if (radius == 0) radius = 25;
        strength = 2 * radius;
        this.radius = radius;
        algorithm = BombConfig.explosionAlgorithm;
        if (ExplosionData.DISABLE_NUCLEAR.get()) fallout = false;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void leafia$read(ValueInput input, CallbackInfo callback) {
        leafia$digamma = input.getBooleanOr("leafia_digamma_fallout", false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = true)
    private void leafia$write(ValueOutput output, CallbackInfo callback) {
        output.putBoolean("leafia_digamma_fallout", leafia$digamma);
    }

    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/advancement/AwardRegions;inLevel(Lnet/minecraft/server/level/ServerLevel;Ljava/util/function/Consumer;)V"))
    private void leafia$affectEntities(
            ServerLevel level, Consumer<ServerPlayer> award, Operation<Void> original) {
        if ((Object) this instanceof EndothermicBlast blast) blast.affectEntities();
        else original.call(level, award);
    }

    @WrapWithCondition(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/explosion/NuclearShockwave;sweep(Lnet/minecraft/world/level/Level;DDDD)V"))
    private boolean leafia$nativeDamage(Level level, double x, double y, double z, double radius) {
        return !((Object) this instanceof EndothermicBlast);
    }

    @WrapWithCondition(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/util/ContaminationUtil;radiate(Lnet/minecraft/world/level/Level;DDDDD)V"))
    private boolean leafia$radiate(
            Level level, double x, double y, double z, double range, double rad) {
        return !((Object) this instanceof EndothermicBlast);
    }

    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "NEW",
                            target =
                                    "(Lnet/minecraft/world/level/Level;DDDIII)Lcom/hbm/explosion/ExplosionNukeRayParallelized;"))
    private ExplosionNukeRayParallelized leafia$ray(
            Level level,
            double x,
            double y,
            double z,
            int strength,
            int radius,
            int algorithm,
            Operation<ExplosionNukeRayParallelized> original) {
        return (Object) this instanceof EndothermicBlast
                ? new EndothermicRay(level, x, y, z, strength, radius)
                : original.call(level, x, y, z, strength, radius, algorithm);
    }

    @WrapOperation(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lcom/hbm/interfaces/ExplosionRay;update(J)V"))
    private void leafia$rayUpdated(ExplosionRay ray, long budget, Operation<Void> original) {
        original.call(ray, budget);
        if ((Object) this instanceof EndothermicBlast blast) blast.rayUpdated(ray);
    }

    @WrapWithCondition(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/explosion/NukeDetonations;detonated(Lnet/minecraft/server/level/ServerLevel;DDF)V"))
    private boolean leafia$detonated(ServerLevel level, double x, double z, float radius) {
        return !((Object) this instanceof EndothermicBlast);
    }

    @WrapOperation(
            method = "spawnFallout",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/entity/effect/FalloutRainEntity;statFac(Lnet/minecraft/world/level/Level;IDDD)Lcom/hbm/entity/effect/FalloutRainEntity;"))
    private FalloutRainEntity leafia$rain(
            Level level,
            int scale,
            double x,
            double y,
            double z,
            Operation<FalloutRainEntity> original) {
        if ((Object) this instanceof EndothermicBlast blast) return blast.createFallout(scale);
        if (!leafia$digamma) return original.call(level, scale, x, y, z);
        DigammaFalloutRain rain =
                new DigammaFalloutRain(CursedEntities.ENTITY_DIGAMMA_FALLOUT_RAIN.get(), level);
        rain.setScale(Math.multiplyExact(scale, 5));
        rain.setPos(x, y, z);
        return rain;
    }
}
