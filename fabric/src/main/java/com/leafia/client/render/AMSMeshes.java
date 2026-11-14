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

import com.hbm.client.model.Meshes;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.main.ResourceManager;
import com.hbm.render.loader.GroupObject;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.Vertices;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.resources.Identifier;

public final class AMSMeshes {
    public static final Identifier WHITE = Identifier.parse("leafia:textures/solid_emissive.png");
    private static final Identifier INWARD = Identifier.parse("leafia:models/ams/sphere_iuv.obj");
    private static final RendererReloadCache<Identifier, HFRWavefrontObject> OUTER =
            new RendererReloadCache<>(Meshes::load);
    public static final int ORANGE = 0xFFFF7F00, YELLOW = 0xFFFFFF00, CYAN = 0xFF3B8282;
    private static final float[] EMITTER = {
        1, 1, 1, 1, 1, -1, 1, 0, -1, 1, 0, 1, -1, 1, 1, -1, 1, -1, -1, 0, -1, -1, 0, 1, 1, 1, 1, -1,
        1, 1, -1, 0, 1, 1, 0, 1, 1, 1, -1, -1, 1, -1, -1, 0, -1, 1, 0, -1
    };
    private static final float[] STABILIZER = {
        1, -1, -1, 1, -1, 1, 0, -1, 1, 0, -1, -1, 1, 1, 1, 1, 1, -1, 0, 1, -1, 0, 1, 1, 1, -1, -1,
        1, 1, -1, 0, 1, -1, 0, -1, -1, 1, -1, 1, 1, 1, 1, 0, 1, 1, 0, -1, 1
    };
    private static final RendererReloadCache<Integer, Model> MODELS =
            new RendererReloadCache<>(
                    kind -> {
                        boolean opaque = kind == 0 || kind == 5, cull = kind < 2 || kind == 5;
                        var material =
                                SimpleMaterial.builder()
                                        .texture(WHITE)
                                        .mipmap(false)
                                        .cutout(CutoutShaders.OFF)
                                        .light(LightShaders.SMOOTH)
                                        .useLight(false)
                                        .useOverlay(false)
                                        .ambientOcclusion(false)
                                        .cardinalLightingMode(CardinalLightingMode.OFF)
                                        .backfaceCulling(cull)
                                        .transparency(
                                                opaque
                                                        ? Transparency.OPAQUE
                                                        : Transparency.ORDER_INDEPENDENT_ADDITIVE)
                                        .writeMask(opaque ? WriteMask.COLOR_DEPTH : WriteMask.COLOR)
                                        .build();
                        if (kind < 2 || kind == 5) {
                            var mesh = kind == 0 ? outerSource() : ResourceManager.sphere_ruv;
                            return MeshPart.obj(mesh.groups[0], mesh.smoothing(), material).model();
                        }
                        var group = beam(kind == 4);
                        int color = kind == 2 ? ORANGE : kind == 3 ? YELLOW : CYAN;
                        var tint = new int[16];
                        for (int index = 0; index < tint.length; index++)
                            tint[index] =
                                    kind == 4 && group.quads(true)[index * 8] > 0
                                            ? color & 0xFFFFFF
                                            : color;
                        return new SingleMeshModel(
                                PackedQuadMesh.of(group.quads(true), tint, null), material);
                    });

    private AMSMeshes() {}

    public static HFRWavefrontObject outerSource() {
        return OUTER.get(INWARD);
    }

    public static Model sphere(int index) {
        return MODELS.get(index == 0 ? 0 : index == 1 ? 5 : 1);
    }

    public static Model emitter(boolean straight) {
        return MODELS.get(straight ? 3 : 2);
    }

    public static Model stabilizer() {
        return MODELS.get(4);
    }

    private static GroupObject beam(boolean horizontal) {
        float[] source = horizontal ? STABILIZER : EMITTER;
        var data = new float[16 * 5];
        for (int index = 0; index < 16; index++) {
            System.arraycopy(source, index * 3, data, index * 5, 3);
        }
        return GroupObject.ofPosUv("AMS beam", data);
    }

    public static void emitBeam(
            PoseStack.Pose pose, VertexConsumer buffer, boolean horizontal, int color) {
        var source = horizontal ? STABILIZER : EMITTER;
        for (int index = 0; index < 16; index++) {
            int at = index * 3;
            int tint = horizontal && source[at] > 0 ? color & 0xFFFFFF : color;
            Vertices.emit(
                    buffer,
                    pose,
                    source[at],
                    source[at + 1],
                    source[at + 2],
                    tint,
                    0,
                    0,
                    0,
                    0,
                    1,
                    0);
        }
    }
}
