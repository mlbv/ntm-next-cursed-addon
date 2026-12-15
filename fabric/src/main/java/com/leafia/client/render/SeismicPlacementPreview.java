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
import com.hbm.render.util.Vertices;
import com.hbm.util.GameTime;
import com.leafia.client.SeismicClientState;
import com.leafia.client.SeismicPresentation;
import com.leafia.handler.seismic.StructuralIntegrity;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class SeismicPlacementPreview {
    public static final RenderPipeline PIPELINE =
            RenderPipeline.builder(ParticleRenderTypes.MATRICES_NO_FOG_SNIPPET)
                    .withLocation(Identifier.parse("leafia:pipeline/structural_integrity_preview"))
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINES)
                    .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withDepthStencilState(
                            new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
                    .withCull(false)
                    .build();
    private static final RenderType TYPE =
            RenderType.create(
                    "leafia_structural_integrity_preview",
                    RenderSetup.builder(PIPELINE).createRenderSetup());

    private SeismicPlacementPreview() {}

    public static void submit(CameraRenderState camera, SubmitNodeCollector collector) {
        var client = Minecraft.getInstance();
        if (client.level == null
                || client.player == null
                || (!SeismicClientState.automatic() && SeismicClientState.value() <= 0)) return;
        var stack = client.player.getMainHandItem();
        if (!(stack.getItem() instanceof BlockItem)
                || !(client.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos position = hit.getBlockPos().relative(hit.getDirection());
        var simulation =
                StructuralIntegrity.simulate(
                        client.level, position, SeismicPresentation.heldState(stack));
        if (simulation == null) return;
        draw(position, simulation.maxRatio(), GameTime.now(), camera, collector);
    }

    public static void draw(
            BlockPos position,
            double maxRatio,
            long time,
            CameraRenderState camera,
            SubmitNodeCollector collector) {
        var pose = new PoseStack();
        pose.translate(
                position.getX() + .5 - camera.pos.x,
                position.getY() + .5 - camera.pos.y,
                position.getZ() + .5 - camera.pos.z);
        double offset = Math.floorMod(time, 1000L) / 1000D, ratio = 1 - maxRatio;
        if (maxRatio < 1) {
            box(pose, collector, ratio, .75, .75F);
            double pulse = offset / .75;
            if (pulse <= 1)
                box(
                        pose,
                        collector,
                        ratio,
                        .75 + pulse * .15,
                        (float) Math.pow(.5 - pulse / 2, 1.5));
        } else {
            double sine = Math.max(Math.sin(offset * Math.PI / .75), 0);
            box(pose, collector, ratio, .75 + .1 * (float) sine, .75F);
        }
    }

    private static void box(
            PoseStack pose,
            SubmitNodeCollector collector,
            double ratio,
            double scale,
            float alpha) {
        pose.pushPose();
        pose.scale((float) scale, (float) scale, (float) scale);
        collector
                .order(1000)
                .submitCustomGeometry(
                        pose,
                        TYPE,
                        (matrix, buffer) -> {
                            int white = ARGB.colorFromFloat(alpha, 1, 1, 1),
                                    red = ARGB.colorFromFloat(alpha, 1, 0, 0);
                            square(matrix, buffer, -.5, ratio <= 0 ? red : white);
                            for (int xo = -1; xo <= 1; xo += 2)
                                for (int zo = -1; zo <= 1; zo += 2) {
                                    if (ratio > 0) {
                                        side(
                                                matrix,
                                                buffer,
                                                -xo / 2D,
                                                -zo / 2D,
                                                -.5,
                                                -.5 + ratio,
                                                white);
                                        side(
                                                matrix,
                                                buffer,
                                                xo / 2D,
                                                -zo / 2D,
                                                -.5,
                                                -.5 + ratio,
                                                white);
                                        side(
                                                matrix,
                                                buffer,
                                                -xo / 2D,
                                                zo / 2D,
                                                -.5,
                                                -.5 + ratio,
                                                white);
                                        side(
                                                matrix,
                                                buffer,
                                                xo / 2D,
                                                zo / 2D,
                                                -.5,
                                                -.5 + ratio,
                                                white);
                                    }
                                    if (ratio < 1) {
                                        side(
                                                matrix,
                                                buffer,
                                                -xo / 2D,
                                                -zo / 2D,
                                                -.5 + ratio,
                                                .5,
                                                red);
                                        side(
                                                matrix,
                                                buffer,
                                                xo / 2D,
                                                -zo / 2D,
                                                -.5 + ratio,
                                                .5,
                                                red);
                                        side(
                                                matrix,
                                                buffer,
                                                -xo / 2D,
                                                zo / 2D,
                                                -.5 + ratio,
                                                .5,
                                                red);
                                        side(
                                                matrix,
                                                buffer,
                                                xo / 2D,
                                                zo / 2D,
                                                -.5 + ratio,
                                                .5,
                                                red);
                                    }
                                }
                            square(matrix, buffer, .5, ratio >= 1 ? white : red);
                        });
        pose.popPose();
    }

    private static void square(PoseStack.Pose pose, VertexConsumer output, double y, int color) {
        vertex(pose, output, -.5, y, -.5, color);
        vertex(pose, output, .5, y, -.5, color);
        vertex(pose, output, .5, y, -.5, color);
        vertex(pose, output, .5, y, .5, color);
        vertex(pose, output, .5, y, .5, color);
        vertex(pose, output, -.5, y, .5, color);
        vertex(pose, output, -.5, y, .5, color);
        vertex(pose, output, -.5, y, -.5, color);
    }

    private static void side(
            PoseStack.Pose pose,
            VertexConsumer output,
            double x,
            double z,
            double bottom,
            double top,
            int color) {
        vertex(pose, output, x, bottom, z, color);
        vertex(pose, output, x, top, z, color);
    }

    private static void vertex(
            PoseStack.Pose pose, VertexConsumer output, double x, double y, double z, int color) {
        Vertices.emit(output, pose, (float) x, (float) y, (float) z, color);
    }
}
