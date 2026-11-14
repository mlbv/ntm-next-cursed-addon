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
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.client.DfcCloudSnapshot;
import dev.engine_room.flywheel.api.material.*;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.*;
import dev.engine_room.flywheel.lib.model.SimpleModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import net.minecraft.resources.Identifier;

public final class DfcCloudMeshes {
    static final RendererReloadCache<String, HFRWavefrontObject> MESH =
            new RendererReloadCache<>(
                    ignored -> Meshes.load(Identifier.parse("leafia:models/leafia/sphere.obj")));
    public static final RendererReloadCache<DfcCloudSnapshot.Material, Model> MODELS =
            new RendererReloadCache<>(
                    kind -> {
                        boolean
                                additive =
                                        kind == DfcCloudSnapshot.Material.ADDITIVE
                                                || kind == DfcCloudSnapshot.Material.ADDITIVE_CULL,
                                cull =
                                        kind == DfcCloudSnapshot.Material.OPAQUE_CULL
                                                || kind == DfcCloudSnapshot.Material.ADDITIVE_CULL;
                        var material = DfcCoreMeshes.material(DfcCoreMeshes.WHITE, additive, cull);
                        var rows = new ArrayList<Model.ConfiguredMesh>();
                        var mesh = MESH.get("sphere");
                        for (var group : mesh.groups)
                            rows.add(
                                    new Model.ConfiguredMesh(
                                            material, PackedQuadMesh.of(group, mesh.smoothing())));
                        return new SimpleModel(rows);
                    });

    private DfcCloudMeshes() {}
}
