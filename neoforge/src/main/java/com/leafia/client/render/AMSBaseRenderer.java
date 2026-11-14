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
import com.hbm.main.ResourceManager;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.blockentity.machine.ams.AMSPhysics;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class AMSBaseRenderer
        implements BlockEntityRenderer<AMSBaseBlockEntity, AMSBaseRenderer.State>,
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
    public AABB getRenderBoundingBox(AMSBaseBlockEntity base) {
        return bounds(base);
    }

    public static AABB bounds(AMSBaseBlockEntity base) {
        var p = base.getBlockPos();
        return new AABB(
                p.getX() - 6,
                p.getY() - 1,
                p.getZ() - 6,
                p.getX() + 7,
                p.getY() + 12,
                p.getZ() + 7);
    }

    @Override
    public void extractRenderState(
            AMSBaseBlockEntity base,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(base, state, partial, camera, crumbling);
        state.active =
                base.color > -1
                        && (state.forceNative
                                || !VisualizationManager.supportsVisualization(base.getLevel()));
        if (!state.active) return;
        AMSPoses.sphereFrames(
                state.heading,
                state.frames,
                GameTime.now(),
                (float) AMSPhysics.coreScale(base.tanks[2].getFill(), base.tanks[3].getFill()));
        if (state.color != base.color) {
            state.color = base.color;
            state.inner = AMSRenderTypes.sphere(base.color, false);
            state.shell = AMSRenderTypes.sphere(base.color, true);
        }
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.active) return;
        for (int index = 0; index < 7; index++) {
            var mesh = index == 0 ? AMSMeshes.outerSource() : ResourceManager.sphere_ruv;
            pose.pushPose();
            pose.mulPose(state.frames[index]);
            collector.submitCustomGeometry(
                    pose,
                    index == 0 ? AMSRenderTypes.outer() : index == 1 ? state.inner : state.shell,
                    (matrix, buffer) -> mesh.render(matrix, buffer, 0, -1));
            pose.popPose();
        }
    }

    public static final class State extends HybridBlockEntityRenderState {
        boolean active;
        int color = -1;
        RenderType inner, shell;
        final Matrix4f heading = new Matrix4f();
        final Matrix4f[] frames = new Matrix4f[7];

        State() {
            for (int index = 0; index < frames.length; index++) frames[index] = new Matrix4f();
        }
    }
}
