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
import com.hbm.client.render.flywheel.MeshPart;
import dev.engine_room.flywheel.api.material.*;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.*;
import dev.engine_room.flywheel.lib.material.*;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.lang.Math;
import java.util.*;
import java.util.Random;
import org.joml.*;

public final class DfcCoreSparks {
    private static final RendererReloadCache<Integer, Model> MODELS =
            new RendererReloadCache<>(
                    width ->
                            MeshPart.line(
                                    width,
                                    SimpleMaterial.builder()
                                            .texture(RenderTextures.WHITE)
                                            .mipmap(false)
                                            .shaders(StandardMaterialShaders.LINE)
                                            .cutout(CutoutShaders.ONE_TENTH)
                                            .light(LightShaders.NONE)
                                            .useLight(false)
                                            .useOverlay(false)
                                            .ambientOcclusion(false)
                                            .cardinalLightingMode(CardinalLightingMode.OFF)
                                            .backfaceCulling(false)
                                            .transparency(Transparency.OPAQUE)
                                            .writeMask(WriteMask.COLOR_DEPTH)
                                            .depthTest(DepthTest.LEQUAL)
                                            .build()));
    private final VisualizationContext context;
    private final List<TransformedInstance> wide = new ArrayList<>(), thin = new ArrayList<>();
    private final Random random = new Random();
    private final Matrix4f pose = new Matrix4f();
    private final Quaternionf rotation = new Quaternionf();
    private final Vector3f from = new Vector3f(), to = new Vector3f();
    private int used;

    public DfcCoreSparks(VisualizationContext context) {
        this.context = context;
    }

    public void updateParts(Matrix4f base, long millis, boolean visible) {
        used = 0;
        if (visible)
            for (int i = 0; i < 3; i++) {
                walk(base, (int) (millis / 100) + i * 10000, 1.5F);
                walk(base, (int) (millis / 50) + i * 10000, 3);
            }
        for (int i = used; i < wide.size(); i++) {
            wide.get(i).setVisible(false);
            thin.get(i).setVisible(false);
        }
    }

    private void walk(Matrix4f base, int seed, float stepLength) {
        random.setSeed(seed);
        double dx = random.nextDouble() - .5,
                dy = random.nextDouble() - .5,
                dz = random.nextDouble() - .5,
                length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1E-4) dx = dy = dz = 0;
        else {
            dx /= length;
            dy /= length;
            dz /= length;
        }
        double x = 0, y = 0, z = 0;
        for (int i = 0; i < 5 + random.nextInt(10); i++) {
            double px = x, py = y, pz = z;
            float step = stepLength * random.nextFloat();
            x += dx * step;
            y += dy * step;
            z += dz * step;
            line(base, px, py, pz, x, y, z);
        }
    }

    private void line(
            Matrix4f base, double ax, double ay, double az, double bx, double by, double bz) {
        while (wide.size() <= used) {
            wide.add(
                    context.instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, MODELS.get(5))
                            .createInstance());
            thin.add(
                    context.instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, MODELS.get(2))
                            .createInstance());
        }
        base.transformPosition(from.set((float) ax, (float) ay, (float) az));
        base.transformPosition(to.set((float) bx, (float) by, (float) bz));
        float dx = to.x - from.x,
                dy = to.y - from.y,
                dz = to.z - from.z,
                length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length > 0) {
            rotation.rotationTo(0, 1, 0, dx / length, dy / length, dz / length);
            pose.translation(from).rotate(rotation).scale(length);
            wide.get(used).setVisible(true);
            thin.get(used).setVisible(true);
            wide.get(used).setTransform(pose).colorArgb(0xFF00FFFF).setChanged();
            thin.get(used).setTransform(pose).colorArgb(-1).setChanged();
        } else {
            wide.get(used).setVisible(false);
            thin.get(used).setVisible(false);
        }
        used++;
    }

    public void delete() {
        for (var instance : wide) instance.delete();
        for (var instance : thin) instance.delete();
        wide.clear();
        thin.clear();
    }
}
