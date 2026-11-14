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

import com.hbm.entity.logic.NukeExplosionMK3Entity;
import com.hbm.entity.projectile.RBMKDebrisEntity;
import com.hbm.entity.projectile.ZirnoxDebrisEntity;
import com.hbm.explosion.spiral.ExplosionColumnProcessor;
import com.hbm.explosion.spiral.SoliniumColumnProcessor;
import com.hbm.explosion.spiral.SpiralExplosion;
import com.leafia.data.CursedExplosionData;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.effect.FolkvangrEntity;
import com.leafia.explosion.CursedSoliniumColumn;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NukeExplosionMK3Entity.class, remap = false, priority = 1100)
public abstract class MixinEntityNukeExplosionMK3 {
    @Shadow public boolean did;
    @Shadow public int extType;
    @Shadow public int age;

    @Inject(method = "tick", at = @At("HEAD"))
    private void leafia$eraseFuelDebris(CallbackInfo callback) {
        var driver = (NukeExplosionMK3Entity) (Object) this;
        if (extType != 1
                || !(driver.level() instanceof ServerLevel level)
                || !CursedExplosionData.allowsDestruction(level)) return;
        double radius = age;
        var bounds = new AABB(driver.position(), driver.position()).inflate(radius);
        for (var entity :
                level.getEntities(
                        driver,
                        bounds,
                        candidate ->
                                candidate instanceof RBMKDebrisEntity
                                        || candidate instanceof ZirnoxDebrisEntity)) {
            if (entity.position().distanceTo(driver.position()) > radius) continue;
            if (entity instanceof RBMKDebrisEntity debris
                            && debris.getDebrisType() == RBMKDebrisEntity.DebrisType.FUEL
                    || entity instanceof ZirnoxDebrisEntity zirnox
                            && zirnox.getDebrisType() == ZirnoxDebrisEntity.DebrisType.ELEMENT)
                entity.discard();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void leafia$replaceDriver(CallbackInfo callback) {
        var driver = (NukeExplosionMK3Entity) (Object) this;
        if (did
                || extType != 0
                || !(driver.level() instanceof ServerLevel level)
                || !CursedExplosionData.allowsDestruction(level)) return;
        var blast = new FolkvangrEntity(CursedEntities.ENTITY_NUKE_FOLKVANGR.get(), level);
        blast.setPos(driver.position());
        level.addFreshEntity(blast);
        driver.discard();
        callback.cancel();
    }

    @WrapOperation(
            method = "initExplosion",
            at = @At(value = "NEW", target = "com/hbm/explosion/spiral/SpiralExplosion"))
    private SpiralExplosion leafia$soliniumPolicy(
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
                action == SoliniumColumnProcessor.INSTANCE
                        ? CursedSoliniumColumn.INSTANCE
                        : action);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 1)
    private void leafia$refusePeacefulDimension(CallbackInfo callback) {
        var driver = (NukeExplosionMK3Entity) (Object) this;
        if (extType == 1
                && driver.level() instanceof ServerLevel
                && !CursedExplosionData.allowsDestruction(driver.level())) {
            driver.discard();
            callback.cancel();
        }
    }
}
