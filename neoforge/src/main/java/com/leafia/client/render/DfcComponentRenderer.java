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

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.client.render.CoreComponentRenderer;
import com.hbm.client.render.HybridBlockEntityRenderState;
import com.hbm.client.render.WorldRenderPipeline;
import com.hbm.render.util.Vertices;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.jspecify.annotations.Nullable;

public final class DfcComponentRenderer
        implements BlockEntityRenderer<MachineBlockEntity, DfcComponentRenderer.State>,
                ConcurrentRenderStateExtraction {
    private final CoreComponentRenderer baseline = new CoreComponentRenderer();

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
    public AABB getRenderBoundingBox(MachineBlockEntity entity) {
        return AABB.INFINITE;
    }

    @Override
    public void extractRenderState(
            MachineBlockEntity entity,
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
        state.snapshot = DfcComponentSnapshot.extract(entity, partial);
        state.retained =
                state.snapshot.kind != DfcModelParts.Kind.STABILIZER
                        && (!state.forceNative
                                && VisualizationManager.supportsVisualization(entity.getLevel()));
        state.parts = DfcComponentMeshes.PARTS.get(state.snapshot.kind);
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.cursed) {
            baseline.submit(state.baseline, poses, collector, camera);
            return;
        }
        var snapshot = state.snapshot;
        if (snapshot.kind == DfcModelParts.Kind.STABILIZER) {
            for (var draw : snapshot.draws)
                if (draw.material() == DfcComponentSnapshot.Material.LENS)
                    draw(state, draw, poses, collector.order(0));
            if (!snapshot.beams.isEmpty())
                DfcBeamDraw.submit(
                        snapshot.beams, poses, collector.order(1), DfcRenderTypes.STABILIZER_BEAM);
            for (var draw : snapshot.draws)
                if (draw.material() == DfcComponentSnapshot.Material.GLASS)
                    draw(state, draw, poses, collector.order(2));
            return;
        }
        if (state.retained) return;
        if (snapshot.kind == DfcModelParts.Kind.PULSER) {
            DfcBeamDraw.submit(snapshot.beams, poses, collector.order(0));
            for (var draw : snapshot.draws) draw(state, draw, poses, collector.order(1));
        } else {
            for (var draw : snapshot.draws) draw(state, draw, poses, collector.order(0));
            DfcBeamDraw.submit(snapshot.beams, poses, collector.order(1));
        }
        if (snapshot.flare != null) {
            poses.pushPose();
            poses.translate(snapshot.flare.x, snapshot.flare.y, snapshot.flare.z);
            poses.mulPose((Quaternionfc) camera.orientation);
            collector
                    .order(2)
                    .submitCustomGeometry(
                            poses,
                            DfcRenderTypes.additive(DfcComponentMeshes.HADRON),
                            (pose, buffer) -> {
                                int light = LightCoordsUtil.FULL_BRIGHT;
                                Vertices.emit(buffer, pose, -4, -4, 0, -1, 1, 1, light, 0, 0, 1);
                                Vertices.emit(buffer, pose, -4, 4, 0, -1, 1, 0, light, 0, 0, 1);
                                Vertices.emit(buffer, pose, 4, 4, 0, -1, 0, 0, light, 0, 0, 1);
                                Vertices.emit(buffer, pose, 4, -4, 0, -1, 0, 1, light, 0, 0, 1);
                            });
            poses.popPose();
        }
    }

    private static void draw(
            State state,
            DfcComponentSnapshot.Draw draw,
            PoseStack poses,
            OrderedSubmitNodeCollector collector) {
        poses.pushPose();
        poses.mulPose(draw.pose());
        var type =
                switch (draw.material()) {
                    case LENS -> DfcRenderTypes.lens(draw.texture());
                    case GLASS -> DfcRenderTypes.stabilizerGlass(draw.texture());
                    case ADDITIVE -> DfcRenderTypes.additive(draw.texture());
                    case SOLID ->
                            draw.part().equals("Fan")
                                    ? WorldRenderPipeline.oneSidedCutout(draw.texture())
                                    : DfcRenderTypes.solid(draw.texture());
                };
        int light =
                draw.part().equals("Fan")
                                || draw.material() == DfcComponentSnapshot.Material.LENS
                                || draw.material() == DfcComponentSnapshot.Material.GLASS
                        ? state.lightCoords
                        : LightCoordsUtil.FULL_BRIGHT;
        var mesh = state.parts.mesh;
        int part = mesh.partId(draw.part());
        collector.submitCustomGeometry(
                poses,
                type,
                (pose, buffer) -> mesh.renderPart(pose, buffer, light, draw.color(), part));
        poses.popPose();
    }

    public static final class State extends HybridBlockEntityRenderState {
        final CoreComponentRenderer.State baseline = new CoreComponentRenderer.State();
        boolean cursed, retained;
        DfcComponentSnapshot snapshot;
        DfcComponentMeshes.Parts parts;
    }
}
