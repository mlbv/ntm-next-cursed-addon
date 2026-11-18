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
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class ElevatorRenderTypes {
    private static final RenderPipeline UNLIT =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/elevator_unlit"))
                            .withVertexShader("core/entity")
                            .withFragmentShader("core/entity")
                            .withShaderDefine("EMISSIVE")
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("NO_CARDINAL_LIGHTING")
                            .withShaderDefine("ALPHA_CUTOUT", .1F)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withDepthStencilState(DepthStencilState.DEFAULT)
                            .withCull(true));
    private static final Function<Identifier, RenderType> TYPES =
            Util.memoize(
                    texture ->
                            RenderType.create(
                                    "leafia_elevator_unlit",
                                    RenderSetup.builder(UNLIT)
                                            .withTexture("Sampler0", texture)
                                            .createRenderSetup()));

    private enum ItemSurface {
        GUI_LIT(true, true, false),
        GUI_UNLIT(true, true, true),
        CULLED_LIT(false, true, false),
        CULLED_UNLIT(false, true, true),
        UNCULLED_LIT(false, false, false),
        UNCULLED_UNLIT(false, false, true);
        final boolean gui, cull, unlit;
        final RenderPipeline pipeline;

        ItemSurface(boolean gui, boolean cull, boolean unlit) {
            this.gui = gui;
            this.cull = cull;
            this.unlit = unlit;
            pipeline = itemPipeline(name().toLowerCase(Locale.ROOT), gui, cull, unlit);
        }
    }

    private static final BiFunction<Identifier, ItemSurface, RenderType> ITEMS =
            Util.memoize(
                    (texture, surface) -> {
                        var setup =
                                RenderSetup.builder(surface.pipeline)
                                        .withTexture("Sampler0", texture);
                        if (!surface.unlit) setup.useLightmap();
                        return RenderType.create(
                                "leafia_elevator_item_" + surface.name().toLowerCase(Locale.ROOT),
                                setup.createRenderSetup());
                    });

    private static RenderPipeline itemPipeline(
            String name, boolean gui, boolean cull, boolean unlit) {
        var blend =
                gui
                        ? BlendFunction.TRANSLUCENT
                        : new BlendFunction(
                                BlendFactor.SRC_ALPHA,
                                BlendFactor.ONE_MINUS_SRC_ALPHA,
                                BlendFactor.ONE,
                                BlendFactor.ZERO);
        var builder =
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/elevator_item_" + name))
                        .withVertexShader("core/entity")
                        .withFragmentShader("core/entity")
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("ALPHA_CUTOUT", .1F)
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withColorTargetState(new ColorTargetState(blend))
                        .withDepthStencilState(DepthStencilState.DEFAULT)
                        .withCull(cull);
        if (unlit) builder.withShaderDefine("EMISSIVE").withShaderDefine("NO_CARDINAL_LIGHTING");
        else builder.withBindGroupLayout(BindGroupLayouts.SAMPLER2);
        return WorldRenderPipeline.entity(builder, true);
    }

    private ElevatorRenderTypes() {}

    public static RenderType unlit(Identifier texture) {
        return TYPES.apply(texture);
    }

    public static RenderType item(Identifier texture, boolean unlit, boolean gui, boolean cull) {
        if (gui && !cull)
            throw new IllegalArgumentException(
                    "Unculled GUI elevator material has no source caller");
        return ITEMS.apply(
                texture,
                gui
                        ? (unlit ? ItemSurface.GUI_UNLIT : ItemSurface.GUI_LIT)
                        : cull
                                ? (unlit ? ItemSurface.CULLED_UNLIT : ItemSurface.CULLED_LIT)
                                : (unlit ? ItemSurface.UNCULLED_UNLIT : ItemSurface.UNCULLED_LIT));
    }

    public static void forEach(Consumer<RenderPipeline> output) {
        output.accept(UNLIT);
        for (var surface : ItemSurface.values()) output.accept(surface.pipeline);
    }
}
