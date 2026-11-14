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

import com.hbm.entity.projectile.MeteorEntity;
import com.hbm.world.feature.Meteorite;
import com.leafia.blockentity.machine.MeteorCrater;
import com.leafia.blockentity.machine.MeteorDiverters;
import com.leafia.data.CursedWorldData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MeteorEntity.class, remap = false)
public abstract class MixinEntityMeteor {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void leafia$divert(CallbackInfo callback) {
        var meteor = (MeteorEntity) (Object) this;
        if (!(meteor.level() instanceof ServerLevel level)) return;
        if (MeteorDiverters.divert(level, meteor)) callback.cancel();
        else MeteorCrater.falling(level, meteor);
    }

    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/explosion/BlastDebris;rubble(Lnet/minecraft/world/level/Level;DDDI)V"))
    private void leafia$crater(
            Level level, double x, double y, double z, int count, Operation<Void> original) {
        var meteor = (MeteorEntity) (Object) this;
        if (!CursedWorldData.CRATERS.get()) original.call(level, x, y, z, count);
        else if (!meteor.safe) MeteorCrater.impact((ServerLevel) level, meteor);
    }

    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/explosion/BlastSmoke;cloud(Lnet/minecraft/world/level/Level;DDDI)V"))
    private void leafia$tail(
            Level level, double x, double y, double z, int count, Operation<Void> original) {
        if (!CursedWorldData.CRATERS.get()) original.call(level, x, y, z, count);
    }

    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/world/feature/Meteorite;generate(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;ZZZ)V"))
    private void leafia$lower(
            Meteorite meteorite,
            WorldGenLevel level,
            RandomSource random,
            BlockPos position,
            boolean safe,
            boolean specials,
            boolean damaging,
            Operation<Void> original) {
        original.call(
                meteorite,
                level,
                random,
                !safe && CursedWorldData.CRATERS.get() ? position.below(2) : position,
                safe,
                specials,
                damaging);
    }
}
