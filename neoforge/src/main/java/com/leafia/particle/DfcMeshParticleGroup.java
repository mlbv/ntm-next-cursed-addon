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

import com.leafia.client.particle.DfcMeshParticle;
import com.leafia.client.render.DfcBeamDraw;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.render.DfcComponentSnapshot;
import com.leafia.client.render.DfcCoreGeometry;
import com.leafia.client.render.DfcCoreMeshes;
import com.leafia.client.render.DfcCoreSnapshot;
import com.leafia.client.render.DfcRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.*;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;

public final class DfcMeshParticleGroup extends ParticleGroup<Particle> {
    public DfcMeshParticleGroup(ParticleEngine engine) {
        super(engine);
    }

    private record Orb(Matrix4f pose, int color, boolean flash, float alpha) {}

    @Override
    public ParticleGroupRenderState extractRenderState(
            Frustum frustum, Camera camera, float partial) {
        var orbs = new ArrayList<Orb>();
        var beams = new ArrayList<DfcComponentSnapshot.Beam>();
        for (var raw : particles) {
            var particle = (DfcMeshParticle) raw;
            if (particle.ownsVisual()) continue;
            if (particle.kind == DfcMeshParticle.Kind.SHOCK) {
                if (particle.shockVisible())
                    DfcClientEffects.shockBeams(beams, particle.points, camera.position());
            } else
                orbs.add(
                        new Orb(
                                particle.pose(partial, camera.position()),
                                particle.tint(),
                                particle.kind == DfcMeshParticle.Kind.FLASH,
                                particle.opacity()));
        }
        return new State(List.copyOf(orbs), List.copyOf(beams));
    }

    private record State(List<Orb> orbs, List<DfcComponentSnapshot.Beam> beams)
            implements ParticleGroupRenderState {
        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState camera) {
            var poses = new PoseStack();
            var mesh = DfcCoreMeshes.MESHES.get("sphere_ruv");
            for (var orb : orbs) {
                poses.pushPose();
                poses.mulPose(orb.pose());
                if (orb.flash())
                    collector.submitCustomGeometry(
                            poses,
                            DfcRenderTypes.coreAdditiveCull(DfcCoreMeshes.WHITE),
                            (pose, buffer) -> DfcCoreGeometry.flare(pose, buffer, -1));
                else
                    collector.submitCustomGeometry(
                            poses,
                            DfcRenderTypes.coreTint(
                                    DfcCoreSnapshot.Material.ADDITIVE,
                                    DfcCoreMeshes.WHITE,
                                    ARGB.redFloat(orb.color()),
                                    ARGB.greenFloat(orb.color()),
                                    ARGB.blueFloat(orb.color()),
                                    orb.alpha()),
                            (pose, buffer) ->
                                    mesh.render(pose, buffer, LightCoordsUtil.FULL_BRIGHT, -1));
                poses.popPose();
            }
            DfcBeamDraw.submit(beams, poses, collector);
        }
    }
}
