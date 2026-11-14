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
import com.hbm.client.render.flywheel.EffectVisuals;
import com.hbm.particle.QuadParticleGroup;
import com.leafia.client.particle.LaserGlowParticle;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleCutoutShader;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.resources.Identifier;

public final class LaserRenderers {
    private LaserRenderers() {}

    public static void forEachGroup(
            BiConsumer<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> registrar) {
        registrar.accept(
                LaserGlowParticle.GROUP,
                engine ->
                        new QuadParticleGroup(
                                engine,
                                DfcRenderTypes.additive(FabricationRenderers.SMOKE_TEXTURE)));
    }

    public static Model model() {
        return Assets.MODEL;
    }

    private static final class Assets {
        private static final Model MODEL =
                new SingleMeshModel(
                        FogQuadMesh.INSTANCE,
                        SimpleMaterial.builder()
                                .texture(FabricationRenderers.SMOKE_TEXTURE)
                                .mipmap(false)
                                .useOverlay(false)
                                .transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                                .writeMask(WriteMask.COLOR)
                                .cutout(
                                        new SimpleCutoutShader(
                                                Identifier.parse("hbm:cutout/zero.glsl")))
                                .light(LightShaders.FLAT)
                                .useLight(true)
                                .ambientOcclusion(false)
                                .cardinalLightingMode(CardinalLightingMode.OFF)
                                .backfaceCulling(false)
                                .fog(EffectVisuals.FADE)
                                .build());
    }
}
