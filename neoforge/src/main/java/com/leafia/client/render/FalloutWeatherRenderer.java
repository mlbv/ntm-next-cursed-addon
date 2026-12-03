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
import com.hbm.util.GameTime;
import com.leafia.client.FalloutFieldsClient;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public final class FalloutWeatherRenderer {
    public static final Identifier TEXTURE = Identifier.parse("leafia:textures/fallout_dense.png");
    private static final RenderPipeline PIPELINE =
            WorldRenderPipeline.entity(
                    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withLocation(
                                    Identifier.parse("leafia:pipeline/persistent_fallout_weather"))
                            .withVertexShader("core/entity")
                            .withFragmentShader("core/entity")
                            .withShaderDefine("EMISSIVE")
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("NO_CARDINAL_LIGHTING")
                            .withShaderDefine("ALPHA_CUTOUT", .1F)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withColorTargetState(
                                    new ColorTargetState(
                                            new BlendFunction(
                                                    BlendFactor.SRC_ALPHA,
                                                    BlendFactor.ONE_MINUS_SRC_ALPHA,
                                                    BlendFactor.ONE,
                                                    BlendFactor.ZERO)))
                            .withDepthStencilState(DepthStencilState.DEFAULT)
                            .withCull(false),
                    true);
    public static final RenderType TYPE =
            RenderType.create(
                    "leafia_persistent_fallout_weather",
                    RenderSetup.builder(PIPELINE)
                            .withTexture("Sampler0", TEXTURE)
                            .createRenderSetup());
    private static final SubmitNodeStorage SUBMITS = new SubmitNodeStorage();

    private FalloutWeatherRenderer() {}

    public static void pipelines(Consumer<RenderPipeline> output) {
        output.accept(PIPELINE);
    }

    public static void render(CameraRenderState camera) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        var eye = minecraft.getCameraEntity();
        if (level == null || eye == null) return;
        var field = FalloutFieldsClient.densest(level, eye.getX(), eye.getZ());
        if (field == null) return;
        long age = FalloutFieldsClient.additionalTicks(level);
        if (field.density(age) <= 0) return;
        long tick = GameTime.ticks();
        float partial = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int range = Math.min(10, Math.max(5, minecraft.options.weatherRadius().get()));
        var frame =
                FalloutWeatherColumns.capture(level, eye, camera, field, age, tick, partial, range);
        if (frame.count() == 0) return;
        SUBMITS.submitCustomGeometry(new PoseStack(), TYPE, frame::emit);
        var view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.mul(camera.viewRotationMatrix);
        try {
            var output = minecraft.gameRenderer.mainRenderTarget();
            try (var prepared =
                            minecraft.gameRenderer.featureRenderDispatcher().prepareFrame(SUBMITS);
                    var pass =
                            RenderSystem.getDevice()
                                    .createCommandEncoder()
                                    .createRenderPass(
                                            () -> "Persistent fallout weather",
                                            output.getColorTextureView(),
                                            Optional.empty(),
                                            output.getDepthTextureView(),
                                            OptionalDouble.empty())) {
                RenderSystem.bindDefaultUniforms(pass);
                FeatureRenderDispatcher.renderAllFeatures(pass, prepared);
            }
        } finally {
            view.popMatrix();
        }
    }
}
