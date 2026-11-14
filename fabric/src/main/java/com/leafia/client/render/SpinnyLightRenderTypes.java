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
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

final class SpinnyLightRenderTypes {
    private static final RenderPipeline DOME_OFF = pipeline();
    static final RenderType OFF = type(DOME_OFF);

    private SpinnyLightRenderTypes() {}

    static void forEach(Consumer<RenderPipeline> consumer) {
        consumer.accept(DOME_OFF);
    }

    private static RenderPipeline pipeline() {
        return WorldRenderPipeline.orderedDepth(
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/spinny_dome_off"))
                        .withVertexShader("core/entity")
                        .withFragmentShader(Identifier.withDefaultNamespace("core/entity"))
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("ALPHA_CUTOUT", .1F)
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(DepthStencilState.DEFAULT)
                        .withCull(true)
                        .withColorTargetState(
                                new ColorTargetState(
                                        new BlendFunction(
                                                BlendFactor.SRC_ALPHA, BlendFactor.SRC_COLOR))));
    }

    private static RenderType type(RenderPipeline pipeline) {
        return RenderType.create(
                "leafia_spinny_dome",
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", SpinnyLightMeshes.TEXTURE)
                        .useLightmap()
                        .createRenderSetup());
    }
}
