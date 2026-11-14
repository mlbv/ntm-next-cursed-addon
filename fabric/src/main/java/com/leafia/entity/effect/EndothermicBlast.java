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

package com.leafia.entity.effect;

import com.hbm.entity.effect.FalloutRainEntity;
import com.hbm.entity.grenade.GrenadeUniversalEntity;
import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.hbm.entity.projectile.B92BeamEntity;
import com.hbm.entity.projectile.BulletBaseMK4Entity;
import com.hbm.interfaces.ExplosionRay;
import com.hbm.lib.ModifiedDamageSource;
import com.hbm.sound.ModSounds;
import com.leafia.data.CursedExplosionData;
import com.leafia.entity.CursedEntities;
import com.leafia.explosion.EndothermicRay;
import com.leafia.lib.EndothermicDamageTypes;
import com.leafia.packet.EndothermicAshes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class EndothermicBlast extends NukeExplosionMK5Entity {
    private int lowestRemovalY = Integer.MAX_VALUE;

    public EndothermicBlast(EntityType<? extends EndothermicBlast> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && !CursedExplosionData.allowsDestruction(level())) {
            discard();
            return;
        }
        super.tick();
    }

    public void rayUpdated(ExplosionRay ray) {
        lowestRemovalY = Math.min(lowestRemovalY, ((EndothermicRay) ray).lowestRemovalY());
    }

    public FalloutRainEntity createFallout(int scale) {
        var rain =
                new EndothermicFalloutRain(
                        CursedEntities.ENTITY_ENDOTHERMIC_FALLOUT_RAIN.get(), level());
        rain.setScale(scale);
        rain.setPos(getX(), getY(), getZ());
        if (lowestRemovalY != Integer.MAX_VALUE)
            rain.floodHeight(
                    lowestRemovalY + 1 + (int) Math.round(Math.pow(getRadius(), .65) / 2.5));
        return rain;
    }

    public void affectEntities() {
        damage((ServerLevel) level(), position(), getRadius());
    }

    static void damage(ServerLevel level, Vec3 origin, double radius) {
        var source = EndothermicDamageTypes.source(level);
        for (Entity entity :
                level.getEntities(null, new AABB(origin, origin).inflate(radius * 2))) {
            double distance = Math.sqrt(entity.distanceToSqr(origin));
            if (distance > radius || exempt(entity)) continue;
            Vec3 eye = entity.position().add(0, entity.getEyeHeight(), 0);
            if (level.clip(
                                    new ClipContext(
                                            origin,
                                            eye,
                                            ClipContext.Block.COLLIDER,
                                            ClipContext.Fluid.NONE,
                                            entity))
                            .getType()
                    != HitResult.Type.MISS) continue;
            boolean knock = true;
            float damage = (float) (250 * (radius - distance) / radius);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                knock =
                        living.hurtServer(
                                level, ModifiedDamageSource.of(source, true, 0, 100F, 0), damage);
                if (!living.isAlive()) pulverize(level, living);
            } else entity.hurtServer(level, source, damage);
            entity.igniteForSeconds(5F);
            if (knock)
                entity.setDeltaMovement(
                        entity.getDeltaMovement().add(eye.subtract(origin).normalize().scale(.2)));
        }
    }

    private static boolean exempt(Entity entity) {
        return entity instanceof Ocelot
                || entity instanceof B92BeamEntity
                || entity instanceof BulletBaseMK4Entity
                || entity instanceof GrenadeUniversalEntity;
    }

    private static void pulverize(ServerLevel level, LivingEntity entity) {
        int count =
                Math.clamp(
                        (int)
                                (entity.getBbWidth()
                                        * entity.getBbHeight()
                                        * entity.getBbWidth()
                                        * 25),
                        5,
                        50);
        EndothermicAshes.pulverize(level, entity, count, .25F);
        level.playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                ModSounds.DISINTEGRATION.get(),
                SoundSource.PLAYERS,
                2,
                .9F + entity.getRandom().nextFloat() * .2F);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        lowestRemovalY = input.getIntOr("lowest_removal_y", Integer.MAX_VALUE);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("lowest_removal_y", lowestRemovalY);
    }
}
