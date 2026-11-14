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
import com.leafia.client.render.DfcParticleRenderers;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class DfcAntiParticle extends LegacyMoveParticle
        implements QuadParticle, VisualParticle {
    private final Vec3 origin;
    private final boolean spiral;
    private int angle;
    private double distance = 1;
    private float alpha = 1;
    private @Nullable VisualizationManager manager;

    private DfcAntiParticle(
            ClientLevel level, Vec3 origin, boolean spiral, int angle, float vx, float vz) {
        super(level, origin.x, origin.y, origin.z);
        this.origin = origin;
        this.spiral = spiral;
        this.angle = angle;
        xd = vx;
        yd = 0;
        zd = vz;
        hasPhysics = false;
        lifetime = 50;
        if (spiral) {
            moveSpiral();
            xo = x;
            yo = y;
            zo = z;
        }
    }

    public static DfcAntiParticle spiral(ClientLevel level, Vec3 origin, int angle) {
        return new DfcAntiParticle(level, origin, true, angle, 0, 0);
    }

    public static DfcAntiParticle radial(ClientLevel level, Vec3 origin, float x, float z) {
        return new DfcAntiParticle(level, origin, false, 0, x, z);
    }

    private void moveSpiral() {
        distance += 2 / Math.pow(distance, .35);
        angle += (int) (10 / Math.pow(age + 1, .5)) * 2;
        double theta = angle / 180D * Math.PI;
        double px = origin.x + Math.cos(theta) * distance * 4,
                pz = origin.z + Math.sin(theta) * distance * 4;
        int bx = (int) px, bz = (int) pz;
        if (!level.hasChunk(bx >> 4, bz >> 4)) {
            remove();
            return;
        }
        setPos(px, level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz), pz);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (spiral) moveSpiral();
        else {
            xd *= random.nextFloat() * .1 + .9;
            yd *= random.nextFloat() * .1 + .9;
            zd *= random.nextFloat() * .1 + .9;
            move(xd, yd, zd);
        }
        if (age >= 10) alpha = (float) Math.pow(1 - Math.min((age - 10) / 40F, 1), 2);
        if (++age >= 50) remove();
    }

    @Override
    public ParticleRenderType getGroup() {
        return DfcQuadParticle.CLOUD;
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
        return spiral ? 2 : 1;
    }

    @Override
    public int argb(float partial) {
        return ARGB.colorFromFloat(alpha, 1, .149F, 0);
    }

    @Override
    public int light(float partial) {
        return getLightCoords(partial);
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
        return new QuadParticleVisual<>(
                context, this, DfcParticleRenderers.model(DfcQuadParticle.Kind.CLOUD), partial);
    }
}
