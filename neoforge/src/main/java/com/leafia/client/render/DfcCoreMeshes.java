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
import com.hbm.client.render.flywheel.*;
import com.hbm.render.loader.HFRWavefrontObject;
import dev.engine_room.flywheel.api.material.*;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.*;
import dev.engine_room.flywheel.lib.model.SimpleModel;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public final class DfcCoreMeshes {
    public static final Identifier WHITE = Identifier.parse("leafia:textures/solid_emissive.png"),
            NOISE = Identifier.parse("leafia:textures/models/leafia/null-noisemap.png");
    public static final RendererReloadCache<String, HFRWavefrontObject> MESHES =
            new RendererReloadCache<>(
                    name ->
                            Meshes.load(
                                    Identifier.parse(
                                            switch (name) {
                                                case "sphere_uv", "sphere_ruv" ->
                                                        "hbm:models/" + name + ".obj";
                                                case "instability_ring" ->
                                                        "leafia:models/leafia/ecr_instability_ring.obj";
                                                default ->
                                                        "leafia:models/leafia/deformed_sphere/"
                                                                + name
                                                                + ".obj";
                                            })));

    private record Key(String mesh, String part, DfcCoreSnapshot.Material material) {}

    private static final RendererReloadCache<Key, Model> MODELS =
            new RendererReloadCache<>(
                    key -> {
                        var mesh = MESHES.get(key.mesh());
                        var material =
                                material(
                                        WHITE,
                                        key.material() != DfcCoreSnapshot.Material.OPAQUE_CULL,
                                        key.material() != DfcCoreSnapshot.Material.ADDITIVE);
                        var builder = new ArrayList<Model.ConfiguredMesh>();
                        for (var group : mesh.groups)
                            if (key.part() == null || group.name.equals(key.part()))
                                builder.add(
                                        new Model.ConfiguredMesh(
                                                material,
                                                PackedQuadMesh.of(group, mesh.smoothing())));
                        return new SimpleModel(builder);
                    });
    private static final RendererReloadCache<String, Model> EFFECTS =
            new RendererReloadCache<>(
                    key ->
                            new SingleMeshModel(
                                    key.equals("flare") ? flareMesh() : tubeMesh(),
                                    material(
                                            key.equals("flare") ? WHITE : NOISE,
                                            true,
                                            key.equals("flare"))));

    private DfcCoreMeshes() {}

    public static Model model(DfcCoreSnapshot.Draw draw) {
        return MODELS.get(new Key(draw.mesh(), draw.part(), draw.material()));
    }

    public static Model flare() {
        return EFFECTS.get("flare");
    }

    public static Model tube() {
        return EFFECTS.get("tube");
    }

    static Material material(Identifier texture, boolean additive, boolean cull) {
        return SimpleMaterial.builder()
                .texture(texture)
                .mipmap(false)
                .cutout(CutoutShaders.OFF)
                .light(LightShaders.NONE)
                .useLight(false)
                .useOverlay(false)
                .ambientOcclusion(false)
                .cardinalLightingMode(CardinalLightingMode.OFF)
                .backfaceCulling(cull)
                .transparency(
                        additive ? Transparency.ORDER_INDEPENDENT_ADDITIVE : Transparency.OPAQUE)
                .writeMask(additive ? WriteMask.COLOR : WriteMask.COLOR_DEPTH)
                .fog(EffectVisuals.FADE)
                .build();
    }

    private static PackedQuadMesh flareMesh() {
        float[] source = DfcFlareGeometry.VERTICES, data = new float[source.length * 2];
        int[] colors = new int[source.length / 4];
        for (int i = 0; i < colors.length; i++) {
            int at = i * 8;
            data[at] = source[i * 4];
            data[at + 1] = source[i * 4 + 1];
            data[at + 2] = source[i * 4 + 2];
            data[at + 3] = source[i * 4 + 3];
            data[at + 6] = 1;
            colors[i] = source[i * 4 + 3] == 0 ? -1 : 0x00FFFFFF;
        }
        return PackedQuadMesh.of(data, colors, null);
    }

    private static PackedQuadMesh tubeMesh() {
        float[] data = new float[6 * 8 * 4 * 8];
        int[] colors = new int[6 * 8 * 4];
        int at = 0, v = 0;
        for (int segment = 0; segment < 6; segment++)
            for (int radial = 0; radial < 8; radial++)
                for (int corner = 0; corner < 4; corner++) {
                    boolean far = corner < 2;
                    int edge = corner == 1 || corner == 2 ? radial + 1 : radial;
                    float ratio = (segment + (far ? 1 : 0)) / 6F;
                    double angle = edge / (double) 8 * Math.PI * 2;
                    data[at++] = (float) -Math.sin(angle);
                    data[at++] = (float) Math.cos(angle);
                    data[at++] = ratio;
                    data[at++] = corner == 1 || corner == 2 ? 1 : 0;
                    data[at++] = far ? 1 : 0;
                    data[at++] = 0;
                    data[at++] = 1;
                    data[at++] = 0;
                    colors[v++] = ARGB.colorFromFloat(ratio, .173F, .549F, .788F);
                }
        return PackedQuadMesh.of(data, colors, null);
    }
}
