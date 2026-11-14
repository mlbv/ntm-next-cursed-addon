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

import com.hbm.client.particle.FogQuadMesh;
import com.hbm.client.render.flywheel.TorexFlashMesh;
import dev.engine_room.flywheel.api.material.*;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.*;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.resources.Identifier;

public final class LeafiaTorexModels {
    private static final RendererReloadCache<String, Model> MODELS =
            new RendererReloadCache<>(
                    key -> {
                        boolean flash = key.equals("flash"), additive = !key.equals("smoke");
                        Identifier texture =
                                flash
                                        ? Identifier.parse("leafia:textures/solid_emissive.png")
                                        : key.equals("flare")
                                                ? LeafiaTorexRenderTypes.FLARE
                                                : LeafiaTorexRenderTypes.CLOUD;
                        var material =
                                SimpleMaterial.builder()
                                        .texture(texture)
                                        .mipmap(false)
                                        .cutout(CutoutShaders.OFF)
                                        .light(LightShaders.NONE)
                                        .useLight(!flash)
                                        .useOverlay(false)
                                        .ambientOcclusion(false)
                                        .cardinalLightingMode(CardinalLightingMode.OFF)
                                        .backfaceCulling(flash)
                                        .transparency(
                                                additive
                                                        ? Transparency.ORDER_INDEPENDENT_ADDITIVE
                                                        : Transparency.ORDER_INDEPENDENT)
                                        .writeMask(WriteMask.COLOR)
                                        .fog(FogShaders.NONE)
                                        .build();
                        return new SingleMeshModel(
                                flash ? TorexFlashMesh.INSTANCE : FogQuadMesh.INSTANCE, material);
                    });

    private LeafiaTorexModels() {}

    public static Model additive() {
        return MODELS.get("additive");
    }

    public static Model smoke() {
        return MODELS.get("smoke");
    }

    public static Model flare() {
        return MODELS.get("flare");
    }

    public static Model flash() {
        return MODELS.get("flash");
    }
}
