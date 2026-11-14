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

import com.leafia.client.render.DfcBeamVisual;
import com.leafia.client.render.DfcComponentSnapshot.Beam;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

final class FabricationSparkVisual implements EffectVisual<FabricationSpark>, SimpleDynamicVisual {
    private final FabricationSpark particle;
    private final Vec3 origin;
    private final List<DfcBeamVisual> beams = new ArrayList<>(7);
    private final VisualizationContext context;

    FabricationSparkVisual(VisualizationContext context, FabricationSpark particle, float partial) {
        this.context = context;
        this.particle = particle;
        origin = Vec3.atLowerCornerOf(context.renderOrigin());
        write(partial);
    }

    private void write(float partial) {
        var active = particle.isAlive() ? particle.beams(partial, origin) : List.<Beam>of();
        int index = 0;
        for (var beam : active) {
            if (index == beams.size()) beams.add(new DfcBeamVisual(context, 1));
            beams.get(index++)
                    .update(
                            beam.pose(),
                            beam.direction(),
                            beam.wave(),
                            beam.seed(),
                            beam.segments(),
                            beam.radius(),
                            beam.thickness(),
                            beam.outer(),
                            beam.inner());
        }
        for (int i = index; i < beams.size(); i++) beams.get(i).hide();
    }

    @Override
    public void beginFrame(DynamicVisual.Context context) {
        write(context.partialTick());
    }

    @Override
    public void update(float partial) {}

    @Override
    public void delete() {
        for (var beam : beams) beam.delete();
    }
}
