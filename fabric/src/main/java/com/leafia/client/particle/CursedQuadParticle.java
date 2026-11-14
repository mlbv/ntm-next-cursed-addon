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
import org.jspecify.annotations.Nullable;

public abstract class CursedQuadParticle extends LegacyMoveParticle
        implements QuadParticle, VisualParticle {
    protected float scale;
    private @Nullable VisualizationManager manager;

    protected CursedQuadParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected abstract Model retainedModel();

    @Override
    public final float size(float partial) {
        float fraction = (age + partial) / lifetime;
        return scale * (1 - fraction * fraction * .5F);
    }

    @Override
    public final int argb(float partial) {
        return -1;
    }

    @Override
    public final int light(float partial) {
        return getLightCoords(partial);
    }

    @Override
    public final double interpX(float partial) {
        return xo + (x - xo) * partial;
    }

    @Override
    public final double interpY(float partial) {
        return yo + (y - yo) * partial;
    }

    @Override
    public final double interpZ(float partial) {
        return zo + (z - zo) * partial;
    }

    @Override
    public final ClientLevel level() {
        return level;
    }

    @Override
    public final @Nullable VisualizationManager visualManager() {
        return manager;
    }

    @Override
    public final void visualManager(@Nullable VisualizationManager value) {
        manager = value;
    }

    @Override
    public final EffectVisual<?> visualize(VisualizationContext context, float partial) {
        return new QuadParticleVisual<>(context, this, retainedModel(), partial);
    }
}
