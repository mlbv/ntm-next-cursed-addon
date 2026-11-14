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

import com.hbm.client.particle.InstanceParticle;
import com.leafia.client.render.RBMKSmokeRenderers;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Vec3i;

public final class RBMKSmokeVisual implements EffectVisual<RBMKSmokeParticle>, SimpleDynamicVisual {
    private final RBMKSmokeParticle particle;
    private final InstanceParticle[] quads = new InstanceParticle[6];
    private final Vec3i origin;

    public RBMKSmokeVisual(
            VisualizationContext context, RBMKSmokeParticle particle, float partial) {
        this.particle = particle;
        origin = context.renderOrigin();
        var instances =
                context.instancerProvider()
                        .instancer(InstanceParticle.TYPE, RBMKSmokeRenderers.model());
        for (int quad = 0; quad < 6; quad++) {
            quads[quad] = instances.createInstance();
            quads[quad].uvRegion(0, 0, 1, 1);
        }
        write(partial);
    }

    private void write(float partial) {
        for (int quad = 0; quad < 6; quad++) {
            var instance = quads[quad];
            instance.setVisible(particle.isAlive());
            if (!particle.isAlive()) continue;
            float
                    x =
                            (float)
                                    (particle.interpX(partial)
                                            - origin.getX()
                                            + particle.offset(quad, 0)),
                    y =
                            (float)
                                    (particle.interpY(partial)
                                            - origin.getY()
                                            + particle.offset(quad, 1)),
                    z =
                            (float)
                                    (particle.interpZ(partial)
                                            - origin.getZ()
                                            + particle.offset(quad, 2));
            instance.position(x, y, z);
            instance.previousPosition(x, y, z);
            instance.size(2 * particle.halfSize());
            instance.animation(0, 0, 0, 1);
            instance.colorArgb(particle.color(quad));
            instance.light(particle.light(partial)).setChanged();
        }
    }

    @Override
    public void beginFrame(DynamicVisual.Context context) {
        write(context.partialTick());
    }

    @Override
    public void update(float partial) {}

    @Override
    public void delete() {
        for (var instance : quads) instance.delete();
    }
}
