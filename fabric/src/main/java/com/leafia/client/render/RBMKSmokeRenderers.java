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

import com.hbm.client.particle.FogQuadMesh;
import com.hbm.client.render.WorldRenderPipeline;
import com.leafia.blockentity.machine.pwr.RBMKSmokeBlockEntity;
import com.leafia.client.particle.RBMKSmokeParticle;
import com.leafia.particle.RBMKSmokeGroup;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.FogShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleCutoutShader;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class RBMKSmokeRenderers {
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/particle/contrail.png");
    public static final RenderPipeline PIPELINE =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/rbmk_debris_smoke"))
                            .withVertexShader("core/entity")
                            .withFragmentShader("core/entity")
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("NO_CARDINAL_LIGHTING")
                            .withShaderDefine("ALPHA_CUTOUT", Math.nextUp(.003921569F))
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                            .withColorTargetState(
                                    new ColorTargetState(
                                            new BlendFunction(
                                                    BlendFactor.SRC_ALPHA,
                                                    BlendFactor.ONE_MINUS_SRC_ALPHA)))
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withDepthStencilState(
                                    new DepthStencilState(
                                            DepthStencilState.DEFAULT.depthTest(), false))
                            .withCull(true));

    private RBMKSmokeRenderers() {}

    public static void initialize() {
        RBMKSmokeBlockEntity.CLIENT_SMOKE =
                entity -> {
                    var position = entity.getBlockPos();
                    Minecraft.getInstance()
                            .particleEngine
                            .add(
                                    new RBMKSmokeParticle(
                                            (ClientLevel) entity.getLevel(),
                                            position.getX() + .5,
                                            position.getY() + 1,
                                            position.getZ() + .5,
                                            entity.scale()));
                };
    }

    public static void forEachGroup(
            BiConsumer<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> registrar) {
        registrar.accept(RBMKSmokeParticle.GROUP, RBMKSmokeGroup::new);
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        registrar.accept(PIPELINE);
    }

    public static RenderType nativeType() {
        return Assets.NATIVE;
    }

    public static Model model() {
        return Models.MODEL;
    }

    public static void initModels() {
        Models.init();
    }

    private static final class Assets {
        private static final RenderType NATIVE =
                RenderType.create(
                        "leafia_rbmk_debris_smoke",
                        RenderSetup.builder(PIPELINE)
                                .withTexture("Sampler0", TEXTURE)
                                .useLightmap()
                                .createRenderSetup());
    }

    private static final class Models {
        private static final Model MODEL =
                new SingleMeshModel(
                        FogQuadMesh.INSTANCE,
                        SimpleMaterial.builder()
                                .texture(TEXTURE)
                                .mipmap(false)
                                .useOverlay(false)
                                .transparency(Transparency.ORDER_INDEPENDENT)
                                .writeMask(WriteMask.COLOR)
                                .cutout(
                                        new SimpleCutoutShader(
                                                Identifier.parse(
                                                        "leafia:cutout/rbmk_debris_smoke.glsl")))
                                .light(LightShaders.FLAT)
                                .useLight(true)
                                .ambientOcclusion(false)
                                .cardinalLightingMode(CardinalLightingMode.OFF)
                                .backfaceCulling(true)
                                .fog(FogShaders.LINEAR)
                                .build());

        static void init() {}
    }
}
