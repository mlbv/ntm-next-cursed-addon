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
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.PosedInstance;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class SPKBeamVisual {
    private static final RendererReloadCache<String, Model> MODELS =
            new RendererReloadCache<>(
                    key -> {
                        float[] quad = {
                            0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 1, 0, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 1,
                            0, 1, 0, 0, 1, 0, 0, 1
                        };
                        var material =
                                SimpleMaterial.builder()
                                        .texture(RenderTextures.WHITE)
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
                        return MeshPart.create(PackedQuadMesh.of(quad, null, null), material)
                                .model();
                    });
    private final VisualizationContext context;
    private final List<PosedInstance> quads = new ArrayList<>();
    private final SPKBeamPath path = new SPKBeamPath();
    private final Matrix4f oriented = new Matrix4f();
    private final Matrix4f shape = new Matrix4f();
    private final Matrix4f pose = new Matrix4f();
    private final Matrix4f previousBase = new Matrix4f();
    private final Matrix3f normal = new Matrix3f();
    private final Vector3f axis = new Vector3f();
    private final Vector3f extent = new Vector3f();
    private final Vector3f cross = new Vector3f();
    private Direction previousDirection;
    private boolean visible;

    public SPKBeamVisual(VisualizationContext context) {
        this.context = context;
    }

    public void update(Matrix4fc base, Direction direction, double length, int segments, int seed) {
        update(base, direction, length, segments, seed, true);
    }

    public void update(
            Matrix4fc base,
            Direction direction,
            double length,
            int segments,
            int seed,
            boolean improved) {
        boolean changed = path.update(length, segments, seed, improved);
        if (visible && !changed && previousDirection == direction && previousBase.equals(base))
            return;
        previousDirection = direction;
        previousBase.set(base);
        visible = true;
        float yaw = (float) Math.atan2(direction.getStepX(), direction.getStepZ());
        float pitch =
                (float)
                        Math.atan2(
                                direction.getStepY(),
                                Math.sqrt(
                                        direction.getStepX() * direction.getStepX()
                                                + direction.getStepZ() * direction.getStepZ()));
        oriented.set(base)
                .rotateY((float) Math.PI)
                .rotateY(yaw)
                .rotateX(pitch - (float) Math.PI / 2);
        int index = 0;
        for (int point = 1; point < path.count; point++)
            for (int layer = 1; layer <= 2; layer++) {
                float radius = (.666F / 16F) / 2 * layer;
                int color = layer == 1 ? 0xFF9A9A9A : 0xFF64001E;
                float ax = (float) path.x[point - 1],
                        ay = (float) path.y[point - 1],
                        az = (float) path.z[point - 1];
                float bx = (float) path.x[point],
                        by = (float) path.y[point],
                        bz = (float) path.z[point];
                index =
                        quad(
                                index,
                                color,
                                ax + radius,
                                ay,
                                az + radius,
                                ax + radius,
                                ay,
                                az - radius,
                                bx + radius,
                                by,
                                bz + radius);
                index =
                        quad(
                                index,
                                color,
                                ax - radius,
                                ay,
                                az + radius,
                                ax - radius,
                                ay,
                                az - radius,
                                bx - radius,
                                by,
                                bz + radius);
                index =
                        quad(
                                index,
                                color,
                                ax + radius,
                                ay,
                                az + radius,
                                ax - radius,
                                ay,
                                az + radius,
                                bx + radius,
                                by,
                                bz + radius);
                index =
                        quad(
                                index,
                                color,
                                ax + radius,
                                ay,
                                az - radius,
                                ax - radius,
                                ay,
                                az - radius,
                                bx + radius,
                                by,
                                bz - radius);
            }
        for (int unused = index; unused < quads.size(); unused++)
            quads.get(unused).setVisible(false);
    }

    private int quad(
            int index,
            int color,
            float ax,
            float ay,
            float az,
            float bx,
            float by,
            float bz,
            float dx,
            float dy,
            float dz) {
        PosedInstance instance;
        if (index == quads.size()) {
            instance =
                    context.instancerProvider()
                            .instancer(InstanceTypes.POSED, MODELS.get("spk"))
                            .createInstance();
            quads.add(instance);
        } else instance = quads.get(index);
        axis.set(bx - ax, by - ay, bz - az);
        extent.set(dx - ax, dy - ay, dz - az);
        cross.set(axis).cross(extent).normalize();
        shape.identity()
                .m00(axis.x)
                .m01(axis.y)
                .m02(axis.z)
                .m10(extent.x)
                .m11(extent.y)
                .m12(extent.z)
                .m20(cross.x)
                .m21(cross.y)
                .m22(cross.z)
                .m30(ax)
                .m31(ay)
                .m32(az);
        pose.set(oriented).mul(shape);
        instance.setVisible(true);
        instance.setTransform(pose, normal).colorArgb(color).light(0).setChanged();
        return index + 1;
    }

    public void hide() {
        visible = false;
        for (PosedInstance instance : quads) instance.setVisible(false);
    }

    public void delete() {
        for (PosedInstance instance : quads) instance.delete();
        quads.clear();
    }
}
