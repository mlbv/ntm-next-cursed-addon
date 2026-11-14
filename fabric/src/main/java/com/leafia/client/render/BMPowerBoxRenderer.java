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

import com.hbm.client.model.Meshes;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.blockentity.machine.BMPowerBoxBlockEntity;
import com.leafia.blocks.machine.BMPowerBoxBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;

public final class BMPowerBoxRenderer
        implements BlockEntityRenderer<BMPowerBoxBlockEntity, BMPowerBoxRenderer.State>,
                ConcurrentRenderStateExtraction {
    public static final Identifier MESH = Identifier.parse("leafia:models/bm_box_lever.obj");
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/block/models/turrets/bm_box_lever.png");
    private final HFRWavefrontObject mesh = Meshes.load(MESH);
    private final int lever = mesh.partId("lever");
    private final RenderType type = RenderTypes.entityCutoutCull(TEXTURE);

    public BMPowerBoxRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            BMPowerBoxBlockEntity box,
            State state,
            float partialTick,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(box, state, partialTick, camera, breaking);
        state.yaw = BMPowerBoxPoses.yaw(box.getBlockState().getValue(BMPowerBoxBlock.FACING));
        state.angle = BMPowerBoxPoses.angle(box);
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.translate(.5, 0, .5);
        poses.mulPose((Quaternionfc) Axis.YP.rotationDegrees(state.yaw));
        poses.translate(-.5, 0, 0);
        poses.translate(.077964F, .456887F, .104706F);
        poses.mulPose((Quaternionfc) Axis.ZP.rotationDegrees(state.angle));
        poses.translate(-.077964F, -.456887F, -.104706F);
        collector.submitCustomGeometry(
                poses,
                type,
                (pose, buffer) -> mesh.renderPart(pose, buffer, state.lightCoords, -1, lever));
        poses.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        public float yaw;
        public float angle;
    }
}
