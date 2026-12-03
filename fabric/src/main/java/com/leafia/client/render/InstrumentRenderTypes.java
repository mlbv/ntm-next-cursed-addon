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
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

final class InstrumentRenderTypes {
    private static final Map<InstrumentCanvas.Surface, RenderType> TYPES = new HashMap<>();
    private static final Map<Key, RenderPipeline> PIPELINES = new HashMap<>();

    private record Key(
            InstrumentCanvas.Blend blend,
            boolean lighting,
            boolean depthWrite,
            boolean text,
            boolean grayscale) {}

    static void forEach(Consumer<RenderPipeline> registrar) {
        for (var blend : InstrumentCanvas.Blend.values())
            for (boolean lighting : new boolean[] {false, true})
                for (boolean depth : new boolean[] {false, true})
                    register(new Key(blend, lighting, depth, false, false), registrar);
        for (var blend :
                new InstrumentCanvas.Blend[] {
                    InstrumentCanvas.Blend.ALPHA, InstrumentCanvas.Blend.ADDITIVE
                })
            for (boolean grayscale : new boolean[] {false, true})
                for (boolean depth : new boolean[] {false, true})
                    register(new Key(blend, false, depth, true, grayscale), registrar);
    }

    private static void register(Key key, Consumer<RenderPipeline> registrar) {
        registrar.accept(PIPELINES.computeIfAbsent(key, InstrumentRenderTypes::pipeline));
    }

    static RenderType get(InstrumentCanvas.Surface surface) {
        return TYPES.computeIfAbsent(
                surface,
                value -> {
                    var key =
                            new Key(
                                    value.blend(),
                                    value.lighting(),
                                    value.depthWrite(),
                                    value.text(),
                                    value.grayscale());
                    var pipeline = PIPELINES.computeIfAbsent(key, InstrumentRenderTypes::pipeline);
                    return RenderType.create(
                            "leafia_instrument",
                            RenderSetup.builder(pipeline)
                                    .withTexture("Sampler0", value.texture())
                                    .useLightmap()
                                    .createRenderSetup());
                });
    }

    private static RenderPipeline pipeline(Key key) {
        if (key.text()) {
            var builder =
                    RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
                            .withLocation(
                                    InstrumentCanvas.id(
                                            "pipeline/instrument_glyph_"
                                                    + key.blend().name().toLowerCase(Locale.ROOT)
                                                    + "_"
                                                    + key.grayscale()
                                                    + "_"
                                                    + key.depthWrite()))
                            .withVertexShader("core/text")
                            .withFragmentShader(
                                    key.blend() == InstrumentCanvas.Blend.ADDITIVE
                                            ? ParticleRenderTypes.TEXT_FADE
                                            : Identifier.withDefaultNamespace("core/text"))
                            .withCull(false)
                            .withColorTargetState(
                                    new ColorTargetState(
                                            key.blend() == InstrumentCanvas.Blend.ADDITIVE
                                                    ? BlendFunction.LIGHTNING
                                                    : BlendFunction.TRANSLUCENT))
                            .withDepthStencilState(
                                    new DepthStencilState(
                                            DepthStencilState.DEFAULT.depthTest(),
                                            key.depthWrite()));
            if (key.grayscale()) builder.withShaderDefine("IS_GRAYSCALE");
            if (key.blend() == InstrumentCanvas.Blend.ADDITIVE)
                builder.withShaderDefine("ALPHA_CUTOUT", 0F);
            return WorldRenderPipeline.of(builder);
        }
        var builder =
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET)
                        .withLocation(
                                InstrumentCanvas.id(
                                        "pipeline/instrument_"
                                                + key.blend().name().toLowerCase(Locale.ROOT)
                                                + "_"
                                                + key.lighting()
                                                + "_"
                                                + key.depthWrite()))
                        .withVertexShader("core/entity")
                        .withFragmentShader(
                                key.blend() == InstrumentCanvas.Blend.ADDITIVE
                                        ? ParticleRenderTypes.ENTITY_FADE
                                        : Identifier.withDefaultNamespace("core/entity"))
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("ALPHA_CUTOUT", .1F)
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(
                                new DepthStencilState(
                                        DepthStencilState.DEFAULT.depthTest(), key.depthWrite()))
                        .withCull(true);
        if (!key.lighting()) builder.withShaderDefine("NO_CARDINAL_LIGHTING");
        if (key.blend() == InstrumentCanvas.Blend.ALPHA)
            builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
        else if (key.blend() == InstrumentCanvas.Blend.ADDITIVE)
            builder.withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING));
        return WorldRenderPipeline.of(builder);
    }
}
