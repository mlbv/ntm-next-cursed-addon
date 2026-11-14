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

import com.leafia.entity.effect.AbsorberShrapnelEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DfcShrapnelRenderer
        extends EntityRenderer<AbsorberShrapnelEntity, DfcShrapnelRenderer.State> {
    public DfcShrapnelRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    public static Matrix4f pose(AbsorberShrapnelEntity entity, float partial) {
        return new Matrix4f()
                .translation(0, .125F, 0)
                .rotateY((float) Math.toRadians(entity.getId() % 360))
                .rotate(
                        (float)
                                Math.toRadians(
                                        Mth.lerp(partial, entity.lastRotation, entity.rotation)),
                        new Vector3f(1, 1, 1).normalize());
    }

    @Override
    public void extractRenderState(AbsorberShrapnelEntity entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.kind = entity.kind();
        state.pose = pose(entity, partial);
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        var mesh = DfcShrapnelMeshes.MESHES.get(state.kind);
        poses.pushPose();
        poses.mulPose(state.pose);
        collector.submitCustomGeometry(
                poses,
                RenderTypes.entityCutoutCull(DfcShrapnelMeshes.TEXTURE),
                (pose, buffer) -> {
                    for (var group : mesh.groups)
                        if (state.kind == AbsorberShrapnelEntity.Kind.CORE)
                            group.emitColored(pose, buffer, state.lightCoords, true);
                        else group.emit(pose, buffer, state.lightCoords, -1, mesh.smoothing());
                });
        poses.popPose();
        super.submit(state, poses, collector, camera);
    }

    public static final class State extends EntityRenderState {
        AbsorberShrapnelEntity.Kind kind;
        Matrix4f pose;
    }
}
