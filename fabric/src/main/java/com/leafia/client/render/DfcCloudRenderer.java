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

import com.leafia.client.DfcCloudSnapshot;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.*;
import net.minecraft.world.entity.Entity;

public final class DfcCloudRenderer<T extends Entity>
        extends EntityRenderer<T, DfcCloudRenderer.State>
        implements ConcurrentRenderStateExtraction {
    public DfcCloudRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0;
    }

    @Override
    protected boolean affectedByCulling(T entity) {
        return false;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.retained = VisualizationManager.supportsVisualization(entity.level());
        state.snapshot = DfcCloudSnapshot.extract(entity, partial);
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.retained) {
            var mesh = DfcCloudMeshes.MESH.get("sphere");
            for (var draw : state.snapshot.draws()) {
                poses.pushPose();
                poses.scale(draw.scale(), draw.scale(), draw.scale());
                var type =
                        DfcRenderTypes.cloudTint(
                                draw.material(),
                                DfcCoreMeshes.WHITE,
                                draw.r(),
                                draw.g(),
                                draw.b(),
                                draw.a());
                collector.submitCustomGeometry(
                        poses,
                        type,
                        (pose, buffer) ->
                                mesh.render(pose, buffer, LightCoordsUtil.FULL_BRIGHT, -1));
                poses.popPose();
            }
        }
        super.submit(state, poses, collector, camera);
    }

    public static final class State extends EntityRenderState {
        DfcCloudSnapshot snapshot;
        boolean retained;
    }
}
