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

public final class DebugBlackholeRenderTypes {
    private static final RenderPipeline CULL = pipeline(true), TWO_SIDED = pipeline(false);

    private DebugBlackholeRenderTypes() {}

    private static RenderPipeline pipeline(boolean cull) {
        return WorldRenderPipeline.of(
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET)
                        .withLocation(
                                Identifier.parse(
                                        "leafia:pipeline/debug_blackhole_"
                                                + (cull ? "cull" : "two_sided")))
                        .withVertexShader("core/entity")
                        .withFragmentShader(ParticleRenderTypes.ENTITY_FADE)
                        .withShaderDefine("NO_OVERLAY")
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                        .withDepthStencilState(DepthStencilState.DEFAULT)
                        .withCull(cull));
    }

    static RenderType tinted(Identifier texture, boolean cull, float r, float g, float b, float a) {
        return SourceDrawTint.create(
                "leafia_debug_blackhole",
                RenderSetup.builder(cull ? CULL : TWO_SIDED)
                        .withTexture("Sampler0", texture)
                        .useLightmap()
                        .createRenderSetup(),
                r,
                g,
                b,
                a);
    }

    public static void forEach(Consumer<RenderPipeline> registrar) {
        registrar.accept(CULL);
        registrar.accept(TWO_SIDED);
    }
}
