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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.client.render.CoreRenderer;
import com.hbm.client.render.HybridBlockEntityRenderState;
import com.hbm.render.util.SparksRenderer;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.*;
import org.jspecify.annotations.Nullable;

public final class DfcCoreRenderer
        implements BlockEntityRenderer<DfcChamberBlockEntity, DfcCoreRenderer.State>,
                ConcurrentRenderStateExtraction {
    private final CoreRenderer baseline = new CoreRenderer();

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
    public AABB getRenderBoundingBox(DfcChamberBlockEntity entity) {
        return AABB.INFINITE;
    }

    @Override
    public void extractRenderState(
            DfcChamberBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, overlay);
        state.cursed = DfcRuntimeData.enabled();
        if (!state.cursed) {
            baseline.extractRenderState(entity, state.baseline, partial, camera, overlay);
            return;
        }
        state.snapshot = DfcCoreSnapshot.extract(entity, partial);
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(entity.getLevel());
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.cursed) {
            baseline.submit(state.baseline, poses, collector, camera);
            return;
        }
        var snapshot = state.snapshot;
        for (var draw : snapshot.draws) {
            if (state.retained && draw.material() != DfcCoreSnapshot.Material.PREMULTIPLIED)
                continue;
            var mesh = DfcCoreMeshes.MESHES.get(draw.mesh());
            poses.pushPose();
            poses.mulPose(draw.pose());
            var type =
                    DfcRenderTypes.coreTint(
                            draw.material(),
                            DfcCoreMeshes.WHITE,
                            draw.r(),
                            draw.g(),
                            draw.b(),
                            draw.a());
            collector.submitCustomGeometry(
                    poses,
                    type,
                    (pose, buffer) -> {
                        if (draw.part() == null)
                            mesh.render(pose, buffer, LightCoordsUtil.FULL_BRIGHT, -1);
                        else
                            mesh.renderPart(
                                    pose,
                                    buffer,
                                    LightCoordsUtil.FULL_BRIGHT,
                                    -1,
                                    mesh.partId(draw.part()));
                    });
            poses.popPose();
        }
        if (state.retained) return;
        if (snapshot.flare != null) {
            poses.pushPose();
            poses.mulPose(snapshot.flare);
            collector.submitCustomGeometry(
                    poses,
                    DfcRenderTypes.coreAdditiveCull(DfcCoreMeshes.WHITE),
                    (pose, buffer) -> DfcCoreGeometry.flare(pose, buffer, snapshot.color));
            poses.popPose();
        }
        for (var tube : snapshot.tubes) {
            poses.pushPose();
            poses.mulPose(tube.pose());
            collector.submitCustomGeometry(
                    poses,
                    DfcRenderTypes.additive(DfcCoreMeshes.NOISE),
                    (pose, buffer) -> DfcCoreGeometry.tube(pose, buffer, tube));
            poses.popPose();
        }
        if (snapshot.sparks) {
            poses.pushPose();
            poses.translate(.5, .5, .5);
            poses.scale(.25F * 1.25F, .25F * 1.25F, .25F * 1.25F);
            collector.submitCustomGeometry(
                    poses,
                    SparksRenderer.SPARK_LINES,
                    (pose, buffer) -> {
                        for (int i = 0; i < 3; i++) {
                            SparksRenderer.renderSpark(
                                    pose,
                                    buffer,
                                    (int) (snapshot.ticks / 2) + i * 10000,
                                    0,
                                    0,
                                    0,
                                    1.5F,
                                    5,
                                    10,
                                    0x00FFFF,
                                    0xFFFFFF);
                            SparksRenderer.renderSpark(
                                    pose,
                                    buffer,
                                    (int) snapshot.ticks + i * 10000,
                                    0,
                                    0,
                                    0,
                                    3,
                                    5,
                                    10,
                                    0x00FFFF,
                                    0xFFFFFF);
                        }
                    });
            poses.popPose();
        }
        DfcBeamDraw.submit(snapshot.beams, poses, collector);
    }

    public static final class State extends HybridBlockEntityRenderState {
        final CoreRenderer.State baseline = new CoreRenderer.State();
        boolean cursed, retained;
        DfcCoreSnapshot snapshot;
    }
}
