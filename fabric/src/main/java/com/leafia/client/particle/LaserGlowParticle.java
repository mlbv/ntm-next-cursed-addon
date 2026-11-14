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
import com.leafia.client.render.LaserRenderers;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class LaserGlowParticle extends LegacyMoveParticle
        implements AnimatedUvParticle, VisualParticle {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:laser_glow", "LLG");
    private final float scale;
    private int frame;
    private @Nullable VisualizationManager manager;

    public LaserGlowParticle(ClientLevel level, Vec3 position, Vec3 velocity) {
        super(level, position.x, position.y, position.z);
        scale = (random.nextFloat() * .5F + .5F) * 2 * .75F * .5F;
        lifetime = (int) ((int) (8 / (random.nextDouble() * .8 + .2)) * .5F);
        xd = velocity.x;
        yd = velocity.y;
        zd = velocity.z;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) remove();
        frame = 7 - age * 8 / lifetime;
        move(xd, yd, zd);
        if (y == yo) {
            xd *= 1.1;
            zd *= 1.1;
        }
        xd *= .9599999785423279;
        yd *= .9599999785423279;
        zd *= .9599999785423279;
        if (onGround) {
            xd *= .699999988079071;
            zd *= .699999988079071;
        }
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
        return frame < 0 ? 0 : 0xFFFF0000;
    }

    @Override
    public int light(float partial) {
        return 255;
    }

    @Override
    public float u0() {
        return Math.max(frame, 0) / 8F;
    }

    @Override
    public float u1() {
        return (Math.max(frame, 0) / 16F + .0624375F) * 2;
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
        return new QuadParticleVisual<>(context, this, LaserRenderers.model(), partial);
    }
}
