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

import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.hbm.blocks.network.FluidPipeBlock;
import com.leafia.blockentity.network.DuctGaugeBlockEntity;
import com.leafia.blockentity.network.DuctValveBlockEntity;
import com.leafia.blocks.network.DuctGaugeBlock;
import com.leafia.blocks.network.DuctValveBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class DuctEquipmentRenderer<T extends BlockEntity>
        implements BlockEntityRenderer<T, DuctEquipmentRenderer.State>,
                ConcurrentRenderStateExtraction {
    public DuctEquipmentRenderer(BlockEntityRendererProvider.Context context) {}

    public static DuctEquipmentMeshes.Kind kind(BlockEntity entity) {
        return entity.getBlockState().getBlock() instanceof DuctGaugeBlock
                ? DuctEquipmentMeshes.Kind.GAUGE
                : ((DuctValveBlock) entity.getBlockState().getBlock()).redstone()
                        ? DuctEquipmentMeshes.Kind.REDSTONE_VALVE
                        : DuctEquipmentMeshes.Kind.VALVE;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            T entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, breaking);
        state.parts = DuctEquipmentMeshes.parts(kind(entity));
        DuctEquipmentPoses.local(state.pose.identity(), entity.getBlockState());
        state.color =
                FluidPipeTintData.colorFor(
                        FluidPipeBlock.pipeFluidAt(entity.getLevel(), entity.getBlockPos()));
        state.angle =
                entity instanceof DuctGaugeBlockEntity gauge
                        ? gauge.angle()
                        : DuctValveBlockEntity.angle(
                                ((DuctValveBlockEntity) entity).frame(), partial);
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.mulPose(state.pose);
        var parts = state.parts;
        collector.submitCustomGeometry(
                pose,
                DuctEquipmentRenderTypes.pipe(state.color),
                (matrix, vertices) ->
                        parts.mesh()
                                .renderPart(matrix, vertices, state.lightCoords, -1, parts.pipe()));
        if (parts.moving() >= 0) {
            pose.mulPose(new Matrix4f().rotateZ((float) Math.toRadians(state.angle)));
            collector.submitCustomGeometry(
                    pose,
                    RenderTypes.entityCutoutCull(parts.texture()),
                    (matrix, vertices) ->
                            parts.mesh()
                                    .renderPart(
                                            matrix,
                                            vertices,
                                            state.lightCoords,
                                            -1,
                                            parts.moving()));
        }
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        final Matrix4f pose = new Matrix4f();
        DuctEquipmentMeshes.Parts parts;
        int color;
        float angle;
    }
}
