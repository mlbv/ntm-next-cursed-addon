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

import com.hbm.client.particle.VisualParticle;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import java.util.Random;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

public final class RBMKSmokeParticle extends Particle implements VisualParticle {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:rbmk_debris_smoke", "LRS");
    private final Random motionRandom;
    private final double[] offsets = new double[18];
    private final float[] gray = new float[6];
    private final float baseScale, maxScale;
    private float scale, alpha = .30F;
    private @Nullable VisualizationManager manager;

    public RBMKSmokeParticle(ClientLevel level, double x, double y, double z, float baseScale) {
        this(level, x, y, z, baseScale, new Random(), level.getRandom());
    }

    RBMKSmokeParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            float baseScale,
            Random motionRandom,
            RandomSource worldRandom) {
        super(level, x, y, z);
        if (!Float.isFinite(baseScale) || baseScale <= 0)
            throw new IllegalArgumentException("Invalid RBMK smoke scale " + baseScale);
        this.motionRandom = motionRandom;
        this.baseScale = baseScale;
        this.maxScale = baseScale * 3;
        hasPhysics = false;
        xd = yd = zd = 0;
        motionRandom.nextFloat();
        motionRandom.nextFloat();
        scale = (motionRandom.nextFloat() * .5F + .5F) * 2;
        motionRandom.nextFloat();
        worldRandom.nextFloat();
        double factor = Math.pow(baseScale, .75);
        lifetime = (int) (100 * factor) + worldRandom.nextInt(Math.max(1, (int) (50 * factor))) + 1;
        var shape = new Random(hashCode());
        for (int quad = 0; quad < 6; quad++) {
            for (int axis = 0; axis < 3; axis++)
                offsets[quad * 3 + axis] = shape.nextGaussian() * .5;
            gray[quad] = shape.nextFloat() * .4F;
        }
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        float ratio = (float) age / lifetime;
        alpha = .25F - ratio * .25F;
        age++;
        if (yd < .65F) yd += .01F;
        xd += motionRandom.nextGaussian() * .075F * ratio;
        zd += motionRandom.nextGaussian() * .075F * ratio;
        xd += .02 * ratio;
        zd -= .01 * ratio;
        if (age >= lifetime) remove();
        move(xd, yd, zd);
        xd *= .925;
        yd *= .925;
        zd *= .925;
        scale = baseScale + (maxScale - baseScale) * (float) Math.pow((float) age / lifetime, 1.5);
    }

    public double interpX(float partial) {
        return xo + (x - xo) * partial;
    }

    public double interpY(float partial) {
        return yo + (y - yo) * partial;
    }

    public double interpZ(float partial) {
        return zo + (z - zo) * partial;
    }

    public double offset(int quad, int axis) {
        return offsets[quad * 3 + axis];
    }

    public float halfSize() {
        return .75F * scale;
    }

    public int color(int quad) {
        int value = (int) (gray[quad] * 255F);
        return (int) (alpha * 255F) << 24 | value << 16 | value << 8 | value;
    }

    public int light(float partial) {
        var position = BlockPos.containing(x, y, z);
        return level.hasChunkAt(position) ? LightCoordsUtil.getLightCoords(level, position) : 0;
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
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
    public void visualManager(@Nullable VisualizationManager manager) {
        this.manager = manager;
    }

    @Override
    public EffectVisual<?> visualize(VisualizationContext context, float partial) {
        return new RBMKSmokeVisual(context, this, partial);
    }
}
