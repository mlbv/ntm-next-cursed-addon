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
import com.hbm.client.render.flywheel.EffectVisuals;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.FogShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleCutoutShader;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;

public final class RBMKJumpRenderTypes {
    public static final Identifier JET_TEXTURE =
            Identifier.parse("hbm:textures/particle/rbmk_jet_steam.png");
    private static final RenderPipeline BLOCK_PIPELINE = pipeline("rbmk_jump_blocks", false);
    private static final RenderPipeline JET_PIPELINE = pipeline("rbmk_jump_jet", true);
    public static final RenderType BLOCKS =
            RenderType.create(
                    "leafia_rbmk_jump_blocks",
                    RenderSetup.builder(BLOCK_PIPELINE)
                            .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
                            .useLightmap()
                            .createRenderSetup());
    private static final RendererReloadCache<Integer, RenderType> JETS =
            new RendererReloadCache<>(
                    bits ->
                            SourceDrawTint.create(
                                    "leafia_rbmk_jet_" + Integer.toHexString(bits),
                                    RenderSetup.builder(JET_PIPELINE)
                                            .withTexture("Sampler0", JET_TEXTURE)
                                            .useLightmap()
                                            .createRenderSetup(),
                                    1,
                                    1,
                                    1,
                                    Float.intBitsToFloat(bits)));
    public static final Material BLOCK_MATERIAL =
            SimpleMaterial.builder()
                    .texture(TextureAtlas.LOCATION_BLOCKS)
                    .light(LightShaders.SMOOTH)
                    .useLight(true)
                    .useOverlay(false)
                    .ambientOcclusion(false)
                    .cardinalLightingMode(CardinalLightingMode.OFF)
                    .backfaceCulling(true)
                    .cutout(CutoutShaders.ONE_TENTH)
                    .transparency(Transparency.TRANSLUCENT)
                    .writeMask(WriteMask.COLOR_DEPTH)
                    .fog(FogShaders.LINEAR)
                    .build();
    public static final Material JET_MATERIAL =
            SimpleMaterial.builder()
                    .texture(JET_TEXTURE)
                    .mipmap(false)
                    .light(LightShaders.FLAT)
                    .useLight(true)
                    .useOverlay(false)
                    .ambientOcclusion(false)
                    .cardinalLightingMode(CardinalLightingMode.OFF)
                    .backfaceCulling(true)
                    .cutout(new SimpleCutoutShader(Identifier.parse("hbm:cutout/zero.glsl")))
                    .transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                    .writeMask(WriteMask.COLOR)
                    .fog(EffectVisuals.FADE)
                    .build();

    private RBMKJumpRenderTypes() {}

    private static RenderPipeline pipeline(String name, boolean jet) {
        var builder =
                RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/" + name))
                        .withVertexShader("core/entity")
                        .withFragmentShader(
                                jet
                                        ? ParticleRenderTypes.ENTITY_FADE
                                        : Identifier.parse("minecraft:core/entity"))
                        .withShaderDefine("NO_OVERLAY")
                        .withShaderDefine("NO_CARDINAL_LIGHTING")
                        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                        .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                        .withPrimitiveTopology(PrimitiveTopology.QUADS)
                        .withCull(true)
                        .withDepthStencilState(
                                new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), !jet))
                        .withColorTargetState(
                                new ColorTargetState(
                                        new BlendFunction(
                                                BlendFactor.SRC_ALPHA,
                                                jet
                                                        ? BlendFactor.ONE
                                                        : BlendFactor.ONE_MINUS_SRC_ALPHA)));
        if (!jet) builder.withShaderDefine("ALPHA_CUTOUT", .1F);
        return WorldRenderPipeline.of(builder);
    }

    public static RenderType jet(float alpha) {
        return JETS.get(Float.floatToRawIntBits(alpha));
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        registrar.accept(BLOCK_PIPELINE);
        registrar.accept(JET_PIPELINE);
    }
}
