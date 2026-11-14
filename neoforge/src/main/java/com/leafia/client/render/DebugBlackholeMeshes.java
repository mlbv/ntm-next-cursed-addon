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
import com.hbm.client.render.flywheel.EffectVisuals;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.GameTime;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.Set;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class DebugBlackholeMeshes {
    private static final Identifier WHITE = Identifier.parse("leafia:textures/solid_emissive.png");
    private static final Identifier INNER =
            Identifier.parse("leafia:textures/_integrated/miscellaneous/blackhole/disk_01.png");
    private static final Identifier OUTER =
            Identifier.parse("leafia:textures/_integrated/miscellaneous/blackhole/disk_02.png");
    private static final RendererReloadCache<Boolean, Parts> CACHE =
            new RendererReloadCache<>(ignored -> load());

    public record Parts(
            HFRWavefrontObject mesh,
            int lens,
            int inner,
            int outer,
            Model lensModel,
            Model innerModel,
            Model outerModel,
            Model beamModel,
            float[] beamVertices,
            int[] beamColors,
            RenderType lensType,
            RenderType innerType,
            RenderType outerType,
            RenderType beamType) {}

    private DebugBlackholeMeshes() {}

    public static Parts parts() {
        return CACHE.get(true);
    }

    private static Material material(Identifier texture, boolean cull) {
        return SimpleMaterial.builder()
                .texture(texture)
                .mipmap(false)
                .cutout(CutoutShaders.OFF)
                .light(LightShaders.FLAT)
                .useLight(true)
                .useOverlay(false)
                .ambientOcclusion(false)
                .cardinalLightingMode(CardinalLightingMode.ENTITY)
                .backfaceCulling(cull)
                .transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                .writeMask(WriteMask.COLOR)
                .fog(EffectVisuals.FADE)
                .build();
    }

    private static Parts load() {
        var mesh = Meshes.load(Identifier.parse("leafia:models/leafia/debug/blackhole.obj"));
        if (mesh.groups.length != 4
                || !Set.copyOf(mesh.getGroupNames())
                        .equals(Set.of("Core", "Lens", "DiskInner", "DiskOuter")))
            throw new IllegalStateException(
                    "Unexpected debug blackhole OBJ groups " + mesh.getGroupNames());
        int lens = mesh.partId("Lens"),
                inner = mesh.partId("DiskInner"),
                outer = mesh.partId("DiskOuter");
        float[] beamVertices = new float[2 * 8 * 4 * 8];
        int[] beamColors = new int[2 * 8 * 4];
        var beams = beamMesh(beamVertices, beamColors);
        return new Parts(
                mesh,
                lens,
                inner,
                outer,
                MeshPart.obj(mesh.groups[lens], true, material(WHITE, true)).model(),
                MeshPart.obj(mesh.groups[inner], true, material(INNER, true)).model(),
                MeshPart.obj(mesh.groups[outer], true, material(OUTER, false)).model(),
                MeshPart.create(beams, material(WHITE, false)).model(),
                beamVertices,
                beamColors,
                DebugBlackholeRenderTypes.tinted(WHITE, true, 1, .35F, .127F, 1),
                DebugBlackholeRenderTypes.tinted(INNER, true, .75F, .75F, .75F, 1),
                DebugBlackholeRenderTypes.tinted(OUTER, false, .75F, .75F, .75F, 1),
                DebugBlackholeRenderTypes.tinted(WHITE, false, 1, 1, 1, 1));
    }

    private static PackedQuadMesh beamMesh(float[] data, int[] colors) {
        int at = 0, vertex = 0;
        for (int y = -1; y <= 1; y += 2)
            for (int i = 0; i < 8; i++)
                for (int corner = 0; corner < 4; corner++) {
                    int edge = corner == 1 ? i : i + 1;
                    double angle = Math.PI * 2 / 8 * edge;
                    boolean center = corner == 0;
                    data[at++] = center ? 0 : (float) (.4 * Math.cos(angle));
                    data[at++] = center ? 0 : y * 8;
                    data[at++] = center ? 0 : (float) (.4 * Math.sin(angle));
                    data[at++] = 0;
                    data[at++] = 0;
                    data[at++] = 0;
                    data[at++] = 0;
                    data[at++] = 1;
                    colors[vertex++] = center ? 0x59FFFFFF : 0x00FFFFFF;
                }
        return PackedQuadMesh.of(data, colors, null);
    }

    public static float rotation(float speed) {
        double phase = GameTime.now() / 1000D * 360;
        return (float) Mth.positiveModulo(phase, 360 / speed) * speed;
    }

    public static Matrix4f lensPose(int layer) {
        return new Matrix4f()
                .translation(.5F, .5F, .5F)
                .rotateY((float) Math.toRadians(rotation(.75F)))
                .scale(
                        switch (layer) {
                            case 0 -> 1F;
                            case 1 -> .875F;
                            case 2 -> .75F;
                            default ->
                                    throw new IllegalArgumentException(
                                            "Invalid blackhole lens layer " + layer);
                        });
    }

    public static Matrix4f diskPose(boolean outer) {
        return new Matrix4f()
                .translation(.5F, .5F, .5F)
                .rotateY((float) Math.toRadians(rotation(outer ? .25F : .5F)));
    }
}
