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
import com.hbm.render.loader.HFRWavefrontObject;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.Materials;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class CoolantHeatexMeshes {
    public static final Identifier MESH = Identifier.parse("hbm:models/machines/condenser.obj");
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/models/leafia/lftr/condenser.png");
    private static volatile Parts parts;

    private CoolantHeatexMeshes() {}

    public record Parts(
            HFRWavefrontObject mesh, int fan1, int fan2, Model fan1Model, Model fan2Model) {}

    public static Parts parts() {
        var loaded = parts;
        if (loaded != null) return loaded;
        var mesh = Meshes.load(MESH);
        if (mesh.groups.length != 3
                || !Set.copyOf(mesh.getGroupNames()).equals(Set.of("Condenser", "Fan1", "Fan2")))
            throw new IllegalStateException(
                    "Unexpected coolant heat exchanger OBJ groups: " + mesh.getGroupNames());
        var material =
                SimpleMaterial.builderOf(Materials.CUTOUT_NO_CULL)
                        .texture(TEXTURE)
                        .mipmap(false)
                        .cutout(CutoutShaders.ONE_TENTH)
                        .light(LightShaders.SMOOTH)
                        .ambientOcclusion(false)
                        .cardinalLightingMode(CardinalLightingMode.CHUNK)
                        .backfaceCulling(false)
                        .build();
        int fan1 = mesh.partId("Fan1"), fan2 = mesh.partId("Fan2");
        loaded =
                new Parts(
                        mesh,
                        fan1,
                        fan2,
                        MeshPart.obj(mesh.groups[fan1], mesh.smoothing(), material).model(),
                        MeshPart.obj(mesh.groups[fan2], mesh.smoothing(), material).model());
        parts = loaded;
        return loaded;
    }

    public static void reload() {
        parts = null;
    }

    public static float yaw(Direction facing) {
        return switch (facing) {
            case NORTH -> 90;
            case WEST -> 180;
            case SOUTH -> 270;
            case EAST -> 0;
            default -> throw new IllegalArgumentException("Vertical coolant heat exchanger facing");
        };
    }

    public static Matrix4f base(Direction facing) {
        return new Matrix4f().translation(.5F, 0, .5F).rotateY((float) Math.toRadians(yaw(facing)));
    }

    public static Matrix4f fan(Matrix4f pose, float rotation) {
        return pose.translate(0, 1.5F, 0)
                .rotateX((float) Math.toRadians(rotation))
                .translate(0, -1.5F, 0);
    }
}
