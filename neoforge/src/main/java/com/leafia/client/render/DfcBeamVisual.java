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

package com.leafia.client.render;

import com.hbm.client.render.RenderTextures;
import com.hbm.client.render.flywheel.EffectVisuals;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class DfcBeamVisual {
    private static final RendererReloadCache<Integer, Model> MODELS =
            new RendererReloadCache<>(DfcBeamVisual::model);
    private final VisualizationContext context;
    private final int layers;
    private final List<DfcBeamSegmentInstance> segments = new ArrayList<>();
    private final DfcBeamPath path = new DfcBeamPath();
    private final Matrix4f pose = new Matrix4f(), previousBase = new Matrix4f();
    private Vec3 previousSkeleton = Vec3.ZERO;
    private int previousOuter, previousInner;
    private float previousThickness;
    private boolean written;

    public DfcBeamVisual(VisualizationContext context, int layers) {
        this.context = context;
        this.layers = layers;
    }

    private static Model model(int layers) {
        float[] data = new float[layers * 16 * 8];
        int at = 0;
        int[] xs = {1, 1, 1, 1, -1, -1, -1, -1, 1, -1, -1, 1, 1, -1, -1, 1},
                ys = {0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 1, 1},
                zs = {1, -1, -1, 1, 1, -1, -1, 1, 1, 1, 1, 1, -1, -1, -1, -1};
        for (int layer = 1; layer <= layers; layer++)
            for (int vertex = 0; vertex < 16; vertex++) {
                data[at++] = (float) xs[vertex] * layer;
                data[at++] = ys[vertex];
                data[at++] = (float) zs[vertex] * layer;
                data[at++] = layers == 1 ? 1 : (float) (layer - 1) / (layers - 1);
                data[at++] = layers;
                data[at++] = 0;
                data[at++] = 1;
                data[at++] = 0;
            }
        var material =
                SimpleMaterial.builder()
                        .texture(RenderTextures.WHITE)
                        .mipmap(false)
                        .cutout(CutoutShaders.OFF)
                        .light(LightShaders.NONE)
                        .useLight(false)
                        .useOverlay(false)
                        .ambientOcclusion(false)
                        .cardinalLightingMode(CardinalLightingMode.OFF)
                        .backfaceCulling(false)
                        .transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                        .writeMask(WriteMask.COLOR)
                        .fog(EffectVisuals.FADE)
                        .build();
        return MeshPart.create(PackedQuadMesh.of(data, null, null), material).model();
    }

    public void update(
            Matrix4fc base,
            Vec3 skeleton,
            DfcBeamPath.Wave wave,
            int seed,
            int count,
            float radius,
            float thickness,
            int outer,
            int inner) {
        if (count <= 0 || skeleton.lengthSqr() == 0) {
            hide();
            return;
        }
        boolean changed = path.update(skeleton.length(), count, seed, radius, wave);
        if (written
                && !changed
                && previousBase.equals(base)
                && previousSkeleton.equals(skeleton)
                && previousOuter == outer
                && previousInner == inner
                && previousThickness == thickness) return;
        written = true;
        previousBase.set(base);
        previousSkeleton = skeleton;
        previousOuter = outer;
        previousInner = inner;
        previousThickness = thickness;
        float yaw = (float) Math.atan2(skeleton.x, skeleton.z),
                horizontal = (float) Math.sqrt(skeleton.x * skeleton.x + skeleton.z * skeleton.z),
                pitch = (float) Math.atan2(skeleton.y, horizontal);
        pose.set(base).rotateY((float) Math.PI + yaw).rotateX(pitch - (float) Math.PI / 2);
        int used = path.count - 1;
        for (int i = 0; i < used; i++) {
            if (i == segments.size())
                segments.add(
                        context.instancerProvider()
                                .instancer(DfcBeamSegmentInstance.TYPE, MODELS.get(layers))
                                .createInstance());
            segments.get(i)
                    .update(
                            pose,
                            path.x[i],
                            path.y[i],
                            path.z[i],
                            path.x[i + 1],
                            path.y[i + 1],
                            path.z[i + 1],
                            thickness,
                            outer,
                            inner);
        }
        for (int i = used; i < segments.size(); i++) segments.get(i).setVisible(false);
    }

    public void hide() {
        written = false;
        for (var instance : segments) instance.setVisible(false);
    }

    public void delete() {
        for (var instance : segments) instance.delete();
        segments.clear();
    }
}
