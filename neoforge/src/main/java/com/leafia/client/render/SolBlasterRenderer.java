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

import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import com.leafia.blocks.machine.SolBlasterBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class SolBlasterRenderer
        implements BlockEntityRenderer<SolBlasterBlockEntity, SolBlasterRenderer.State>,
                ConcurrentRenderStateExtraction {
    public SolBlasterRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(SolBlasterBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(3, 0, 3).expandTowards(0, 5, 0);
    }

    @Override
    public void extractRenderState(
            SolBlasterBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, breaking);
        state.parts = SolBlasterMeshes.parts();
        state.facing = entity.getBlockState().getValue(SolBlasterBlock.FACING);
        long frames = entity.doorFrames();
        state.ratio = SolBlasterMotion.ratio((int) frames, (int) (frames >>> 32), partial);
        state.charges = entity.chargeMask();
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Matrix4f base = SolBlasterMotion.body(new Matrix4f(), state.facing),
                door = SolBlasterMotion.door(new Matrix4f(base), state.ratio),
                handle = SolBlasterMotion.handle(new Matrix4f(door), state.ratio);
        for (int i = 0; i < SolBlasterMeshes.RUNTIME.length; i++) {
            if (i >= 5 && i <= 8 && (state.charges & 1 << (i - 5)) == 0
                    || i >= 9 && (state.charges & 1 << (i - 9)) == 0) continue;
            pose.pushPose();
            pose.mulPose(i < 2 ? door : i == 2 ? handle : base);
            int id = state.parts.ids()[i];
            boolean material = i >= 3 && i <= 8;
            collector.submitCustomGeometry(
                    pose,
                    material
                            ? SolBlasterRenderTypes.material()
                            : RenderTypes.entityCutoutCull(
                                    SolBlasterMeshes.texture(SolBlasterMeshes.RUNTIME[i])),
                    (matrix, buffer) ->
                            state.parts
                                    .mesh()
                                    .renderPart(matrix, buffer, state.lightCoords, -1, id));
            pose.popPose();
        }
    }

    public static final class State extends BlockEntityRenderState {
        SolBlasterMeshes.Parts parts;
        Direction facing;
        float ratio;
        int charges;
    }
}
