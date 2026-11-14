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

import com.hbm.client.render.BeamRenderTypes;
import com.hbm.client.render.HybridBlockEntityRenderState;
import com.hbm.render.util.Vertices;
import com.leafia.blockentity.machine.SpinnyLightBlockEntity;
import com.leafia.blocks.machine.SpinnyLightBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;

public final class SpinnyLightRenderer
        implements BlockEntityRenderer<SpinnyLightBlockEntity, SpinnyLightRenderer.State> {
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
    public AABB getRenderBoundingBox(SpinnyLightBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(10);
    }

    @Override
    public void extractRenderState(
            SpinnyLightBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.facing = entity.getBlockState().getValue(SpinnyLightBlock.FACING);
        state.powered = entity.getBlockState().getValue(SpinnyLightBlock.POWERED);
        state.angle = SpinnyLightMeshes.angle(state.powered, entity.animationStart(), partial);
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(entity.getLevel());
        state.rotorColor = SpinnyLightMeshes.color(entity.color(), 1);
        state.domeColor =
                SpinnyLightMeshes.squaredColor(entity.color(), state.powered ? 1 : .61F, false);
        state.coneColor = SpinnyLightMeshes.squaredColor(entity.color(), 1, true);
        state.parts = SpinnyLightMeshes.parts();
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        var parts = state.parts;
        int light = state.powered ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords;
        poses.pushPose();
        poses.mulPose(SpinnyLightMeshes.pose(state.facing));
        if (!state.retained) {
            poses.pushPose();
            poses.mulPose((Quaternionfc) Axis.YP.rotationDegrees(state.angle));
            collector
                    .order(0)
                    .submitCustomGeometry(
                            poses,
                            RenderTypes.entityCutoutCull(SpinnyLightMeshes.TEXTURE),
                            (pose, buffer) ->
                                    parts.model()
                                            .renderPart(
                                                    pose,
                                                    buffer,
                                                    light,
                                                    state.rotorColor,
                                                    parts.rotor()));
            poses.popPose();
        }
        if (state.powered && !state.retained)
            collector
                    .order(1)
                    .submitCustomGeometry(
                            poses,
                            BeamRenderTypes.ADDITIVE,
                            (pose, buffer) -> {
                                float[] vertices = parts.model().groups[parts.dome()].quads(true);
                                for (int at = 0; at < vertices.length; at += 8)
                                    Vertices.emit(
                                            buffer,
                                            pose,
                                            vertices[at],
                                            vertices[at + 1],
                                            vertices[at + 2],
                                            state.domeColor);
                            });
        if (!state.powered)
            collector
                    .order(1)
                    .submitCustomGeometry(
                            poses,
                            SpinnyLightRenderTypes.OFF,
                            (pose, buffer) ->
                                    parts.model()
                                            .renderPart(
                                                    pose,
                                                    buffer,
                                                    light,
                                                    state.domeColor,
                                                    parts.dome()));
        if (state.powered && !state.retained) {
            poses.mulPose((Quaternionfc) Axis.YP.rotationDegrees(state.angle));
            collector
                    .order(2)
                    .submitCustomGeometry(
                            poses,
                            BeamRenderTypes.ADDITIVE,
                            (pose, buffer) -> {
                                var vertices = SpinnyLightMeshes.coneVertices();
                                for (int at = 0; at < vertices.length; at += 4)
                                    Vertices.emit(
                                            buffer,
                                            pose,
                                            vertices[at],
                                            vertices[at + 1],
                                            vertices[at + 2],
                                            vertices[at + 3] > 0 ? state.coneColor : 0);
                            });
        }
        poses.popPose();
    }

    public static final class State extends HybridBlockEntityRenderState {
        Direction facing;
        boolean powered, retained;
        float angle;
        int rotorColor, domeColor, coneColor;
        SpinnyLightMeshes.Parts parts;
    }
}
