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

import com.hbm.client.render.HybridBlockEntityRenderState;
import com.hbm.render.util.Vertices;
import com.leafia.blockentity.DebugBlackholeBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class DebugBlackholeRenderer
        implements BlockEntityRenderer<DebugBlackholeBlockEntity, DebugBlackholeRenderer.State> {
    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(DebugBlackholeBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(12);
    }

    @Override
    public void extractRenderState(
            DebugBlackholeBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(entity.getLevel());
        state.parts = DebugBlackholeMeshes.parts();
        for (int i = 0; i < 3; i++) state.lenses[i] = DebugBlackholeMeshes.lensPose(i);
        state.inner = DebugBlackholeMeshes.diskPose(false);
        state.outer = DebugBlackholeMeshes.diskPose(true);
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.retained) return;
        var parts = state.parts;
        for (var lens : state.lenses) {
            pose.pushPose();
            pose.mulPose(lens);
            collector.submitCustomGeometry(
                    pose,
                    parts.lensType(),
                    (frame, buffer) ->
                            parts.mesh()
                                    .renderPart(
                                            frame,
                                            buffer,
                                            LightCoordsUtil.FULL_BRIGHT,
                                            -1,
                                            parts.lens()));
            pose.popPose();
        }
        pose.pushPose();
        pose.translate(.5, .5, .5);
        collector.submitCustomGeometry(
                pose,
                parts.beamType(),
                (frame, buffer) -> {
                    var vertices = parts.beamVertices();
                    var colors = parts.beamColors();
                    for (int i = 0; i < colors.length; i++) {
                        int at = i * 8;
                        Vertices.emit(
                                buffer,
                                frame,
                                vertices[at],
                                vertices[at + 1],
                                vertices[at + 2],
                                colors[i],
                                vertices[at + 3],
                                vertices[at + 4],
                                LightCoordsUtil.FULL_BRIGHT,
                                vertices[at + 5],
                                vertices[at + 6],
                                vertices[at + 7]);
                    }
                });
        pose.popPose();
        pose.pushPose();
        pose.mulPose(state.outer);
        collector.submitCustomGeometry(
                pose,
                parts.outerType(),
                (frame, buffer) ->
                        parts.mesh()
                                .renderPart(
                                        frame,
                                        buffer,
                                        LightCoordsUtil.FULL_BRIGHT,
                                        -1,
                                        parts.outer()));
        pose.popPose();
        pose.pushPose();
        pose.mulPose(state.inner);
        collector.submitCustomGeometry(
                pose,
                parts.innerType(),
                (frame, buffer) ->
                        parts.mesh()
                                .renderPart(
                                        frame,
                                        buffer,
                                        LightCoordsUtil.FULL_BRIGHT,
                                        -1,
                                        parts.inner()));
        pose.popPose();
    }

    public static final class State extends HybridBlockEntityRenderState {
        boolean retained;
        DebugBlackholeMeshes.Parts parts;
        final Matrix4f[] lenses = new Matrix4f[3];
        Matrix4f inner, outer;
    }
}
