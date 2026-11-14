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

import com.leafia.client.particle.RBMKSmokeParticle;
import com.leafia.client.render.RBMKSmokeRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Vector3f;

public final class RBMKSmokeGroup extends ParticleGroup<RBMKSmokeParticle> {
    public RBMKSmokeGroup(ParticleEngine engine) {
        super(engine);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(
            Frustum frustum, Camera camera, float partial) {
        float[] geometry = new float[particles.size() * 24];
        int[] tint = new int[particles.size() * 12];
        int count = 0;
        var eye = camera.position();
        for (var particle : particles) {
            if (particle.ownsVisual()) continue;
            int light = particle.light(partial);
            for (int quad = 0; quad < 6; quad++) {
                geometry[count * 4] =
                        (float) (particle.interpX(partial) - eye.x + particle.offset(quad, 0));
                geometry[count * 4 + 1] =
                        (float) (particle.interpY(partial) - eye.y + particle.offset(quad, 1));
                geometry[count * 4 + 2] =
                        (float) (particle.interpZ(partial) - eye.z + particle.offset(quad, 2));
                geometry[count * 4 + 3] = particle.halfSize();
                tint[count * 2] = particle.color(quad);
                tint[count * 2 + 1] = light;
                count++;
            }
        }
        return new State(count, geometry, tint);
    }

    private record State(int count, float[] geometry, int[] tint)
            implements ParticleGroupRenderState {
        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState camera) {
            if (count == 0) return;
            var left = camera.orientation.transform(new Vector3f(-1, 0, 0));
            var up = camera.orientation.transform(new Vector3f(0, 1, 0));
            collector.submitCustomGeometry(
                    new PoseStack(),
                    RBMKSmokeRenderers.nativeType(),
                    (pose, vertices) -> {
                        for (int index = 0; index < count; index++) {
                            float x = geometry[index * 4],
                                    y = geometry[index * 4 + 1],
                                    z = geometry[index * 4 + 2],
                                    size = geometry[index * 4 + 3];
                            int color = tint[index * 2], light = tint[index * 2 + 1];
                            corner(vertices, left, up, x, y, z, -size, -size, color, 1, 1, light);
                            corner(vertices, left, up, x, y, z, -size, size, color, 1, 0, light);
                            corner(vertices, left, up, x, y, z, size, size, color, 0, 0, light);
                            corner(vertices, left, up, x, y, z, size, -size, color, 0, 1, light);
                        }
                    });
        }

        private static void corner(
                VertexConsumer vertices,
                Vector3f left,
                Vector3f up,
                float x,
                float y,
                float z,
                float a,
                float b,
                int color,
                float u,
                float v,
                int light) {
            vertices.addVertex(
                    x + left.x * a + up.x * b,
                    y + left.y * a + up.y * b,
                    z + left.z * a + up.z * b,
                    color,
                    u,
                    v,
                    OverlayTexture.NO_OVERLAY,
                    light,
                    0,
                    1,
                    0);
        }
    }
}
