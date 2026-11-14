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
import com.leafia.blockentity.machine.WindTurbineBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;

public final class WindTurbineRenderer
        implements BlockEntityRenderer<WindTurbineBlockEntity, WindTurbineRenderer.State>,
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
        return 512;
    }

    @Override
    public AABB getRenderBoundingBox(WindTurbineBlockEntity entity) {
        return WindTurbineMeshes.bounds(entity);
    }

    @Override
    public void extractRenderState(
            WindTurbineBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(entity.getLevel());
        state.angle = WindTurbineMeshes.angle(entity, partial);
        state.parts = WindTurbineMeshes.parts();
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.retained) return;
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose((Quaternionfc) Axis.YN.rotationDegrees(state.angle));
        collector.submitCustomGeometry(
                pose,
                RenderTypes.entityCutoutCull(WindTurbineMeshes.TEXTURE),
                (matrix, buffer) ->
                        state.parts
                                .model()
                                .renderPart(
                                        matrix,
                                        buffer,
                                        state.lightCoords,
                                        -1,
                                        state.parts.blades()));
        pose.popPose();
    }

    public static final class State extends HybridBlockEntityRenderState {
        boolean retained;
        float angle;
        WindTurbineMeshes.Parts parts;
    }
}
