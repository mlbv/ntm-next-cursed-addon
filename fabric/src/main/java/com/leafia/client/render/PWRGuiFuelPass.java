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

import com.leafia.client.gui.PWRGuiDraw;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class PWRGuiFuelPass implements AutoCloseable {
    private final Projection projection = new Projection();
    private final ProjectionMatrixBuffer projectionBuffer =
            new ProjectionMatrixBuffer("PWR GUI items");
    private final SubmitNodeStorage submits = new SubmitNodeStorage();
    private @Nullable GpuTexture depth;
    private @Nullable GpuTextureView depthView;

    public void draw(PWRGuiFuel fuel, FeatureRenderDispatcher dispatcher, RenderTarget target) {
        var color = target.getColorTextureView();
        int width = color.getWidth(0), height = color.getHeight(0);
        int scale =
                Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.guiScale;
        var bounds = fuel.bounds();
        int left = Math.clamp(bounds.left() * scale, 0, width);
        int top = Math.clamp(bounds.top() * scale, 0, height);
        int right = Math.clamp(bounds.right() * scale, 0, width);
        int bottom = Math.clamp(bounds.bottom() * scale, 0, height);
        if (right == left || bottom == top) return;
        ensureDepth(width, height);
        var area = new RenderPass.RenderArea(left, height - bottom, right - left, bottom - top);
        var oldProjection = RenderSystem.getProjectionMatrixBuffer();
        var oldProjectionType = RenderSystem.getProjectionType();
        var oldLights = RenderSystem.getShaderLights();
        var oldScissor = new ScissorState(RenderSystem.getScissorStateForRenderTypeDraws());
        var oldColor = RenderSystem.outputColorTextureOverride;
        var oldDepth = RenderSystem.outputDepthTextureOverride;
        var item = fuel.item();
        var gui = item.pose();
        var pose = new PoseStack();
        pose.mulPose(
                new Matrix4f()
                        .m00(gui.m00())
                        .m01(gui.m01())
                        .m10(gui.m10())
                        .m11(gui.m11())
                        .m30(gui.m20())
                        .m31(gui.m21()));
        pose.translate(item.x() + 8, item.y() + 8, 0);
        pose.scale(16, -16, 16);
        try {
            projection.setupOrtho(-1000, 1000, (float) width / scale, (float) height / scale, true);
            RenderSystem.setProjectionMatrix(
                    projectionBuffer.getBuffer(projection), ProjectionType.ORTHOGRAPHIC);
            RenderSystem.enableScissorForRenderTypeDraws(
                    area.x(), area.y(), area.width(), area.height());
            ItemStackRenderState state = item.itemStackRenderState();
            Minecraft.getInstance()
                    .gameRenderer
                    .lighting()
                    .setupFor(state.usesBlockLight() ? Entry.ITEMS_3D : Entry.ITEMS_FLAT);
            state.submit(pose, submits, 15728880, OverlayTexture.NO_OVERLAY, 0);
            try (var pass =
                    RenderSystem.getDevice()
                            .createCommandEncoder()
                            .createRenderPass(
                                    () -> "PWR GUI item depth",
                                    color,
                                    Optional.empty(),
                                    depthView,
                                    OptionalDouble.of(0),
                                    area)) {}
            RenderSystem.outputColorTextureOverride = color;
            RenderSystem.outputDepthTextureOverride = depthView;
            dispatcher.renderAllFeatures(submits);
        } finally {
            RenderSystem.outputColorTextureOverride = oldColor;
            RenderSystem.outputDepthTextureOverride = oldDepth;
            RenderSystem.setProjectionMatrix(oldProjection, oldProjectionType);
            RenderSystem.setShaderLights(oldLights);
            if (oldScissor.enabled())
                RenderSystem.enableScissorForRenderTypeDraws(
                        oldScissor.x(), oldScissor.y(), oldScissor.width(), oldScissor.height());
            else RenderSystem.disableScissorForRenderTypeDraws();
        }
    }

    public static void ordinary(
            List<?> draws,
            StagedVertexBuffer vertices,
            Supplier<String> label,
            RenderTarget target,
            GpuBufferSlice transforms,
            int start,
            int end) {
        if (start == end) return;
        var depth = target.useDepth ? target.getDepthTextureView() : null;
        try (var pass =
                RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                                label,
                                target.getColorTextureView(),
                                Optional.empty(),
                                depth,
                                OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            for (int i = start; i < end; i++) execute((PWRGuiDraw) draws.get(i), vertices, pass);
        }
    }

    private static void execute(PWRGuiDraw draw, StagedVertexBuffer vertices, RenderPass pass) {
        var info = vertices.getExecuteInfo(draw.draw());
        if (info == null) return;
        pass.setPipeline(draw.pipeline());
        pass.setVertexBuffer(0, info.vertexBuffer().slice());
        var scissor = draw.scissorArea();
        if (scissor != null) {
            var window = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState;
            int scale = window.guiScale;
            int left = scissor.left() * scale, top = scissor.top() * scale;
            int right = Math.min(scissor.right() * scale, window.width);
            int bottom = Math.min(scissor.bottom() * scale, window.height);
            pass.enableScissor(
                    left,
                    window.height - bottom,
                    Math.max(0, right - left),
                    Math.max(0, bottom - top));
        } else pass.disableScissor();
        var textures = draw.textureSetup();
        if (textures.texure0() != null)
            pass.bindTexture("Sampler0", textures.texure0(), textures.sampler0());
        if (textures.texure1() != null)
            pass.bindTexture("Sampler1", textures.texure1(), textures.sampler1());
        if (textures.texure2() != null)
            pass.bindTexture("Sampler2", textures.texure2(), textures.sampler2());
        pass.setIndexBuffer(info.indexBuffer(), info.indexType());
        pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
    }

    private void ensureDepth(int width, int height) {
        if (depth != null && depth.getWidth(0) == width && depth.getHeight(0) == height) return;
        releaseDepth();
        depth =
                RenderSystem.getDevice()
                        .createTexture(
                                "PWR GUI depth",
                                GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_COPY_SRC,
                                GpuFormat.D32_FLOAT,
                                width,
                                height,
                                1,
                                1);
        depthView = RenderSystem.getDevice().createTextureView(depth);
    }

    public void releaseDepth() {
        if (depth != null) {
            depthView.close();
            depth.close();
            depthView = null;
            depth = null;
        }
    }

    @Override
    public void close() {
        releaseDepth();
        projectionBuffer.close();
    }
}
