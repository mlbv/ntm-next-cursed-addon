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
import com.hbm.particle.QuadParticle;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class MeteorSmokeParticle extends LegacyMoveParticle
        implements QuadParticle, VisualParticle {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:meteor_smoke", "LMS");
    public static final Identifier TEXTURE = Identifier.parse("hbm:textures/particle/contrail.png");
    private final float scale, multiplier;
    private float alpha;
    private @Nullable VisualizationManager manager;

    public MeteorSmokeParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            float scale,
            int lifetime,
            float multiplier) {
        super(level, x, y, z);
        this.scale = scale;
        this.lifetime = lifetime;
        this.multiplier = multiplier;
        alpha = multiplier;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        alpha = (1 - age / (float) lifetime) * multiplier;
        if (++age == lifetime) remove();
        xd *= .7599999785423279D;
        yd *= .7599999785423279D;
        zd *= .7599999785423279D;
        move(xd, yd, zd);
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    public float size(float partial) {
        return scale;
    }

    @Override
    public int argb(float partial) {
        return ((int) (alpha * 255) << 24) | 0x3f3f3f;
    }

    @Override
    public int light(float partial) {
        return 240;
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
        return new QuadParticleVisual<>(context, this, Models.SMOKE, partial);
    }

    private static final class Models {
        static final Model SMOKE = QuadParticleVisual.texturedLitModel(TEXTURE);
    }
}
