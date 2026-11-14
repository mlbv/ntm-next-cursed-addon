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
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.blocks.machine.ams.AMSBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import java.util.Random;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class AMSDriverRenderer
        implements BlockEntityRenderer<AMSDriverBlockEntity, AMSDriverRenderer.State>,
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
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(AMSDriverBlockEntity driver) {
        return bounds(driver);
    }

    public static AABB bounds(AMSDriverBlockEntity driver) {
        var p = driver.getBlockPos();
        return driver.emitter
                ? new AABB(
                        p.getX() - 1,
                        p.getY() - 8,
                        p.getZ() - 1,
                        p.getX() + 2,
                        p.getY() + 1,
                        p.getZ() + 2)
                : new AABB(
                        p.getX() - 7,
                        p.getY() + 5,
                        p.getZ() - 7,
                        p.getX() + 8,
                        p.getY() + 6,
                        p.getZ() + 8);
    }

    @Override
    public void extractRenderState(
            AMSDriverBlockEntity driver,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(driver, state, partial, camera, crumbling);
        state.active =
                !driver.locked && driver.linkedBase() != null && state.forceNative
                        || !VisualizationManager.supportsVisualization(driver.getLevel());
        if (!state.active) return;
        state.emitter = driver.emitter;
        state.working = driver.efficiency > 0;
        state.facing = driver.getBlockState().getValue(AMSBlock.FACING);
        if (state.emitter && state.working) {
            long tick = GameTime.ticks();
            if (state.tick != tick || state.owner != driver.getBlockPos().asLong()) {
                state.tick = tick;
                state.owner = driver.getBlockPos().asLong();
                AMSPoses.noise(state.random, state.points, AMSPoses.frameSeed(state.owner, tick));
            }
        }
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.active) return;
        if (state.emitter) {
            if (state.working)
                for (int segment = 0; segment < 7; segment++)
                    for (int layer = 1; layer <= 3; layer++) {
                        AMSPoses.emitter(state.pose, segment, .04F * layer, state.points);
                        emit(pose, state.pose, collector, false, AMSMeshes.ORANGE);
                    }
            for (int layer = 1; layer <= 2; layer++) {
                AMSPoses.emitterStraight(state.pose, .04F * layer);
                emit(pose, state.pose, collector, false, AMSMeshes.YELLOW);
            }
        } else
            for (int layer = 0; layer < (state.working ? 2 : 1); layer++) {
                AMSPoses.stabilizer(state.pose, state.facing, layer == 0 ? .12F : .24F);
                emit(pose, state.pose, collector, true, AMSMeshes.CYAN);
            }
    }

    private static void emit(
            PoseStack pose,
            Matrix4f local,
            SubmitNodeCollector collector,
            boolean horizontal,
            int color) {
        pose.pushPose();
        pose.mulPose(local);
        collector.submitCustomGeometry(
                pose,
                AMSRenderTypes.beam(),
                (matrix, buffer) -> AMSMeshes.emitBeam(matrix, buffer, horizontal, color));
        pose.popPose();
    }

    public static final class State extends HybridBlockEntityRenderState {
        boolean active, emitter, working;
        Direction facing;
        long tick = Long.MIN_VALUE, owner;
        final double[] points = new double[14];
        final Random random = new Random(0);
        final Matrix4f pose = new Matrix4f();
    }
}
