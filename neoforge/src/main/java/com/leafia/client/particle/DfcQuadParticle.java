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

package com.leafia.client.particle;

import com.hbm.client.particle.*;
import com.hbm.particle.*;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.render.DfcParticleRenderers;
import com.leafia.entity.effect.FolkvangrCloud;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class DfcQuadParticle extends LegacyMoveParticle
        implements QuadParticle, VisualParticle {
    public enum Kind {
        CHARGE,
        OVERCHARGE,
        CLOUD,
        VACUUM
    }

    public static final ParticleRenderType
            CHARGE = new ParticleRenderType("leafia:dfc_charge", "DFC"),
            OVERCHARGE = new ParticleRenderType("leafia:dfc_overcharge", "DFO"),
            CLOUD = new ParticleRenderType("leafia:fleija_cloud", "FLC"),
            VACUUM = new ParticleRenderType("leafia:fleija_vacuum", "FLV");
    final Kind kind;
    private float scale, previousScale, alpha = 1, gray = 1, roll;
    private final Vec3 center;
    private Vec3 direction;
    private double startDistance;
    private float baseScale, baseAlpha;
    private DfcClientEffects.Vacuum vacuum;
    private FolkvangrCloud cloud;
    private @Nullable VisualizationManager manager;

    private DfcQuadParticle(ClientLevel level, Vec3 position, Kind kind) {
        super(level, position.x, position.y, position.z);
        this.kind = kind;
        center = position;
        hasPhysics = false;
        direction = Vec3.ZERO;
    }

    public static DfcQuadParticle charge(ClientLevel level, Vec3 position) {
        var p = new DfcQuadParticle(level, position, Kind.CHARGE);
        p.startDistance = p.random.nextDouble() * .25 + .35;
        p.lifetime = 3 + p.random.nextInt(3);
        p.baseScale = .25F;
        p.direction =
                new Vec3(0, 0, 1)
                        .yRot((float) (p.random.nextDouble() * Math.PI * 2))
                        .xRot((float) (p.random.nextDouble() * Math.PI * 2));
        p.moveCharge(1);
        p.xo = p.x;
        p.yo = p.y;
        p.zo = p.z;
        p.previousScale = p.scale;
        return p;
    }

    public static DfcQuadParticle overcharge(ClientLevel level, Vec3 position) {
        var p = new DfcQuadParticle(level, position, Kind.OVERCHARGE);
        p.scale = (7 + p.random.nextFloat() * 3) * .1F;
        p.roll = (float) Math.toDegrees(p.random.nextDouble() * Math.PI * 4);
        p.lifetime = 1;
        return p;
    }

    public static DfcQuadParticle cloud(ClientLevel level, FolkvangrCloud cloud, Vec3 direction) {
        var e = (Entity) cloud;
        var p = new DfcQuadParticle(level, e.position(), Kind.CLOUD);
        p.cloud = cloud;
        p.cloudDirection = direction;
        p.scale = 3;
        p.gray = .9F + p.random.nextFloat() * .05F;
        p.alpha = 0;
        p.lifetime = 60;
        p.moveCloud();
        p.xo = p.x;
        p.yo = p.y;
        p.zo = p.z;
        return p;
    }

    private Vec3 cloudDirection;

    public static DfcQuadParticle vacuum(
            ClientLevel level,
            Vec3 position,
            float scale,
            float alpha,
            DfcClientEffects.Vacuum vacuum) {
        var p = new DfcQuadParticle(level, position, Kind.VACUUM);
        p.vacuum = vacuum;
        p.baseScale = scale;
        p.scale = scale;
        p.baseAlpha = alpha;
        p.alpha = alpha;
        p.gray = .9F + p.random.nextFloat() * .05F;
        p.startDistance = position.distanceTo(vacuum.position);
        p.lifetime = 200;
        return p;
    }

    private void moveCharge(double ratio) {
        double ease = Math.sin(ratio * Math.PI / 2);
        Vec3 p = center.add(direction.scale(ease * startDistance));
        setPos(p.x, p.y, p.z);
        scale = (float) (ease * baseScale);
    }

    private void moveCloud() {
        var e = (Entity) cloud;
        Vec3 p = e.position().add(cloudDirection.scale(cloud.dfc$scale() * 1.4));
        setPos(p.x, p.y, p.z);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        previousScale = scale;
        switch (kind) {
            case CHARGE -> {
                age += 2;
                if (age >= lifetime) remove();
                else moveCharge(1 - age / (double) lifetime);
            }
            case OVERCHARGE -> {
                if (age >= lifetime) remove();
                age++;
            }
            case CLOUD -> {
                if (((Entity) cloud).isRemoved()) {
                    remove();
                    return;
                }
                moveCloud();
                if (age <= 10) alpha = age / 10F;
                if (age >= 40) alpha = (float) Math.pow(1 - Math.min((age - 40) / 20F, 1), 1.5);
                if (++age >= 60) remove();
            }
            case VACUUM -> {
                Vec3 p = new Vec3(x, y, z);
                double distance = p.distanceTo(vacuum.position),
                        denominator = startDistance - vacuum.start / 2;
                double ratio =
                        denominator == 0
                                ? 0
                                : Math.max(0, (distance - vacuum.start / 2) / denominator);
                scale = baseScale * (float) Math.pow(ratio, .1);
                alpha = baseAlpha * (float) Math.pow(Math.max(0, 1 - ratio), .5);
                double force =
                        vacuum.force
                                * 1.75
                                * DfcClientEffects.vacuumEase(
                                        (distance - vacuum.start) / (vacuum.end - vacuum.start));
                Vec3 pull = vacuum.position.subtract(p).normalize().scale(force);
                xd += pull.x;
                yd += pull.y;
                zd += pull.z;
                move(xd, yd, zd);
                if (++age >= 200 || distance < vacuum.start / 2) remove();
            }
        }
    }

    @Override
    public ParticleRenderType getGroup() {
        return switch (kind) {
            case CHARGE -> CHARGE;
            case OVERCHARGE -> OVERCHARGE;
            case CLOUD -> CLOUD;
            case VACUUM -> VACUUM;
        };
    }

    @Override
    public double interpX(float partial) {
        return xo + (x - xo) * partial;
    }

    @Override
    public double interpY(float partial) {
        return yo + (y - yo) * partial;
    }

    @Override
    public double interpZ(float partial) {
        return zo + (z - zo) * partial;
    }

    @Override
    public float size(float partial) {
        return scale;
    }

    @Override
    public int argb(float partial) {
        return ARGB.colorFromFloat(
                kind == Kind.OVERCHARGE && partial >= .5F ? 0 : alpha, gray, gray, gray);
    }

    @Override
    public float spin(float partial) {
        return roll;
    }

    @Override
    public int light(float partial) {
        return kind == Kind.CHARGE || kind == Kind.OVERCHARGE
                ? LightCoordsUtil.FULL_BRIGHT
                : getLightCoords(partial);
    }

    @Override
    public ClientLevel level() {
        return level;
    }

    @Override
    public @Nullable VisualizationManager visualManager() {
        return manager;
    }

    @Override
    public void visualManager(@Nullable VisualizationManager value) {
        manager = value;
    }

    @Override
    public EffectVisual<?> visualize(VisualizationContext context, float partial) {
        return new QuadParticleVisual<>(context, this, DfcParticleRenderers.model(kind), partial);
    }
}
