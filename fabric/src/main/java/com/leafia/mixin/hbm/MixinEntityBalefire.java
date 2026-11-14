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

import com.hbm.NuclearTech;
import com.hbm.config.HbmConfig;
import com.hbm.config.RuntimeConfig;
import com.hbm.entity.logic.BalefireEntity;
import com.hbm.entity.logic.ExplosionChunkloadingEntity;
import com.hbm.explosion.NuclearShockwave;
import com.hbm.explosion.spiral.BalefireColumnProcessor;
import com.hbm.explosion.spiral.ExplosionColumnProcessor;
import com.hbm.explosion.spiral.SpiralExplosion;
import com.leafia.explosion.CursedBalefireCrater;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BalefireEntity.class, remap = false)
public abstract class MixinEntityBalefire extends ExplosionChunkloadingEntity {
    @Shadow public int age;
    @Shadow public int destructionRange;
    @Shadow public SpiralExplosion exp;
    @Shadow public int speed;
    @Shadow public boolean did;
    @Unique private int leafia$remaining;

    protected MixinEntityBalefire(
            EntityType<? extends ExplosionChunkloadingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lcom/hbm/entity/logic/ExplosionChunkloadingEntity;tick()V",
                            shift = At.Shift.AFTER),
            cancellable = true)
    private void leafia$stepLoadedColumns(CallbackInfo callback) {
        if (!(level() instanceof ServerLevel)) return;
        callback.cancel();
        if (!did) {
            if (((RuntimeConfig) HbmConfig.RUNTIME).extendedLogging())
                NuclearTech.LOGGER.info(
                        "[NUKE] Initialized BF explosion at {} / {} / {} with strength {}!",
                        getX(),
                        getY(),
                        getZ(),
                        destructionRange);
            exp =
                    new SpiralExplosion(
                            level(),
                            (int) getX(),
                            (int) getY(),
                            (int) getZ(),
                            destructionRange,
                            new CursedBalefireCrater());
            did = true;
        }
        var crater = exp.getProcessor() instanceof CursedBalefireCrater cursed ? cursed : null;
        if (crater != null && !crater.ready(exp, exp.getNextX(), exp.getNextZ())) return;
        if (leafia$remaining == 0) leafia$remaining = ++speed;
        boolean finished = false;
        while (leafia$remaining > 0) {
            if (crater != null && !crater.ready(exp, exp.getNextX(), exp.getNextZ())) return;
            finished = exp.advanceColumn();
            leafia$remaining--;
            if (finished) discard();
        }
        if (!finished)
            NuclearShockwave.sweep(level(), getX(), getY(), getZ(), destructionRange * 2);
        age++;
    }

    @WrapOperation(
            method = "readAdditionalSaveData",
            at = @At(value = "NEW", target = "com/hbm/explosion/spiral/SpiralExplosion"))
    private SpiralExplosion leafia$restoreCrater(
            Level level,
            int x,
            int y,
            int z,
            int range,
            ExplosionColumnProcessor action,
            Operation<SpiralExplosion> original) {
        return original.call(
                level,
                x,
                y,
                z,
                range,
                action == BalefireColumnProcessor.INSTANCE ? new CursedBalefireCrater() : action);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void leafia$saveRound(ValueOutput output, CallbackInfo callback) {
        output.putInt("leafia_remaining_columns", leafia$remaining);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void leafia$loadRound(ValueInput input, CallbackInfo callback) {
        leafia$remaining = input.getIntOr("leafia_remaining_columns", 0);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (exp != null && exp.getProcessor() instanceof CursedBalefireCrater crater)
            crater.release(exp);
        super.remove(reason);
    }
}
