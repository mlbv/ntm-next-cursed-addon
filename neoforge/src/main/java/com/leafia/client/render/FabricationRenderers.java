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
import com.hbm.client.render.WorldRenderPipeline;
import com.hbm.particle.QuadParticleGroup;
import com.leafia.client.particle.ArcSmokeParticle;
import com.leafia.client.particle.FabricationSpark;
import com.leafia.particle.FabricationSparkGroup;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.engine_room.flywheel.api.material.*;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.*;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import java.util.function.*;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.*;
import net.minecraft.resources.Identifier;

public final class FabricationRenderers {
    public static final Identifier SMOKE_TEXTURE =
            Identifier.parse("leafia:textures/particle/arc_smoke.png");
    public static final RenderPipeline SMOKE =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/arc_smoke"))
                            .withVertexShader("core/entity")
                            .withFragmentShader("core/entity")
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("NO_CARDINAL_LIGHTING")
                            .withShaderDefine("ALPHA_CUTOUT", Math.nextUp(1F / 255))
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                            .withColorTargetState(
                                    new ColorTargetState(
                                            new BlendFunction(
                                                    BlendFactor.SRC_COLOR, BlendFactor.ONE)))
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withDepthStencilState(
                                    new DepthStencilState(
                                            DepthStencilState.DEFAULT.depthTest(), false))
                            .withCull(false));

    private FabricationRenderers() {}

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        registrar.accept(SMOKE);
    }

    public static void forEachGroup(
            BiConsumer<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> registrar) {
        registrar.accept(FabricationSpark.GROUP, FabricationSparkGroup::new);
        registrar.accept(
                ArcSmokeParticle.GROUP, engine -> new QuadParticleGroup(engine, Assets.NATIVE));
    }

    public static Model smokeModel() {
        return Models.MODEL;
    }

    public static void initModels() {
        Models.init();
    }

    private static final class Assets {
        private static final RenderType NATIVE =
                RenderType.create(
                        "leafia_arc_smoke",
                        RenderSetup.builder(SMOKE)
                                .withTexture("Sampler0", SMOKE_TEXTURE)
                                .useLightmap()
                                .createRenderSetup());
    }

    private static final class Models {
        private static final Model MODEL =
                new SingleMeshModel(
                        FogQuadMesh.INSTANCE,
                        SimpleMaterial.builder()
                                .texture(SMOKE_TEXTURE)
                                .mipmap(false)
                                .useOverlay(false)
                                .transparency(Transparency.GLINT)
                                .writeMask(WriteMask.COLOR)
                                .depthTest(DepthTest.LEQUAL)
                                .cutout(
                                        new SimpleCutoutShader(
                                                Identifier.parse("hbm:cutout/particle.glsl")))
                                .light(LightShaders.FLAT)
                                .useLight(true)
                                .ambientOcclusion(false)
                                .cardinalLightingMode(CardinalLightingMode.OFF)
                                .backfaceCulling(false)
                                .fog(FogShaders.LINEAR)
                                .build());

        static void init() {}
    }
}
