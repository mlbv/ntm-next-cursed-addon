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
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.dfc.DfcContentConfig;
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

public final class TomPostEffects {
    private static final Identifier DUST = Identifier.parse("leafia:textures/dust.png");
    private static final Identifier DUST2 = Identifier.parse("leafia:textures/dust2.png");
    private static final BindGroupLayout PARAMETERS =
            BindGroupLayout.builder()
                    .withUniform("TomPostParameters", UniformType.UNIFORM_BUFFER)
                    .build();
    private static final RenderPipeline DUST_LAYER =
            pipeline(
                    "dust",
                    new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA));
    private static final RenderPipeline DESATURATE = pipeline("desaturate", null);
    private static final RenderPipeline COPY = pipeline("copy", null);
    private static TextureTarget swap;
    private static final MappableRingBuffer[] parameters = new MappableRingBuffer[6];

    private TomPostEffects() {}

    private static RenderPipeline pipeline(String name, BlendFunction blend) {
        return RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                .withLocation(Identifier.parse("leafia:pipeline/tom_" + name))
                .withVertexShader("core/screenquad")
                .withFragmentShader(Identifier.parse("leafia:post/tom_" + name))
                .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
                .withBindGroupLayout(PARAMETERS)
                .withCull(false)
                .withColorTargetState(
                        blend == null ? ColorTargetState.DEFAULT : new ColorTargetState(blend))
                .build();
    }

    public static void forEachPipeline(Consumer<RenderPipeline> consumer) {
        consumer.accept(DUST_LAYER);
        consumer.accept(DESATURATE);
        consumer.accept(COPY);
    }

    public static void close() {
        if (swap != null) {
            swap.destroyBuffers();
            swap = null;
        }
        for (int site = 0; site < parameters.length; site++) {
            if (parameters[site] != null) {
                parameters[site].close();
                parameters[site] = null;
            }
        }
    }

    public static void renderDust(RenderTarget main) {
        float intensity = TomClientEffects.intensity();
        if (intensity <= 0) return;
        double time = Math.floorMod(GameTime.now(), 2147483647L) / 1000D;
        layer(main, 0, DUST2, time, 30, .75F, .9F * intensity);
        layer(main, 1, DUST, time, 100, .75F, .6F * intensity);
        layer(main, 2, DUST2, time, 60, 1, .5F * intensity);
        layer(main, 3, DUST, time, 150, 1, .2F * intensity);
    }

    private static void layer(
            RenderTarget main,
            int site,
            Identifier texture,
            double time,
            double speed,
            float shade,
            float alpha) {
        var client = Minecraft.getInstance();
        speed /= 60;
        float u = Math.floorMod((long) (time * 60 * speed), 256) / 256F;
        float v = -Math.floorMod((long) (time * 40 * speed), 256) / 256F;
        draw(
                site,
                DUST_LAYER,
                client.getTextureManager().getTexture(texture).getTextureView(),
                main,
                shade,
                shade,
                shade,
                alpha,
                client.getWindow().getGuiScaledWidth() / 256F,
                client.getWindow().getGuiScaledHeight() / 256F,
                u,
                v,
                RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
    }

    public static void renderDesaturation(RenderTarget main) {
        float amount = TomClientEffects.intensity() / 2F;
        if (amount <= 0 || HbmConfig.STORE.get(DfcContentConfig.SHADERS_DISABLED)) return;
        if (swap == null || swap.width != main.width || swap.height != main.height) {
            if (swap != null) swap.destroyBuffers();
            swap =
                    new TextureTarget(
                            "Tom desaturation swap",
                            main.width,
                            main.height,
                            GpuFormat.RGBA8_UNORM,
                            null);
        }
        var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        draw(4, DESATURATE, main.getColorTextureView(), swap, amount, 0, 0, 0, 1, 1, 0, 0, sampler);
        draw(5, COPY, swap.getColorTextureView(), main, 0, 0, 0, 0, 1, 1, 0, 0, sampler);
    }

    private static void draw(
            int site,
            RenderPipeline pipeline,
            GpuTextureView input,
            RenderTarget output,
            float red,
            float green,
            float blue,
            float alpha,
            float width,
            float height,
            float u,
            float v,
            GpuSampler sampler) {
        var ring = parameters[site];
        if (ring == null)
            parameters[site] =
                    ring =
                            new MappableRingBuffer(
                                    () -> "Tom post parameters " + site,
                                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE,
                                    32);
        var buffer = ring.currentBuffer();
        try (var mapped = buffer.map(false, true)) {
            Std140Builder.intoBuffer(mapped.data())
                    .putVec4(red, green, blue, alpha)
                    .putVec4(width, height, u, v);
        }
        try (var pass =
                RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                                () -> "Tom post",
                                output.getColorTextureView(),
                                Optional.empty(),
                                null,
                                OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("TomPostParameters", buffer);
            pass.setUniform("InSampler", input, sampler);
            pass.draw(3, 1, 0, 0);
        }
        ring.rotate();
    }
}
