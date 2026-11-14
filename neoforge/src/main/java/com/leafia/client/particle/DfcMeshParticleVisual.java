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
import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.render.DfcComponentSnapshot;
import com.leafia.client.render.DfcCoreEffectInstance;
import com.leafia.client.render.DfcCoreMeshes;
import com.leafia.client.render.DfcCoreSnapshot;
import com.leafia.client.render.DfcFloatColorInstance;
import dev.engine_room.flywheel.api.visual.*;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.*;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import java.util.*;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

final class DfcMeshParticleVisual implements EffectVisual<DfcMeshParticle>, SimpleDynamicVisual {
    private final DfcMeshParticle particle;
    private final Vec3 origin;
    private final DfcFloatColorInstance sphere;
    private DfcCoreEffectInstance flare;
    private final List<DfcBeamVisual> beams = new ArrayList<>();

    DfcMeshParticleVisual(VisualizationContext context, DfcMeshParticle particle, float partial) {
        this.particle = particle;
        origin = Vec3.atLowerCornerOf(context.renderOrigin());
        if (particle.kind == DfcMeshParticle.Kind.SHOCK) {
            sphere = null;
            for (int i = 1; i < particle.points.size(); i++)
                beams.add(new DfcBeamVisual(context, 2));
        } else if (particle.kind == DfcMeshParticle.Kind.FLASH) {
            sphere = null;
            flare =
                    context.instancerProvider()
                            .instancer(DfcCoreEffectInstance.FLARE, DfcCoreMeshes.flare())
                            .createInstance();
        } else {
            var draw =
                    new DfcCoreSnapshot.Draw(
                            "sphere_ruv",
                            null,
                            new Matrix4f(),
                            -1,
                            DfcCoreSnapshot.Material.ADDITIVE);
            sphere =
                    context.instancerProvider()
                            .instancer(DfcFloatColorInstance.TYPE, DfcCoreMeshes.model(draw))
                            .createInstance();
        }
        updatePose(partial);
    }

    private void updatePose(float partial) {
        if (flare != null) {
            flare.setVisible(particle.isAlive());
            if (particle.isAlive())
                flare.updatePose(particle.pose(partial, origin), -1, 0, 0, 0, 0);
        } else if (sphere != null) {
            sphere.setVisible(particle.isAlive());
            if (particle.isAlive())
                sphere.updatePose(
                        particle.pose(partial, origin),
                        ARGB.redFloat(particle.color),
                        ARGB.greenFloat(particle.color),
                        ARGB.blueFloat(particle.color),
                        particle.opacity());
        } else {
            var snapshots = new ArrayList<DfcComponentSnapshot.Beam>();
            if (particle.isAlive() && particle.shockVisible())
                DfcClientEffects.shockBeams(snapshots, particle.points, origin);
            int index = 0;
            for (var beam : snapshots)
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
            for (int i = index; i < beams.size(); i++) beams.get(i).hide();
        }
    }

    @Override
    public void beginFrame(DynamicVisual.Context context) {
        updatePose(context.partialTick());
    }

    @Override
    public void update(float partial) {}

    @Override
    public void delete() {
        if (sphere != null) sphere.delete();
        if (flare != null) flare.delete();
        for (var beam : beams) beam.delete();
        beams.clear();
    }
}
