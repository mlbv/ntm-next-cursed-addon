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
import com.hbm.render.util.Vertices;
import com.leafia.entity.effect.RainbowEntity;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionfc;

public final class RainbowRenderer extends EntityRenderer<RainbowEntity, RainbowRenderer.State>
        implements ConcurrentRenderStateExtraction {
    public static final RenderPipeline PIPELINE =
            WorldRenderPipeline.of(
                    RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withLocation(Identifier.parse("leafia:pipeline/rainbow"))
                            .withVertexShader("core/rendertype_lightning")
                            .withFragmentShader("core/rendertype_lightning")
                            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                            .withDepthStencilState(DepthStencilState.DEFAULT)
                            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withCull(false));
    private static final RenderType TYPE =
            RenderType.create("leafia_rainbow", RenderSetup.builder(PIPELINE).createRenderSetup());

    public RainbowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RainbowEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = entity.getYRot();
        state.pitch = entity.getXRot();
        state.flags = entity.colorFlags();
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotate((Quaternionfc) Axis.YP.rotationDegrees(state.yaw));
        pose.rotate((Quaternionfc) Axis.XP.rotationDegrees(-state.pitch));
        int flags = state.flags;
        collector.submitCustomGeometry(
                pose,
                TYPE,
                (matrix, buffer) -> {
                    for (int shell = 0; shell < 9; shell++) {
                        var vertices = RainbowGeometry.VERTICES[shell];
                        int color = RainbowGeometry.color(flags, shell);
                        for (int v = 0; v < vertices.length; v += 3)
                            Vertices.emit(
                                    buffer,
                                    matrix,
                                    vertices[v],
                                    vertices[v + 1],
                                    vertices[v + 2],
                                    color);
                    }
                });
        pose.popPose();
    }

    public static final class State extends EntityRenderState {
        public float yaw, pitch;
        public int flags;
    }
}
