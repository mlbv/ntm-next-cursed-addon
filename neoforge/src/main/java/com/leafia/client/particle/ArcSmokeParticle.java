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

import com.hbm.client.particle.QuadParticleVisual;
import com.hbm.client.particle.VisualParticle;
import com.hbm.particle.LegacyMoveParticle;
import com.leafia.client.AnimatedUvParticle;
import com.leafia.client.render.FabricationRenderers;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ArcSmokeParticle extends LegacyMoveParticle
        implements AnimatedUvParticle, VisualParticle {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:arc_smoke", "LAS");
    private float scale = .5F, increase = .05F, alpha = .5F;
    private final float angle;
    private int frame;
    private @Nullable VisualizationManager manager;

    public ArcSmokeParticle(ClientLevel level, Vec3 position) {
        super(level, position.x, position.y, position.z);
        lifetime = 40;
        hasPhysics = false;
        double vx = (random.nextDouble() * 2 - 1) * .4000000059604645D,
                vy = (random.nextDouble() * 2 - 1) * .4000000059604645D,
                vz = (random.nextDouble() * 2 - 1) * .4000000059604645D;
        float speed = (float) (random.nextDouble() + random.nextDouble() + 1) * .15F,
                length = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        yd = (vy / length * speed * .4000000059604645D + .10000000149011612D) * .10000000149011612D;
        var rng = level.getRandom();
        xd = rng.nextGaussian() / 20 * .25;
        zd = rng.nextGaussian() / 20 * .25;
        angle = rng.nextFloat() * 360;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        yd += .3 / 20;
        yd *= .8;
        increase += .005F;
        scale += increase;
        frame = 7 - age * 4 / lifetime;
        move(xd, yd, zd);
        alpha = .5F - .5F * (float) Math.pow((double) age / lifetime, 2);
        if (++age >= lifetime) remove();
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    public float size(float partial) {
        return .1F * scale * Math.clamp((age + partial) / lifetime * 32F, 0, 1);
    }

    @Override
    public int argb(float partial) {
        return (int) (alpha * 255) << 24
                | (int) (.8F * alpha * 255) << 16
                | (int) (.925F * alpha * 255) << 8
                | (int) (.95F * alpha * 255);
    }

    @Override
    public float spin(float partial) {
        return (float) Math.toDegrees(angle);
    }

    @Override
    public int light(float partial) {
        return getLightCoords(partial);
    }

    @Override
    public float u0() {
        return frame / 8F;
    }

    @Override
    public float u1() {
        return (frame / 16F + .0624375F) * 2;
    }

    @Override
    public float v1() {
        return .999F;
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
        return new QuadParticleVisual<>(context, this, FabricationRenderers.smokeModel(), partial);
    }
}
