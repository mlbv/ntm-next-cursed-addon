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
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class DfcPostEffects {
    private static final BindGroupLayout PARAMETERS =
            BindGroupLayout.builder()
                    .withUniform("DfcPostParameters", UniformType.UNIFORM_BUFFER)
                    .build();
    private static final RenderPipeline BLOOM = pipeline("bloom"), BLUR = pipeline("circular_blur");
    private static TextureTarget swap;
    private static MappableRingBuffer parameters;

    private DfcPostEffects() {}

    private static RenderPipeline pipeline(String name) {
        return RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                .withLocation(Identifier.parse("leafia:pipeline/dfc_post_" + name))
                .withVertexShader("core/screenquad")
                .withFragmentShader(Identifier.parse("leafia:post/dfc_" + name))
                .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
                .withBindGroupLayout(PARAMETERS)
                .withColorTargetState(ColorTargetState.DEFAULT)
                .withCull(false)
                .build();
    }

    public static void forEachPipeline(Consumer<RenderPipeline> consumer) {
        consumer.accept(BLOOM);
        consumer.accept(BLUR);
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

    public static void render(RenderTarget main) {
        if (Minecraft.getInstance().level == null
                || HbmConfig.STORE.get(DfcContentConfig.SHADERS_DISABLED)
                || DfcCameraEffects.blur == 0 && DfcCameraEffects.bloom == 0) return;
        if (swap == null || swap.width != main.width || swap.height != main.height) {
            if (swap != null) swap.destroyBuffers();
            swap =
                    new TextureTarget(
                            "Cursed nuclear post swap",
                            main.width,
                            main.height,
                            GpuFormat.RGBA8_UNORM,
                            null);
        }
        if (parameters == null)
            parameters =
                    new MappableRingBuffer(
                            () -> "Cursed nuclear post parameters",
                            GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE,
                            16);
        var values = parameters.currentBuffer();
        try (var mapped = values.map(false, true)) {
            Std140Builder.intoBuffer(mapped.data())
                    .putVec4(
                            DfcCameraEffects.bloom, DfcCameraEffects.blur, main.width, main.height);
        }
        pass(BLOOM, main, swap, values);
        pass(BLUR, swap, main, values);
        parameters.rotate();
    }

    private static void pass(
            RenderPipeline pipeline, RenderTarget input, RenderTarget output, GpuBuffer values) {
        try (var pass =
                RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                                () -> "Cursed nuclear post",
                                output.getColorTextureView(),
                                Optional.empty(),
                                null,
                                OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DfcPostParameters", values);
            pass.setUniform(
                    "InSampler",
                    input.getColorTextureView(),
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            pass.draw(3, 1, 0, 0);
        }
    }
}
