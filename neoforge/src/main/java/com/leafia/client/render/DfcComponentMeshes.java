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
import com.hbm.client.particle.FogQuadMesh;
import com.hbm.client.render.RenderTextures;
import com.hbm.client.render.flywheel.EffectVisuals;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.render.loader.HFRWavefrontObject;
import dev.engine_room.flywheel.api.material.*;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.*;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.resources.Identifier;

public final class DfcComponentMeshes {
    static final Identifier HADRON = Identifier.parse("leafia:textures/particle/hadron.png");
    public static final RendererReloadCache<DfcModelParts.Kind, Parts> PARTS =
            new RendererReloadCache<>(Parts::new);
    private static final RendererReloadCache<String, Model> FLARES =
            new RendererReloadCache<>(
                    key -> MeshPart.create(FogQuadMesh.INSTANCE, unlit(HADRON, true)).model());

    private DfcComponentMeshes() {}

    public static Model flare() {
        return FLARES.get("hadron");
    }

    static Material unlit(Identifier texture, boolean additive) {
        return SimpleMaterial.builder()
                .texture(texture)
                .mipmap(false)
                .cutout(CutoutShaders.OFF)
                .light(LightShaders.NONE)
                .useLight(false)
                .useOverlay(false)
                .ambientOcclusion(false)
                .cardinalLightingMode(CardinalLightingMode.OFF)
                .backfaceCulling(false)
                .transparency(
                        additive ? Transparency.ORDER_INDEPENDENT_ADDITIVE : Transparency.OPAQUE)
                .writeMask(additive ? WriteMask.COLOR : WriteMask.COLOR_DEPTH)
                .fog(EffectVisuals.FADE)
                .build();
    }

    public static final class Parts {
        final HFRWavefrontObject mesh;
        final Model[] runtime = new Model[5];
        final DfcModelParts.Kind kind;

        Parts(DfcModelParts.Kind kind) {
            this.kind = kind;
            mesh = Meshes.load(kind.mesh);
            if (kind == DfcModelParts.Kind.REINFORCED) {
                Material lit =
                        SimpleMaterial.builderOf(MeshPart.litCutout(kind.textureFile()))
                                .backfaceCulling(false)
                                .build();
                runtime[0] =
                        MeshPart.obj(mesh.groups[mesh.partId("Fan")], mesh.smoothing(), lit)
                                .model();
            }
            if (kind == DfcModelParts.Kind.PULSER) {
                runtime[1] =
                        MeshPart.obj(
                                        mesh.groups[mesh.partId("Neon")],
                                        mesh.smoothing(),
                                        unlit(RenderTextures.WHITE, false))
                                .model();
                String[] names = {"EnergyRingOuter", "EnergyRingInner", "ArmLaser"};
                for (int i = 0; i < 3; i++)
                    runtime[i + 2] =
                            MeshPart.obj(
                                            mesh.groups[mesh.partId(names[i])],
                                            mesh.smoothing(),
                                            unlit(kind.textureFile(), true))
                                    .model();
            }
        }

        public Model model(String part) {
            return runtime[
                    switch (part) {
                        case "Fan" -> 0;
                        case "Neon" -> 1;
                        case "EnergyRingOuter" -> 2;
                        case "EnergyRingInner" -> 3;
                        case "ArmLaser" -> 4;
                        default ->
                                throw new IllegalArgumentException(
                                        "Native-only DFC material part " + part);
                    }];
        }
    }
}
