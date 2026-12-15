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
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;

public final class LeafiaFuelRenderTypes {
    private static final RenderPipeline BODY = body(false, false),
            GUI_BODY = body(true, false),
            ATLAS_BODY = body(true, true),
            HEAT = heat(true),
            HEAT_UNCULLED = heat(false);
    private static final BiFunction<Identifier, Boolean, RenderType> BODIES =
            Util.memoize(
                    (texture, gui) -> type("leafia_fuel_body", gui ? GUI_BODY : BODY, texture));
    private static final Function<Identifier, RenderType> ATLAS_BODIES =
            Util.memoize(texture -> type("leafia_fuel_body_gui_atlas", ATLAS_BODY, texture));
    private static final BiFunction<Identifier, Boolean, RenderType> HEAT_TYPES =
            Util.memoize(
                    (texture, cull) ->
                            type("leafia_fuel_heat", cull ? HEAT : HEAT_UNCULLED, texture));
    private static final BiFunction<Identifier, Boolean, RenderSetup> HEAT_SETUPS =
            Util.memoize(
                    (texture, cull) ->
                            RenderSetup.builder(cull ? HEAT : HEAT_UNCULLED)
                                    .withTexture("Sampler0", texture)
                                    .useLightmap()
                                    .createRenderSetup());

    private LeafiaFuelRenderTypes() {}

    public static void forEach(Consumer<RenderPipeline> consumer) {
        consumer.accept(BODY);
        consumer.accept(GUI_BODY);
        consumer.accept(ATLAS_BODY);
        consumer.accept(HEAT);
        consumer.accept(HEAT_UNCULLED);
    }

    static RenderType body(Identifier atlas, boolean inventory, boolean retained) {
        return inventory && retained ? ATLAS_BODIES.apply(atlas) : BODIES.apply(atlas, inventory);
    }

    static boolean heatCull(ItemDisplayContext context) {
        return switch (context) {
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, HEAD -> false;
            default -> true;
        };
    }

    static RenderType heat(Identifier atlas, float opacity, boolean cull) {
        if (opacity == 1) return HEAT_TYPES.apply(atlas, cull);
        return SourceDrawTint.create(
                "leafia_fuel_heat",
                HEAT_SETUPS.apply(atlas, cull),
                opacity,
                opacity,
                opacity,
                opacity);
    }

    private static RenderPipeline body(boolean gui, boolean coverage) {
        BlendFunction blend =
                coverage
                        ? BlendFunction.TRANSLUCENT
                        : gui
                                ? new BlendFunction(
                                        BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)
                                : new BlendFunction(
                                        BlendFactor.SRC_ALPHA,
                                        BlendFactor.ONE_MINUS_SRC_ALPHA,
                                        BlendFactor.ONE,
                                        BlendFactor.ZERO);
        var builder =
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET)
                        .withLocation(
                                Identifier.parse(
                                        "leafia:pipeline/fuel_body"
                                                + (coverage ? "_gui_atlas" : gui ? "_gui" : "")))
                        .withVertexShader("core/entity")
                        .withFragmentShader(Identifier.parse("leafia:core/fuel_body"))
                        .withShaderDefine("NO_OVERLAY")
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(DepthStencilState.DEFAULT)
                        .withCull(true)
                        .withColorTargetState(new ColorTargetState(blend));
        return WorldRenderPipeline.entity(builder, true);
    }

    private static RenderPipeline heat(boolean cull) {
        return WorldRenderPipeline.entity(
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET)
                        .withLocation(
                                Identifier.parse(
                                        "leafia:pipeline/fuel_heat" + (cull ? "" : "_unculled")))
                        .withVertexShader("core/entity")
                        .withFragmentShader(Identifier.parse("leafia:core/entity_zero_alpha"))
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("NO_CARDINAL_LIGHTING")
                        .withShaderDefine("DISCARD_ZERO_ALPHA")
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withDepthStencilState(DepthStencilState.DEFAULT)
                        .withCull(cull)
                        .withColorTargetState(
                                new ColorTargetState(
                                        new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ONE))),
                true);
    }

    private static RenderType type(String name, RenderPipeline pipeline, Identifier texture) {
        return RenderType.create(
                name,
                RenderSetup.builder(pipeline)
                        .withTexture("Sampler0", texture)
                        .useLightmap()
                        .createRenderSetup());
    }
}
