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

package com.leafia.entity.projectile;

import com.hbm.entity.projectile.BulletBeamBaseEntity;
import com.hbm.entity.projectile.ProjectilePath;
import com.hbm.util.ChunkUtil;
import com.hbm.util.GameTime;
import com.leafia.entity.CursedEntities;
import com.leafia.items.CursedItems;
import com.leafia.items.weapon.AMRifleRay;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class AMRifleBeam extends BulletBeamBaseEntity {
    @Override
    protected BlockHitResult traceBlocks(Vec3 from, Vec3 to) {
        return AMRifleRay.clip(
                level(),
                new ClipContext(
                        from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    }

    @Override
    protected boolean canHitBlock(BlockHitResult hit) {
        return ChunkUtil.blockStateIfLoaded(level(), hit.getBlockPos()) != null;
    }

    @Override
    protected List<EntityHitResult> traceEntities(Vec3 from, Vec3 to) {
        return ProjectilePath.entitiesUnobstructed(this, from, to, this::canHitEntity, 0.3F);
    }

    @Override
    protected BulletBeamBaseEntity createRicochet(LivingEntity shooter, float baseDamage) {
        return new AMRifleBeam(shooter, baseDamage);
    }

    private long renderHueTick = Long.MIN_VALUE;
    private double renderHue;

    public AMRifleBeam(EntityType<? extends AMRifleBeam> type, Level level) {
        super(type, level);
        if (level.isClientSide()) refreshHue();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) refreshHue();
    }

    private void refreshHue() {
        long tick = GameTime.ticks();
        if (tick == renderHueTick) return;
        renderHueTick = tick;
        renderHue = level().getRandom().nextDouble() * 360;
    }

    public double renderHue() {
        return renderHue;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        config = getBulletConfig();
    }

    public AMRifleBeam(LivingEntity shooter, float baseDamage) {
        this(CursedEntities.ENTITY_AM_BEAM.get(), shooter.level());
        setOwner(shooter);
        setBulletConfig(CursedItems.AM_RIFLE_BULLET);
        damage = baseDamage * config.damageMult;
    }

    public AMRifleBeam(
            LivingEntity shooter,
            @Nullable Entity target,
            float baseDamage,
            double side,
            double height,
            double front) {
        this(CursedEntities.ENTITY_AM_BEAM.get(), shooter.level());
        setOwner(shooter);
        setBulletConfig(CursedItems.AM_RIFLE_BULLET);
        damage = baseDamage * config.damageMult;
        setPos(shooter.getEyePosition());
        if (target == null) setRotations(shooter.getYRot(), shooter.getXRot());
        else {
            Vec3 delta = target.getEyePosition().subtract(shooter.getEyePosition());
            setRotations(
                    (float) -Math.toDegrees(Math.atan2(-delta.x, -delta.z)) + 180,
                    (float)
                            -Math.toDegrees(
                                    Math.atan2(
                                            delta.y,
                                            Math.sqrt(delta.x * delta.x + delta.z * delta.z))));
        }
        double ax = -getXRot() / 180F * (float) Math.PI, ay = -getYRot() / 180F * (float) Math.PI;
        double cy = Math.cos(ax),
                sy = Math.sin(ax),
                y = height * cy + front * sy,
                z = front * cy - height * sy;
        double ca = Math.cos(ay), sa = Math.sin(ay);
        setPos(position().add(side * ca + z * sa, y, z * ca - side * sa));
        performHitscanExternal(250);
    }

    private void setRotations(float yaw, float pitch) {
        setYRot(yaw);
        setXRot(pitch);
        headingX =
                -Mth.sin(getYRot() / 180F * (float) Math.PI)
                        * Mth.cos(getXRot() / 180F * (float) Math.PI);
        headingZ =
                Mth.cos(getYRot() / 180F * (float) Math.PI)
                        * Mth.cos(getXRot() / 180F * (float) Math.PI);
        headingY = -Mth.sin(getXRot() / 180F * (float) Math.PI);
        entityData.set(EXACT_YAW, getYRot());
        entityData.set(EXACT_PITCH, getXRot());
    }
}
