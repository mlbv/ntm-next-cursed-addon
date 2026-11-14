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

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.leafia.blockentity.machine.lftr.MixingVatBlockEntity;
import com.leafia.blocks.machine.lftr.MixingVatBlock;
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

public final class MixingVatRenderer
        implements BlockEntityRenderer<MixingVatBlockEntity, MixingVatRenderer.State>,
                ConcurrentRenderStateExtraction {
    public MixingVatRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(MixingVatBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 1, 0);
    }

    @Override
    public void extractRenderState(
            MixingVatBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, breaking);
        state.parts = MixingVatMeshes.parts();
        state.yaw = MixingVatMeshes.yaw(entity.getBlockState().getValue(MixingVatBlock.FACING));
        state.rotation = Mth.lerp(partial, entity.previousRotation, entity.mixerRotation);
        state.level =
                Math.max(
                        entity.input.contents().amount() / (float) entity.input.capacity(),
                        entity.output.contents().amount() / (float) entity.output.capacity());
        state.color = NTMFluidProperties.get(entity.inputType()).colorARGB();
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(.5, 0, .5);
        pose.mulPose((Quaternionfc) Axis.YP.rotationDegrees(state.yaw));
        pose.translate(.5, 0, -1);
        pose.pushPose();
        pose.translate(0, 0, -.5);
        pose.mulPose((Quaternionfc) Axis.YP.rotationDegrees(-state.rotation));
        pose.translate(0, 0, .5);
        collector.submitCustomGeometry(
                pose,
                RenderTypes.entityCutoutCull(MixingVatMeshes.BLADE),
                (matrix, buffer) ->
                        state.parts
                                .flat()
                                .renderPart(
                                        matrix,
                                        buffer,
                                        state.lightCoords,
                                        -1,
                                        state.parts.spinner()));
        pose.popPose();
        if (state.level > 0) {
            pose.translate(0, 1.12171 * (1 - state.level), 0);
            pose.scale(1, state.level, 1);
            collector.submitCustomGeometry(
                    pose,
                    MixingVatRenderTypes.FLUID,
                    (matrix, buffer) ->
                            state.parts
                                    .flat()
                                    .renderPart(
                                            matrix,
                                            buffer,
                                            state.lightCoords,
                                            state.color,
                                            state.parts.fluid()));
        }
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        MixingVatMeshes.Parts parts;
        float yaw, rotation, level;
        int color;
    }
}
