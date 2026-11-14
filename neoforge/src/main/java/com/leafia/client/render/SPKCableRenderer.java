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
import com.hbm.util.GameTime;
import com.leafia.blockentity.network.SPKCableBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;

public final class SPKCableRenderer
        implements BlockEntityRenderer<SPKCableBlockEntity, SPKCableRenderer.State>,
                ConcurrentRenderStateExtraction {
    public static final Identifier MESH = Identifier.parse("leafia:models/leafia/cable_spk.obj");
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/block/leafia/cable_spk.png");
    private final SPKBeamPath path = new SPKBeamPath();

    public SPKCableRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(SPKCableBlockEntity entity) {
        return entity.frame().bounds();
    }

    @Override
    public void extractRenderState(
            SPKCableBlockEntity entity,
            State state,
            float partialTick,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, breaking);
        state.frame = entity.frame();
        state.seed = (int) (GameTime.ticks() % 1000);
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (var beam : state.frame.beams()) {
            double distance = Math.sqrt(state.blockPos.distSqr(beam.target()));
            double length = distance - 3 / 16D * (beam.terminal() ? 1 : 2);
            int segments = (int) (distance * 5);
            var direction = beam.direction();
            pose.pushPose();
            pose.translate(
                    .5 + direction.getStepX() * 3 / 16D,
                    .5 + direction.getStepY() * 3 / 16D,
                    .5 + direction.getStepZ() * 3 / 16D);
            float yaw =
                    (float) Math.toDegrees(Math.atan2(direction.getStepX(), direction.getStepZ()));
            float pitch =
                    (float)
                            Math.toDegrees(
                                    Math.atan2(
                                            direction.getStepY(),
                                            Math.sqrt(
                                                    direction.getStepX() * direction.getStepX()
                                                            + direction.getStepZ()
                                                                    * direction.getStepZ())));
            pose.mulPose((Quaternionfc) Axis.YP.rotationDegrees(180));
            pose.mulPose((Quaternionfc) Axis.YP.rotationDegrees(yaw));
            pose.mulPose((Quaternionfc) Axis.XP.rotationDegrees(pitch - 90));
            collector.submitCustomGeometry(
                    pose,
                    BeamRenderTypes.ADDITIVE,
                    (matrix, buffer) -> {
                        path.update(length, segments, state.seed);
                        path.write(matrix, buffer);
                    });
            pose.popPose();
        }
    }

    public static final class State extends BlockEntityRenderState {
        public SPKCableBlockEntity.Frame frame;
        public int seed;
    }
}
