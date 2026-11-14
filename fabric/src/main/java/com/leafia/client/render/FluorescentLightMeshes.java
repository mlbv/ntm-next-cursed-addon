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
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class FluorescentLightMeshes {
    public static final Identifier MESH = Identifier.parse("leafia:models/leafia/light.obj");
    public static final Identifier TEXTURE = Identifier.parse("leafia:textures/solid_emissive.png");
    public static final float BASE_TINT = .35F;
    private static volatile Parts parts;

    public record Parts(
            HFRWavefrontObject mesh, int base, int bulb, Model baseModel, Model bulbModel) {}

    private FluorescentLightMeshes() {}

    public static Parts parts() {
        var loaded = parts;
        if (loaded != null) return loaded;
        var mesh = Meshes.load(MESH);
        if (mesh.groups.length != 2
                || !Set.copyOf(mesh.getGroupNames()).equals(Set.of("Base", "Bulb")))
            throw new IllegalStateException(
                    "Unexpected fluorescent light OBJ groups " + mesh.getGroupNames());
        int base = mesh.partId("Base"), bulb = mesh.partId("Bulb");
        var material =
                SimpleMaterial.builderOf(MeshPart.litCutout(TEXTURE))
                        .backfaceCulling(false)
                        .build();
        loaded =
                new Parts(
                        mesh,
                        base,
                        bulb,
                        MeshPart.obj(mesh.groups[base], true, material).model(),
                        MeshPart.obj(mesh.groups[bulb], true, material).model());
        parts = loaded;
        return loaded;
    }

    public static Matrix4f pose(Direction facing) {
        float yaw =
                switch (facing) {
                    case NORTH -> 180;
                    case SOUTH -> 0;
                    case WEST -> 270;
                    case EAST -> 90;
                    default -> throw new IllegalArgumentException("Vertical fluorescent fixture");
                };
        return new Matrix4f().translation(.5F, .99F, .5F).rotateY((float) Math.toRadians(yaw));
    }

    public static void reload() {
        parts = null;
    }
}
