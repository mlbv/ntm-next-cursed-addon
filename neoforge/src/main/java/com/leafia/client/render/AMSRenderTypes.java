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

public final class AMSRenderTypes {
    private static final RenderPipeline OPAQUE = make("opaque", false, true),
            SHELL = make("shell", true, true),
            BEAM = make("beam", true, false);
    private static final RenderType BEAMS = tinted(BEAM, 1, 1, 1);
    private static final RenderType OUTER = tinted(OPAQUE, 32 / 255F, 32 / 255F, 64 / 255F);

    private AMSRenderTypes() {}

    private static RenderPipeline make(String name, boolean blend, boolean cull) {
        return WorldRenderPipeline.of(
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/ams_" + name))
                        .withVertexShader("core/entity")
                        .withFragmentShader(
                                blend
                                        ? ParticleRenderTypes.ENTITY_FADE
                                        : Identifier.parse("minecraft:core/entity"))
                        .withShaderDefine("EMISSIVE")
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("NO_CARDINAL_LIGHTING")
                        .withShaderDefine("ALPHA_CUTOUT", 0F)
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(
                                new DepthStencilState(
                                        DepthStencilState.DEFAULT.depthTest(), !blend))
                        .withCull(cull)
                        .withColorTargetState(
                                blend
                                        ? new ColorTargetState(BlendFunction.LIGHTNING)
                                        : ColorTargetState.DEFAULT));
    }

    private static RenderType tinted(RenderPipeline pipeline, float red, float green, float blue) {
        return SourceDrawTint.create(
                "leafia_ams",
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", AMSMeshes.WHITE)
                        .createRenderSetup(),
                red,
                green,
                blue,
                1);
    }

    public static RenderType outer() {
        return OUTER;
    }

    public static RenderType sphere(int color, boolean glow) {
        return tinted(
                glow ? SHELL : OPAQUE,
                (color >> 16 & 255) / 255F,
                (color >> 8 & 255) / 255F,
                (color & 255) / 255F);
    }

    public static RenderType beam() {
        return BEAMS;
    }

    public static void forEach(Consumer<RenderPipeline> registrar) {
        registrar.accept(OPAQUE);
        registrar.accept(SHELL);
        registrar.accept(BEAM);
    }
}
