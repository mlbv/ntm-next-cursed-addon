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

import com.hbm.client.render.ParticleRenderTypes;
import com.hbm.client.render.WorldRenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class LeafiaTorexRenderTypes {
    public static final Identifier
            CLOUD = Identifier.parse("leafia:textures/particle/particle_base.png"),
            FLARE = Identifier.parse("leafia:textures/particle/flare.png");
    public static final RenderPipeline ADDITIVE = pipeline("additive", BlendFunction.LIGHTNING),
            SMOKE =
                    pipeline(
                            "smoke",
                            new BlendFunction(
                                    BlendFactor.SRC_ALPHA,
                                    BlendFactor.ONE_MINUS_SRC_ALPHA,
                                    BlendFactor.ONE,
                                    BlendFactor.ZERO));
    public static final RenderType CLOUD_ADDITIVE = type("lce_cloud_additive", ADDITIVE, CLOUD),
            CLOUD_SMOKE = type("lce_cloud_smoke", SMOKE, CLOUD),
            FLARES = type("lce_flares", ADDITIVE, FLARE);

    private LeafiaTorexRenderTypes() {}

    private static RenderPipeline pipeline(String name, BlendFunction blend) {
        return WorldRenderPipeline.of(
                RenderPipeline.builder(ParticleRenderTypes.MATRICES_NO_FOG_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/lce_torex_" + name))
                        .withVertexShader(ParticleRenderTypes.ENTITY_NO_FOG)
                        .withFragmentShader(ParticleRenderTypes.ENTITY_NO_FOG)
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("NO_CARDINAL_LIGHTING")
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(
                                new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false))
                        .withCull(false)
                        .withColorTargetState(new ColorTargetState(blend)));
    }

    private static RenderType type(String name, RenderPipeline pipeline, Identifier texture) {
        return RenderType.create(
                name,
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", texture)
                        .useLightmap()
                        .createRenderSetup());
    }

    public static void forEach(Consumer<RenderPipeline> registrar) {
        registrar.accept(ADDITIVE);
        registrar.accept(SMOKE);
    }
}
