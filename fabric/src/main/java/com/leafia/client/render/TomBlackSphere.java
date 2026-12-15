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

import com.hbm.client.model.Meshes;
import com.hbm.client.render.WorldRenderPipeline;
import com.leafia.world.CursedWorldClientConfig;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;

public final class TomBlackSphere {
    private static final Identifier MODEL = Identifier.parse("hbm:models/sphere_ruv.obj");
    private static final Identifier SOLID = Identifier.parse("leafia:textures/solid.png");
    private static final RenderPipeline PIPELINE =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/tom_black_sphere"))
                            .withVertexShader(Identifier.parse("hbm:core/entity_nofog"))
                            .withFragmentShader(Identifier.parse("hbm:core/entity_nofog"))
                            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                            .withShaderDefine("EMISSIVE")
                            .withShaderDefine("NO_OVERLAY")
                            .withShaderDefine("NO_CARDINAL_LIGHTING")
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withDepthStencilState(DepthStencilState.DEFAULT)
                            .withCull(true));
    private static GpuBuffer vertices;
    private static int indexCount;

    private TomBlackSphere() {}

    public static void forEachPipeline(Consumer<RenderPipeline> consumer) {
        consumer.accept(PIPELINE);
    }

    public static void close() {
        if (vertices != null) {
            vertices.close();
            vertices = null;
        }
        indexCount = 0;
    }

    public static void addPass(FrameGraphBuilder frame, LevelTargetBundle targets) {
        var client = Minecraft.getInstance();
        if (client.level == null || client.player == null || !CursedWorldClientConfig.schizoMode())
            return;
        var pass = frame.addPass("Cursed black sky sphere");
        var target = pass.readsAndWrites(targets.main);
        targets.main = target;
        pass.executes(() -> draw(target.get()));
    }

    private static void draw(RenderTarget target) {
        if (vertices == null) upload();
        var transforms =
                RenderSystem.getDynamicUniforms()
                        .writeTransform(new Matrix4f(RenderSystem.getModelViewStack()).scale(-400));
        var texture = Minecraft.getInstance().getTextureManager().getTexture(SOLID);
        var indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        var indexBuffer = indices.getBuffer(indexCount);
        try (var pass =
                RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                                () -> "Cursed black sky sphere",
                                target.getColorTextureView(),
                                Optional.empty(),
                                target.getDepthTextureView(),
                                OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(PIPELINE));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
            pass.setVertexBuffer(0, vertices.slice());
            pass.setIndexBuffer(indexBuffer, indices.type());
            pass.drawIndexed(indexCount, 1, 0, 0, 0);
        }
    }

    private static void upload() {
        var model = Meshes.load(MODEL);
        int vertexCount = 0;
        for (var group : model.groups) vertexCount += group.quads(true).length / 8;
        try (var bytes =
                ByteBufferBuilder.exactlySized(
                        vertexCount * DefaultVertexFormat.ENTITY.getVertexSize())) {
            var builder =
                    new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.ENTITY);
            model.render(new PoseStack().last(), builder, LightCoordsUtil.FULL_BRIGHT, 0xff000000);
            try (MeshData mesh = builder.buildOrThrow()) {
                vertices =
                        RenderSystem.getDevice()
                                .createBuffer(
                                        () -> "Cursed black sky sphere",
                                        GpuBuffer.USAGE_VERTEX,
                                        mesh.vertexBuffer());
            }
        }
        indexCount = vertexCount / 4 * 6;
    }
}
