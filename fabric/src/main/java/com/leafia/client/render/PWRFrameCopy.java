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

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.lwjgl.system.MemoryUtil;

final class PWRFrameCopy implements AutoCloseable {
    private static final BindGroupLayout PARAMETERS =
            BindGroupLayout.builder()
                    .withUniform("InSampler", UniformType.COMBINED_IMAGE_SAMPLER)
                    .withUniform("PWRFrameRect", UniformType.UNIFORM_BUFFER)
                    .build();
    private static final RenderPipeline PIPELINE =
            RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                    .withLocation(Identifier.parse("leafia:pipeline/pwr_frame_copy"))
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(Identifier.parse("leafia:post/pwr_frame_copy"))
                    .withBindGroupLayout(PARAMETERS)
                    .withColorTargetState(ColorTargetState.DEFAULT)
                    .withCull(false)
                    .build();
    private final GpuTextureView sourceView;
    private final GpuTextureView[] targetViews;
    private final GpuBuffer uniforms;
    private final GpuBufferSlice[] rectangles;
    private final long bytesPerCopy;

    PWRFrameCopy(TextureAtlasSprite sprite, GpuTexture target) {
        var device = RenderSystem.getDevice();
        var atlas =
                (TextureAtlas)
                        Minecraft.getInstance()
                                .getTextureManager()
                                .getTexture(sprite.atlasLocation());
        var source = atlas.getTexture();
        int mips = target.getMipLevels();
        sourceView = device.createTextureView(source);
        targetViews = new GpuTextureView[mips];
        rectangles = new GpuBufferSlice[mips];
        int stride =
                Mth.roundToward(32, device.getDeviceInfo().limits().minUniformOffsetAlignment());
        var data = MemoryUtil.memAlloc(stride * mips);
        int x = Math.round(sprite.getU0() * source.getWidth(0)),
                y = Math.round(sprite.getV0() * source.getHeight(0));
        long bytes = 0;
        try {
            for (int mip = 0; mip < mips; mip++) {
                targetViews[mip] = device.createTextureView(target, mip, 1);
                int width = target.getWidth(mip), height = target.getHeight(mip);
                Std140Builder.intoBuffer(MemoryUtil.memSlice(data, mip * stride, 32))
                        .putVec4(
                                (float) (x >> mip) / source.getWidth(mip),
                                (float) (y >> mip) / source.getHeight(mip),
                                (float) width / source.getWidth(mip),
                                (float) height / source.getHeight(mip))
                        .putVec4(mip, 0, 0, 0);
                bytes += width * (long) height * 4;
            }
            uniforms =
                    device.createBuffer(
                            () -> "PWR repeat frame rectangles", GpuBuffer.USAGE_UNIFORM, data);
        } finally {
            MemoryUtil.memFree(data);
        }
        for (int mip = 0; mip < mips; mip++) rectangles[mip] = uniforms.slice(mip * stride, 32);
        bytesPerCopy = bytes;
    }

    static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        registrar.accept(PIPELINE);
    }

    long bytesPerCopy() {
        return bytesPerCopy;
    }

    void copy() {
        for (int mip = 0; mip < targetViews.length; mip++)
            try (var pass =
                    RenderSystem.getDevice()
                            .createCommandEncoder()
                            .createRenderPass(
                                    () -> "PWR current repeat frame",
                                    targetViews[mip],
                                    Optional.empty())) {
                pass.setPipeline(RenderSystem.getCompiledPipeline(PIPELINE));
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("PWRFrameRect", rectangles[mip]);
                pass.setUniform(
                        "InSampler",
                        sourceView,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, true));
                pass.draw(3, 1, 0, 0);
            }
    }

    @Override
    public void close() {
        sourceView.close();
        for (var view : targetViews) view.close();
        uniforms.close();
    }
}
