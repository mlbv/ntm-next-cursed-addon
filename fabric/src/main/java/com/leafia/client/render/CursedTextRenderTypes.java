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
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

public final class CursedTextRenderTypes {
    public static final RenderPipeline COLOR_ONLY_PIPELINE =
            colorOnly("leafia:pipeline/text_color_only", false);
    public static final RenderPipeline COLOR_ONLY_GRAYSCALE_PIPELINE =
            colorOnly("leafia:pipeline/text_color_only_grayscale", true);
    public static final RenderPipeline TWO_SIDED_PIPELINE =
            twoSided("leafia:pipeline/text_two_sided", false);
    public static final RenderPipeline TWO_SIDED_GRAYSCALE_PIPELINE =
            twoSided("leafia:pipeline/text_two_sided_grayscale", true);
    private static final Map<Identifier, RenderType> COLOR_ONLY = new HashMap<>(),
            COLOR_ONLY_GRAYSCALE = new HashMap<>(),
            TWO_SIDED = new HashMap<>(),
            TWO_SIDED_GRAYSCALE = new HashMap<>();

    private CursedTextRenderTypes() {}

    public static void forEach(Consumer<RenderPipeline> output) {
        output.accept(COLOR_ONLY_PIPELINE);
        output.accept(COLOR_ONLY_GRAYSCALE_PIPELINE);
        output.accept(TWO_SIDED_PIPELINE);
        output.accept(TWO_SIDED_GRAYSCALE_PIPELINE);
    }

    public static void submitColorOnly(
            SubmitNodeCollector collector,
            PoseStack pose,
            Font font,
            FormattedCharSequence text,
            int color,
            int lightCoords) {
        submit(collector, pose, font, text, color, lightCoords, false);
    }

    public static void submitTwoSided(
            SubmitNodeCollector collector,
            PoseStack pose,
            Font font,
            FormattedCharSequence text,
            int color,
            int lightCoords) {
        submit(collector, pose, font, text, color, lightCoords, true);
    }

    private static void submit(
            SubmitNodeCollector collector,
            PoseStack pose,
            Font font,
            FormattedCharSequence text,
            int color,
            int lightCoords,
            boolean twoSided) {
        font.prepareText(text, 0F, 0F, color, false, false, 0)
                .visit(
                        new Font.GlyphVisitor() {
                            @Override
                            public void acceptRenderable(TextRenderable glyph) {
                                RenderType sheet = glyph.renderType(Font.DisplayMode.NORMAL);
                                Identifier texture =
                                        sheet.state.textures.get("Sampler0").location();
                                boolean grayscale =
                                        sheet.pipeline() == RenderPipelines.TEXT_GRAYSCALE;
                                if (!grayscale && sheet.pipeline() != RenderPipelines.TEXT)
                                    throw new IllegalStateException(sheet.toString());
                                RenderType type =
                                        twoSided
                                                ? (grayscale ? TWO_SIDED_GRAYSCALE : TWO_SIDED)
                                                        .computeIfAbsent(
                                                                texture,
                                                                s ->
                                                                        type(
                                                                                "leafia_text_two_sided",
                                                                                grayscale
                                                                                        ? TWO_SIDED_GRAYSCALE_PIPELINE
                                                                                        : TWO_SIDED_PIPELINE,
                                                                                s))
                                                : (grayscale ? COLOR_ONLY_GRAYSCALE : COLOR_ONLY)
                                                        .computeIfAbsent(
                                                                texture,
                                                                s ->
                                                                        type(
                                                                                "leafia_text_color_only",
                                                                                grayscale
                                                                                        ? COLOR_ONLY_GRAYSCALE_PIPELINE
                                                                                        : COLOR_ONLY_PIPELINE,
                                                                                s));
                                collector.submitCustomGeometry(
                                        pose,
                                        type,
                                        (p, buffer) ->
                                                glyph.render(p.pose(), buffer, lightCoords, false));
                            }
                        });
    }

    private static RenderType type(String name, RenderPipeline pipeline, Identifier sheet) {
        return RenderType.create(
                name,
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", sheet)
                        .useLightmap()
                        .createRenderSetup());
    }

    private static RenderPipeline twoSided(String location, boolean grayscale) {
        Builder builder =
                RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
                        .withLocation(Identifier.parse(location))
                        .withVertexShader("core/text")
                        .withFragmentShader("core/text")
                        .withCull(false)
                        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
        if (grayscale) builder.withShaderDefine("IS_GRAYSCALE");
        return WorldRenderPipeline.of(builder);
    }

    private static RenderPipeline colorOnly(String location, boolean grayscale) {
        Builder builder =
                RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
                        .withLocation(Identifier.parse(location))
                        .withVertexShader("core/text")
                        .withFragmentShader("core/text")
                        .withCull(true)
                        .withDepthStencilState(
                                new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false))
                        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
        if (grayscale) builder.withShaderDefine("IS_GRAYSCALE");
        return WorldRenderPipeline.of(builder);
    }
}
