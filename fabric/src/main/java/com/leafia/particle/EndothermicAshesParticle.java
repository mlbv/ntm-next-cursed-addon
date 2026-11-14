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

package com.leafia.particle;

import com.hbm.client.particle.AshesVisual;
import com.hbm.particle.AshesParticle;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.resources.Identifier;

public final class EndothermicAshesParticle extends AshesParticle {
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/particle/particle_base.png");
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:endothermic_ashes", "HAS");
    private static final Model FALLING = AshesVisual.fallingModel(TEXTURE),
            SETTLED = AshesVisual.settledModel(FALLING);

    public EndothermicAshesParticle(ClientLevel level, double x, double y, double z, float scale) {
        super(level, x, y, z, scale);
    }

    @Override
    public float settledY(float y) {
        return (float) (y + .05D);
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    public EffectVisual<?> visualize(VisualizationContext context, float partialTick) {
        return new AshesVisual(context, this, partialTick, FALLING, SETTLED);
    }
}
