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
import com.leafia.client.DfcCloudSnapshot;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class DfcRenderTypes {
    private static final RenderPipeline
            LENS =
                    pipeline(
                            "lens",
                            new BlendFunction(BlendFactor.ONE, BlendFactor.SRC_COLOR),
                            true,
                            true,
                            true,
                            true),
            GLASS =
                    pipeline(
                            "glass",
                            new BlendFunction(
                                    BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA),
                            true,
                            true,
                            false,
                            false),
            SOLID = pipeline("unlit", null, false, true, false, false),
            ADDITIVE = pipeline("additive", BlendFunction.LIGHTNING, false, false, true, false);
    private static final RenderPipeline STABILIZER_GLASS =
            pipeline(
                    "stabilizer_glass",
                    new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA),
                    true,
                    true,
                    false,
                    true);
    private static final RenderPipeline STABILIZER_BEAM_PIPELINE =
            WorldRenderPipeline.orderedDepth(
                    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/dfc_stabilizer_beam"))
                            .withVertexShader("core/rendertype_lightning")
                            .withFragmentShader("core/rendertype_lightning")
                            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withDepthStencilState(
                                    new DepthStencilState(
                                            DepthStencilState.DEFAULT.depthTest(), false))
                            .withCull(false));
    static final RenderType STABILIZER_BEAM =
            RenderType.create(
                    "leafia_dfc_stabilizer_beam",
                    RenderSetup.builder(STABILIZER_BEAM_PIPELINE).createRenderSetup());
    private static final Function<Identifier, RenderType> STABILIZER_GLASSES =
            types(STABILIZER_GLASS);
    private static final RenderPipeline CORE_OPAQUE = core("opaque", null, true, true),
            CORE_ADDITIVE = core("additive_cull", BlendFunction.LIGHTNING, false, true),
            CORE_PREMULTIPLIED =
                    core(
                            "premultiplied",
                            new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA),
                            true,
                            true);
    private static final Function<Identifier, RenderType> CORE_OPAQUES = types(CORE_OPAQUE),
            CORE_ADDITIVES = types(CORE_ADDITIVE),
            CORE_PREMULTIPLIEDS = types(CORE_PREMULTIPLIED);
    private static final Function<Identifier, RenderType> LENSES = types(LENS),
            GLASSES = types(GLASS),
            SOLIDS = types(SOLID),
            ADDITIVES = types(ADDITIVE);

    private DfcRenderTypes() {}

    private static RenderPipeline pipeline(
            String name,
            BlendFunction blend,
            boolean shaded,
            boolean depth,
            boolean cutout,
            boolean ordered) {
        var builder =
                RenderPipeline.builder(
                                shaded
                                        ? RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET
                                        : RenderPipelines.MATRICES_FOG_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/dfc_" + name))
                        .withVertexShader("core/entity")
                        .withFragmentShader(
                                blend == BlendFunction.LIGHTNING
                                        ? ParticleRenderTypes.ENTITY_FADE
                                        : Identifier.parse(
                                                cutout
                                                        ? "leafia:core/entity_zero_alpha"
                                                        : "minecraft:core/entity"))
                        .withShaderDefine("NO_OVERLAY")
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(
                                new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), depth))
                        .withCull(false)
                        .withColorTargetState(
                                blend == null
                                        ? ColorTargetState.DEFAULT
                                        : new ColorTargetState(blend));
        if (cutout) builder.withShaderDefine("DISCARD_ZERO_ALPHA");
        if (!shaded) builder.withShaderDefine("NO_CARDINAL_LIGHTING");
        return ordered || cutout && blend != BlendFunction.LIGHTNING
                ? WorldRenderPipeline.entity(builder, ordered)
                : WorldRenderPipeline.of(builder);
    }

    private static Function<Identifier, RenderType> types(RenderPipeline pipeline) {
        return Util.memoize(
                texture ->
                        RenderType.create(
                                "leafia_dfc_material",
                                RenderSetup.builder(pipeline)
                                        .withTexture("Sampler0", texture)
                                        .useLightmap()
                                        .createRenderSetup()));
    }

    public static RenderType lens(Identifier texture) {
        return LENSES.apply(texture);
    }

    public static RenderType glass(Identifier texture) {
        return GLASSES.apply(texture);
    }

    static RenderType stabilizerGlass(Identifier texture) {
        return STABILIZER_GLASSES.apply(texture);
    }

    public static RenderType solid(Identifier texture) {
        return SOLIDS.apply(texture);
    }

    public static RenderType additive(Identifier texture) {
        return ADDITIVES.apply(texture);
    }

    private static RenderPipeline core(
            String name, BlendFunction blend, boolean depth, boolean cull) {
        return WorldRenderPipeline.of(
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/dfc_core_" + name))
                        .withVertexShader("core/entity")
                        .withFragmentShader(
                                blend == BlendFunction.LIGHTNING
                                        ? ParticleRenderTypes.ENTITY_FADE
                                        : Identifier.parse("minecraft:core/entity"))
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("NO_CARDINAL_LIGHTING")
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(
                                new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), depth))
                        .withCull(cull)
                        .withColorTargetState(
                                blend == null
                                        ? ColorTargetState.DEFAULT
                                        : new ColorTargetState(blend)));
    }

    public static RenderType coreOpaque(Identifier texture) {
        return CORE_OPAQUES.apply(texture);
    }

    public static RenderType coreAdditiveCull(Identifier texture) {
        return CORE_ADDITIVES.apply(texture);
    }

    public static RenderType corePremultiplied(Identifier texture) {
        return CORE_PREMULTIPLIEDS.apply(texture);
    }

    public static RenderType coreTint(
            DfcCoreSnapshot.Material material,
            Identifier texture,
            float r,
            float g,
            float b,
            float a) {
        var pipeline =
                switch (material) {
                    case OPAQUE_CULL -> CORE_OPAQUE;
                    case ADDITIVE_CULL -> CORE_ADDITIVE;
                    case ADDITIVE -> ADDITIVE;
                    case PREMULTIPLIED -> CORE_PREMULTIPLIED;
                };
        return SourceDrawTint.create(
                "leafia_dfc_source_color",
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", texture)
                        .useLightmap()
                        .createRenderSetup(),
                r,
                g,
                b,
                a);
    }

    static RenderType cloudTint(
            DfcCloudSnapshot.Material material,
            Identifier texture,
            float r,
            float g,
            float b,
            float a) {
        var pipeline =
                switch (material) {
                    case OPAQUE_CULL -> CORE_OPAQUE;
                    case OPAQUE -> SOLID;
                    case ADDITIVE_CULL -> CORE_ADDITIVE;
                    case ADDITIVE -> ADDITIVE;
                };
        return SourceDrawTint.create(
                "leafia_cloud_source_color",
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", texture)
                        .useLightmap()
                        .createRenderSetup(),
                r,
                g,
                b,
                a);
    }

    public static void forEach(Consumer<RenderPipeline> registrar) {
        registrar.accept(LENS);
        registrar.accept(GLASS);
        registrar.accept(SOLID);
        registrar.accept(ADDITIVE);
        registrar.accept(CORE_OPAQUE);
        registrar.accept(CORE_ADDITIVE);
        registrar.accept(CORE_PREMULTIPLIED);
        registrar.accept(STABILIZER_GLASS);
        registrar.accept(STABILIZER_BEAM_PIPELINE);
    }
}
