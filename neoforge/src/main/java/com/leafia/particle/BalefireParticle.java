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

import com.leafia.client.particle.CursedQuadParticle;
import com.leafia.client.render.CursedParticleRenderers;
import dev.engine_room.flywheel.api.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;

public final class BalefireParticle extends CursedQuadParticle {
    public static final ParticleRenderType GROUP = new ParticleRenderType("leafia:balefire", "LBF");

    public BalefireParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        float initialScale = (random.nextFloat() * .5F + .5F) * 2;
        setPos(
                x + (random.nextFloat() - random.nextFloat()) * .05F,
                y + (random.nextFloat() - random.nextFloat()) * .05F,
                z + (random.nextFloat() - random.nextFloat()) * .05F);
        scale = initialScale * .08F;
        lifetime = (int) (8D / (random.nextDouble() * .8D + .2D)) + 4;
        hasPhysics = false;
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    protected Model retainedModel() {
        return CursedParticleRenderers.balefireModel();
    }
}
