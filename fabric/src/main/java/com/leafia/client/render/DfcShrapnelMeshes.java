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
import com.leafia.entity.effect.AbsorberShrapnelEntity;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SimpleModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import net.minecraft.resources.Identifier;

public final class DfcShrapnelMeshes {
    static final Identifier TEXTURE =
            Identifier.parse("hbm:textures/block/models/core_receiver.png");
    static final RendererReloadCache<AbsorberShrapnelEntity.Kind, HFRWavefrontObject> MESHES =
            new RendererReloadCache<>(
                    kind ->
                            Meshes.load(
                                    Identifier.parse(
                                            "leafia:models/leafia/dfc_receiver_shrapnels/"
                                                    + switch (kind) {
                                                        case CABLE -> "framecable";
                                                        case CORE -> "core";
                                                        case CORNER -> "framecorner";
                                                        case FRONT -> "framefront";
                                                        case BEAM -> "framebeam";
                                                    }
                                                    + ".obj")));
    public static final RendererReloadCache<AbsorberShrapnelEntity.Kind, Model> MODELS =
            new RendererReloadCache<>(
                    kind -> {
                        var mesh = MESHES.get(kind);
                        var rows = new ArrayList<Model.ConfiguredMesh>();
                        var material =
                                SimpleMaterial.builderOf(MeshPart.litCutout(TEXTURE)).build();
                        for (var group : mesh.groups)
                            rows.add(
                                    new Model.ConfiguredMesh(
                                            material,
                                            kind == AbsorberShrapnelEntity.Kind.CORE
                                                    ? PackedQuadMesh.ofColored(group, true)
                                                    : PackedQuadMesh.of(group, mesh.smoothing())));
                        return new SimpleModel(rows);
                    });

    private DfcShrapnelMeshes() {}
}
