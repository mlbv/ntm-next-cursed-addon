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
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class DuctEquipmentMeshes {
    public enum Kind {
        GAUGE,
        VALVE,
        REDSTONE_VALVE
    }

    public static final Identifier PIPE_TEXTURE =
            Identifier.parse("hbm:textures/block/fluid_pipe_silver.png");
    private static final RendererReloadCache<Kind, Parts> PARTS =
            new RendererReloadCache<>(DuctEquipmentMeshes::load);

    public record Parts(
            HFRWavefrontObject mesh,
            int body,
            int pipe,
            int moving,
            Identifier texture,
            Model pipeModel,
            @Nullable Model movingModel) {}

    private DuctEquipmentMeshes() {}

    public static Identifier mesh(Kind kind) {
        return Identifier.parse(
                "leafia:models/leafia/pipes/"
                        + switch (kind) {
                            case GAUGE -> "gauge";
                            case VALVE -> "valve";
                            case REDSTONE_VALVE -> "valve_rs";
                        }
                        + ".obj");
    }

    public static Identifier texture(Kind kind) {
        return Identifier.parse(
                "leafia:textures/models/leafia/pipes/"
                        + (kind == Kind.GAUGE ? "gauge" : "valve")
                        + ".png");
    }

    private static Parts load(Kind kind) {
        var mesh = Meshes.load(mesh(kind));
        String moving = kind == Kind.GAUGE ? "needle" : "valve";
        var expected =
                kind == Kind.REDSTONE_VALVE
                        ? Set.of("pipe", "body")
                        : Set.of("pipe", "body", moving);
        if (mesh.groups.length != expected.size()
                || !Set.copyOf(mesh.getGroupNames()).equals(expected))
            throw new IllegalStateException(
                    "Unexpected fluid equipment mesh groups " + mesh.getGroupNames());
        int pipe = mesh.partId("pipe"),
                part = kind == Kind.REDSTONE_VALVE ? -1 : mesh.partId(moving);
        var texture = texture(kind);
        return new Parts(
                mesh,
                mesh.partId("body"),
                pipe,
                part,
                texture,
                MeshPart.obj(mesh.groups[pipe], true, MeshPart.litCutout(PIPE_TEXTURE)).model(),
                part < 0
                        ? null
                        : MeshPart.obj(mesh.groups[part], true, MeshPart.litCutout(texture))
                                .model());
    }

    public static Parts parts(Kind kind) {
        return PARTS.get(kind);
    }
}
