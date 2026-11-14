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

import com.leafia.client.render.CursedParticleRenderers;
import dev.engine_room.flywheel.api.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.ParticleTypes;

public final class FireLavaKParticle extends CursedLavaParticle {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:fire_lava_k", "LFK");

    public FireLavaKParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, ParticleTypes.CLOUD);
    }

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    protected Model retainedModel() {
        return CursedParticleRenderers.fireLavaModel();
    }
}
