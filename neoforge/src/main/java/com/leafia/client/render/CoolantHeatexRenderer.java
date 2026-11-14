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

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.leafia.blockentity.machine.CoolantHeatexBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;

public final class CoolantHeatexRenderer
        implements BlockEntityRenderer<CoolantHeatexBlockEntity, CoolantHeatexRenderer.State>,
                ConcurrentRenderStateExtraction {
    public CoolantHeatexRenderer(BlockEntityRendererProvider.Context context) {}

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
    public AABB getRenderBoundingBox(CoolantHeatexBlockEntity entity) {
        var position = entity.getBlockPos();
        return new AABB(
                position.getX() - 3,
                position.getY(),
                position.getZ() - 3,
                position.getX() + 4,
                position.getY() + 3,
                position.getZ() + 4);
    }

    @Override
    public void extractRenderState(
            CoolantHeatexBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, breaking);
        state.parts = CoolantHeatexMeshes.parts();
        state.yaw =
                CoolantHeatexMeshes.yaw(
                        entity.getBlockState().getValue(MultiblockCoreBlock.FACING));
        state.rotation = Mth.lerp(partial, entity.lastSpin, entity.spin);
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose((Quaternionfc) Axis.YP.rotationDegrees(state.yaw));
        fan(state, pose, collector, state.parts.fan1(), state.rotation);
        fan(state, pose, collector, state.parts.fan2(), -state.rotation);
        pose.popPose();
    }

    private static void fan(
            State state, PoseStack pose, SubmitNodeCollector collector, int group, float rotation) {
        pose.pushPose();
        pose.translate(0, 1.5, 0);
        pose.mulPose((Quaternionfc) Axis.XP.rotationDegrees(rotation));
        pose.translate(0, -1.5, 0);
        collector.submitCustomGeometry(
                pose,
                RenderTypes.entityCutout(CoolantHeatexMeshes.TEXTURE),
                (matrix, buffer) ->
                        state.parts
                                .mesh()
                                .renderPart(matrix, buffer, state.lightCoords, -1, group));
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        public CoolantHeatexMeshes.Parts parts;
        public float yaw, rotation;
    }
}
