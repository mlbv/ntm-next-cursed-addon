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
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.util.Vertices;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.apr.APRComponentBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.Materials;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public final class APRMeshes {
    public static final Identifier MODEL =
            Identifier.parse("leafia:models/apr/apr_core_better.obj");
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/machines/reactors/apr/apr_core.png");
    private static final byte[] CORNERS = {
        7, 3, 1, 5, 6, 7, 5, 4, 2, 6, 4, 0, 3, 2, 0, 1, 6, 2, 3, 7, 0, 4, 5, 1
    };
    private static final RendererReloadCache<Identifier, Parts> PARTS =
            new RendererReloadCache<>(
                    id -> {
                        var model = Meshes.load(id);
                        if (model.groups.length != 2
                                || !Set.copyOf(model.getGroupNames())
                                        .equals(Set.of("Core", "Funnel")))
                            throw new IllegalStateException(
                                    "Unexpected APR mesh groups: " + model.getGroupNames());
                        return new Parts(model, model.partId("Core"), model.partId("Funnel"));
                    });
    private static final RendererReloadCache<Identifier, MeshPart> FUNNEL =
            new RendererReloadCache<>(
                    id -> {
                        var parts = parts();
                        return MeshPart.obj(
                                parts.model().groups[parts.funnel()],
                                true,
                                MeshPart.litCutout(TEXTURE));
                    });
    private static final RendererReloadCache<Integer, Model> PREVIEW =
            new RendererReloadCache<>(
                    role -> {
                        var material =
                                SimpleMaterial.builderOf(Materials.TRANSLUCENT)
                                        .texture(previewTexture(role))
                                        .mipmap(false)
                                        .cutout(CutoutShaders.OFF)
                                        .light(LightShaders.SMOOTH)
                                        .useLight(false)
                                        .useOverlay(false)
                                        .ambientOcclusion(false)
                                        .cardinalLightingMode(CardinalLightingMode.OFF)
                                        .transparency(Transparency.ORDER_INDEPENDENT)
                                        .writeMask(WriteMask.COLOR)
                                        .backfaceCulling(true)
                                        .build();
                        var mesh = PackedQuadMesh.builder(6);
                        for (int vertex = 0; vertex < CORNERS.length; vertex++)
                            mesh.vertex(
                                    coordinate(CORNERS[vertex], 4),
                                    coordinate(CORNERS[vertex], 2),
                                    coordinate(CORNERS[vertex], 1),
                                    u(vertex),
                                    v(vertex),
                                    -1);
                        return new SingleMeshModel(mesh.build(), material);
                    });

    private APRMeshes() {}

    public record Parts(HFRWavefrontObject model, int core, int funnel) {}

    public static Parts parts() {
        return PARTS.get(MODEL);
    }

    public static MeshPart funnel() {
        return FUNNEL.get(MODEL);
    }

    public static Model preview(int role) {
        return PREVIEW.get(role);
    }

    public static Identifier previewTexture(int role) {
        if (role == 9) return Identifier.parse("leafia:textures/block/apr/apr_outlet.png");
        String sprite = CursedBlocks.sprite(APRComponentBlock.Type.values()[role]);
        if (role == 1 || role == 2 || role == 7) sprite += "_plain";
        var id = Identifier.parse(sprite);
        return id.withPath("textures/" + id.getPath() + ".png");
    }

    private static float coordinate(int corner, int axis) {
        return (corner & axis) == 0 ? 11F / 32F : 21F / 32F;
    }

    private static float u(int vertex) {
        return (vertex & 3) == 0 || (vertex & 3) == 3 ? 1 : 0;
    }

    private static float v(int vertex) {
        return (vertex & 3) < 2 ? 0 : 1;
    }

    public static void previewCube(PoseStack.Pose pose, VertexConsumer buffer, BlockPos offset) {
        for (int vertex = 0; vertex < CORNERS.length; vertex++)
            Vertices.emit(
                    buffer,
                    pose,
                    offset.getX() + coordinate(CORNERS[vertex], 4),
                    offset.getY() + coordinate(CORNERS[vertex], 2),
                    offset.getZ() + coordinate(CORNERS[vertex], 1),
                    -1,
                    u(vertex),
                    v(vertex),
                    0,
                    0,
                    1,
                    0);
    }

    public static long[][] previewCells(APRCoreBlockEntity core) {
        var groups = new LongArrayList[10];
        for (int role = 0; role < groups.length; role++) groups[role] = new LongArrayList();
        for (var entry : core.requiredCells().long2ByteEntrySet())
            if (entry.getByteValue() != 8) groups[entry.getByteValue()].add(entry.getLongKey());
        var result = new long[10][];
        for (int role = 0; role < result.length; role++) result[role] = groups[role].toLongArray();
        return result;
    }

    public static AABB bounds(APRCoreBlockEntity core) {
        var position = core.getBlockPos();
        int count = core.chamberCount(), radius = count == 0 ? 3 : core.radius(count - 1) + 1;
        return new AABB(
                position.getX() - radius,
                position.getY() - 5,
                position.getZ() - radius,
                position.getX() + radius + 1,
                position.getY() + 3,
                position.getZ() + radius + 1);
    }
}
