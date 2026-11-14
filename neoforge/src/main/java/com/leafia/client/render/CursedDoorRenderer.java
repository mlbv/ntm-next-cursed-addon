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

import com.hbm.client.render.DoorGenericRenderer;
import com.leafia.blockentity.CursedDoorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;

public final class CursedDoorRenderer
        implements BlockEntityRenderer<CursedDoorBlockEntity, CursedDoorRenderer.State>,
                ConcurrentRenderStateExtraction {
    private final DoorGenericRenderer door = new DoorGenericRenderer();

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
        return door.getViewDistance();
    }

    @Override
    public AABB getRenderBoundingBox(CursedDoorBlockEntity entity) {
        return door.getRenderBoundingBox(entity);
    }

    @Override
    public void extractRenderState(
            CursedDoorBlockEntity entity,
            State state,
            float partialTicks,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(
                entity, state, partialTicks, camera, breakProgress);
        door.extractRenderState(entity, state.door, partialTicks, camera, breakProgress);
        state.large = CrimsonDoors.of(entity.getDoorType()).large;
        state.lamp = entity.phase;
    }

    @Override
    public void submit(
            State state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState camera) {
        door.submit(state.door, poseStack, collector, camera);
        var mesh = CrimsonDoorMeshes.mesh(state.large);
        int group = mesh.partId("Light");
        poseStack.pushPose();
        poseStack.translate(.5D, 0D, .5D);
        poseStack.mulPose((Quaternionfc) Axis.YP.rotationDegrees(state.door.door.facingYaw()));
        collector.submitCustomGeometry(
                poseStack,
                CursedDoorRenderTypes.lamp(state.lamp),
                (pose, buffer) ->
                        mesh.renderPart(pose, buffer, LightCoordsUtil.FULL_BRIGHT, -1, group));
        poseStack.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        final DoorGenericRenderer.State door = new DoorGenericRenderer.State();
        boolean large;
        byte lamp;
    }
}
