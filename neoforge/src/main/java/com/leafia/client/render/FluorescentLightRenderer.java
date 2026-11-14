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
import com.leafia.blockentity.FluorescentLightBlockEntity;
import com.leafia.blocks.generic.FluorescentLightBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class FluorescentLightRenderer
        implements BlockEntityRenderer<
                FluorescentLightBlockEntity, FluorescentLightRenderer.State> {
    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(FluorescentLightBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(1);
    }

    @Override
    public void extractRenderState(
            FluorescentLightBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(entity.getLevel());
        state.facing = entity.getBlockState().getValue(FluorescentLightBlock.FACING);
        state.parts = FluorescentLightMeshes.parts();
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.retained) return;
        pose.pushPose();
        pose.mulPose(FluorescentLightMeshes.pose(state.facing));
        collector.submitCustomGeometry(
                pose,
                FluorescentLightRenderTypes.base(),
                (frame, buffer) ->
                        state.parts
                                .mesh()
                                .renderPart(
                                        frame, buffer, state.lightCoords, -1, state.parts.base()));
        pose.popPose();
    }

    public static final class State extends HybridBlockEntityRenderState {
        boolean retained;
        Direction facing;
        FluorescentLightMeshes.Parts parts;
    }
}
