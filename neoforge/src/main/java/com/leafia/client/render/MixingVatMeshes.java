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
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.Materials;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class MixingVatMeshes {
    public static final Identifier MESH =
            Identifier.parse("leafia:models/processing/mixingvat/vat.obj");
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/fluids/ff/ngf_vat/vat.png");
    public static final Identifier BLADE =
            Identifier.parse("leafia:textures/_integrated/fluids/ff/ngf_vat/blade.png");
    public static final Identifier FLUID =
            Identifier.parse("leafia:textures/_integrated/fluids/ff/ngf_vat/fluid.png");
    private static volatile Parts parts;

    private MixingVatMeshes() {}

    public record Parts(
            HFRWavefrontObject flat,
            int spinner,
            int fluid,
            Model spinnerModel,
            Model fluidModel) {}

    public static Parts parts() {
        var loaded = parts;
        if (loaded != null) return loaded;
        var raw = Meshes.load(MESH);
        requireGroups(raw);
        var flat = Meshes.flatShaded(raw);
        int spinner = flat.partId("Spinner"), fluid = flat.partId("Fluid");
        var fluidMaterial =
                SimpleMaterial.builderOf(Materials.TRANSLUCENT)
                        .texture(FLUID)
                        .mipmap(false)
                        .cutout(CutoutShaders.OFF)
                        .light(LightShaders.SMOOTH)
                        .ambientOcclusion(false)
                        .cardinalLightingMode(CardinalLightingMode.CHUNK)
                        .transparency(Transparency.ORDER_INDEPENDENT)
                        .writeMask(WriteMask.COLOR)
                        .backfaceCulling(true)
                        .build();
        loaded =
                new Parts(
                        flat,
                        spinner,
                        fluid,
                        MeshPart.obj(flat.groups[spinner], true, MeshPart.litCutout(BLADE)).model(),
                        MeshPart.obj(flat.groups[fluid], true, fluidMaterial).model());
        parts = loaded;
        return loaded;
    }

    static void requireGroups(HFRWavefrontObject mesh) {
        if (mesh.groups.length != 4
                || !Set.copyOf(mesh.getGroupNames())
                        .equals(Set.of("Body", "Frame", "Spinner", "Fluid")))
            throw new IllegalStateException(
                    "Unexpected mixing-vat OBJ groups: " + mesh.getGroupNames());
    }

    public static void reload() {
        parts = null;
    }

    public static float yaw(Direction facing) {
        return switch (facing) {
            case NORTH -> 180;
            case WEST -> 270;
            case SOUTH -> 0;
            case EAST -> 90;
            default -> throw new IllegalArgumentException("Vertical mixing-vat facing");
        };
    }

    public static Matrix4f base(Direction facing) {
        return new Matrix4f()
                .translation(.5F, 0, .5F)
                .rotateY((float) Math.toRadians(yaw(facing)))
                .translate(.5F, 0, -1);
    }

    public static Matrix4f spinner(Matrix4f pose, float rotation) {
        return pose.translate(0, 0, -.5F)
                .rotateY((float) Math.toRadians(-rotation))
                .translate(0, 0, .5F);
    }

    public static Matrix4f fluid(Matrix4f pose, float level) {
        return pose.translate(0, 1.12171F * (1 - level), 0).scale(1, level, 1);
    }
}
