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

import com.hbm.config.HbmConfig;
import com.leafia.blockentity.machine.dfc.DfcContentConfig;
import com.leafia.client.DigammaClientEffects;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class DigammaPostEffects {
    private static final Identifier VIGNETTE = Identifier.parse("leafia:textures/vignette.png"),
            NOISE = Identifier.parse("leafia:textures/bigbadstatic.png");
    private static final BindGroupLayout PARAMETERS =
            BindGroupLayout.builder()
                    .withUniform("DigammaPostParameters", UniformType.UNIFORM_BUFFER)
                    .build();
    private static final RenderPipeline DOSE = pipeline("dose", null),
            COPY = pipeline("copy", null),
            OVERLAY =
                    pipeline(
                            "overlay",
                            new BlendFunction(
                                    BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)),
            FLASH = pipeline("overlay_flash", BlendFunction.LIGHTNING);
    private static TextureTarget swap;
    private static MappableRingBuffer parameters;

    private DigammaPostEffects() {}

    private static RenderPipeline pipeline(String name, BlendFunction blend) {
        var builder =
                RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                        .withLocation(Identifier.parse("leafia:pipeline/digamma_" + name))
                        .withVertexShader("core/screenquad")
                        .withFragmentShader(
                                Identifier.parse(
                                        "leafia:post/digamma_"
                                                + (name.equals("overlay_flash")
                                                        ? "overlay"
                                                        : name)))
                        .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
                        .withBindGroupLayout(PARAMETERS)
                        .withCull(false);
        builder.withColorTargetState(
                blend == null ? ColorTargetState.DEFAULT : new ColorTargetState(blend));
        return builder.build();
    }

    public static void forEachPipeline(Consumer<RenderPipeline> consumer) {
        consumer.accept(DOSE);
        consumer.accept(COPY);
        consumer.accept(OVERLAY);
        consumer.accept(FLASH);
    }

    public static void close() {
        if (swap != null) {
            swap.destroyBuffers();
            swap = null;
        }
        if (parameters != null) {
            parameters.close();
            parameters = null;
        }
    }

    public static void renderOverlays(RenderTarget main, float partial) {
        var client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        if (DigammaClientEffects.staticTicks() > 0) {
            var texture = client.getTextureManager().getTexture(NOISE);
            draw(
                    OVERLAY,
                    texture.getTextureView(),
                    main,
                    1,
                    0,
                    client.getWindow().getGuiScaledWidth() / 1280F,
                    client.getWindow().getGuiScaledHeight() / 2160F,
                    DigammaClientEffects.noiseOffset(),
                    texture.getSampler());
        }
        float vignette = DigammaClientEffects.vignetteAlpha(partial);
        if (vignette > 0)
            draw(
                    OVERLAY,
                    client.getTextureManager().getTexture(VIGNETTE).getTextureView(),
                    main,
                    vignette,
                    0,
                    1,
                    1,
                    0,
                    client.getTextureManager().getTexture(VIGNETTE).getSampler());
        float flash = DfcClientEffects.flashAlpha(partial);
        if (flash > 0)
            draw(
                    FLASH,
                    client.getTextureManager().getTexture(VIGNETTE).getTextureView(),
                    main,
                    flash,
                    1,
                    1,
                    1,
                    0,
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
    }

    public static void renderDose(RenderTarget main) {
        var client = Minecraft.getInstance();
        float dose = DigammaClientEffects.dose();
        if (client.level == null
                || client.player == null
                || dose == 0
                || HbmConfig.STORE.get(DfcContentConfig.SHADERS_DISABLED)) return;
        if (swap == null || swap.width != main.width || swap.height != main.height) {
            if (swap != null) swap.destroyBuffers();
            swap =
                    new TextureTarget(
                            "Digamma post swap",
                            main.width,
                            main.height,
                            GpuFormat.RGBA8_UNORM,
                            null);
        }
        draw(
                DOSE,
                main.getColorTextureView(),
                swap,
                dose,
                0,
                1,
                1,
                0,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
        draw(
                COPY,
                swap.getColorTextureView(),
                main,
                0,
                0,
                1,
                1,
                0,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
    }

    private static void draw(
            RenderPipeline pipeline,
            GpuTextureView input,
            RenderTarget output,
            float amount,
            float mode,
            float u,
            float v,
            float offset,
            GpuSampler sampler) {
        if (parameters == null)
            parameters =
                    new MappableRingBuffer(
                            () -> "Digamma post parameters",
                            GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE,
                            32);
        var buffer = parameters.currentBuffer();
        try (var mapped = buffer.map(false, true)) {
            Std140Builder.intoBuffer(mapped.data())
                    .putVec4(amount, mode, 0, 0)
                    .putVec4(u, v, offset, 0);
        }
        try (var pass =
                RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                                () -> "Digamma post",
                                output.getColorTextureView(),
                                Optional.empty(),
                                null,
                                OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DigammaPostParameters", buffer);
            pass.setUniform("InSampler", input, sampler);
            pass.draw(3, 1, 0, 0);
        }
        parameters.rotate();
    }
}
