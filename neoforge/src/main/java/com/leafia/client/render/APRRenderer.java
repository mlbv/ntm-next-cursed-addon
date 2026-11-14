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
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blockentity.machine.apr.APRFunnelPoses;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class APRRenderer
        implements BlockEntityRenderer<APRCoreBlockEntity, APRRenderer.State>,
                ConcurrentRenderStateExtraction {
    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(APRCoreBlockEntity core) {
        return APRMeshes.bounds(core);
    }

    @Override
    public void extractRenderState(
            APRCoreBlockEntity core,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(core, state, partial, camera, crumbling);
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(core.getLevel());
        state.assembled = core.assembled();
        state.parts = APRMeshes.parts();
        APRFunnelPoses.write(
                state.heading, state.funnels, core.previousControl(), core.control(), partial);
        if (state.radii != core.chamberRadii()) {
            state.radii = core.chamberRadii();
            state.cells = APRMeshes.previewCells(core);
        }
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.retained) return;
        for (var funnel : state.funnels) {
            pose.pushPose();
            pose.mulPose(funnel);
            collector.submitCustomGeometry(
                    pose,
                    RenderTypes.entityCutoutCull(APRMeshes.TEXTURE),
                    (matrix, buffer) ->
                            state.parts
                                    .model()
                                    .renderPart(
                                            matrix,
                                            buffer,
                                            state.lightCoords,
                                            -1,
                                            state.parts.funnel()));
            pose.popPose();
        }
        if (!state.assembled)
            for (int role = 0; role < state.cells.length; role++)
                if (state.cells[role].length != 0) {
                    var cells = state.cells[role];
                    collector.submitCustomGeometry(
                            pose,
                            APRRenderTypes.preview(role),
                            (matrix, buffer) -> {
                                for (long cell : cells)
                                    APRMeshes.previewCube(matrix, buffer, BlockPos.of(cell));
                            });
                }
    }

    public static final class State extends HybridBlockEntityRenderState {
        boolean retained, assembled;
        APRMeshes.Parts parts;
        int[] radii;
        long[][] cells = new long[10][0];
        final Matrix4f heading = new Matrix4f();
        final Matrix4f[] funnels = new Matrix4f[APRFunnelPoses.COUNT];

        State() {
            for (int index = 0; index < funnels.length; index++) funnels[index] = new Matrix4f();
        }
    }
}
