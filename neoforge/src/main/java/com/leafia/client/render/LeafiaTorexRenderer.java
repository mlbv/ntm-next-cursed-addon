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

import com.hbm.client.render.TorexFlash;
import com.hbm.client.render.TorexRenderTypes;
import com.hbm.render.util.Vertices;
import com.leafia.entity.effect.LeafiaTorexEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Vector3f;

public final class LeafiaTorexRenderer
        extends EntityRenderer<LeafiaTorexEntity, LeafiaTorexRenderer.State> {
    public LeafiaTorexRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0;
    }

    @Override
    protected boolean affectedByCulling(LeafiaTorexEntity entity) {
        return false;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(LeafiaTorexEntity entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.retained = VisualizationManager.supportsVisualization(entity.level());
        state.frame = LeafiaTorexFrame.extract(entity, partial);
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.retained) {
            super.submit(state, poses, collector, camera);
            return;
        }
        var frame = state.frame;
        var right = camera.orientation.transform(new Vector3f(-1, 0, 0));
        var up = camera.orientation.transform(new Vector3f(0, 1, 0));
        int order = 0;
        for (int i = 0; i < frame.x().length; i++) {
            int at = i;
            collector
                    .order(order++)
                    .submitCustomGeometry(
                            poses,
                            LeafiaTorexRenderTypes.CLOUD_ADDITIVE,
                            (pose, buffer) ->
                                    billboard(
                                            buffer,
                                            pose,
                                            frame.x()[at],
                                            frame.y()[at],
                                            frame.z()[at],
                                            frame.size()[at],
                                            right,
                                            up,
                                            frame.additive()[at],
                                            frame.additiveLight()[at]));
            collector
                    .order(order++)
                    .submitCustomGeometry(
                            poses,
                            LeafiaTorexRenderTypes.CLOUD_SMOKE,
                            (pose, buffer) ->
                                    billboard(
                                            buffer,
                                            pose,
                                            frame.x()[at],
                                            frame.y()[at],
                                            frame.z()[at],
                                            frame.size()[at],
                                            right,
                                            up,
                                            frame.smoke()[at],
                                            frame.smokeLight()[at]));
        }
        collector
                .order(order++)
                .submitCustomGeometry(
                        poses,
                        LeafiaTorexRenderTypes.FLARES,
                        (pose, buffer) -> {
                            for (int i = 0; i < frame.flareX().length; i++)
                                billboard(
                                        buffer,
                                        pose,
                                        frame.flareX()[i],
                                        frame.flareY()[i],
                                        frame.flareZ()[i],
                                        frame.flareSize(),
                                        right,
                                        up,
                                        frame.flareColor(),
                                        frame.flareLight());
                        });
        if (frame.flash())
            collector
                    .order(order)
                    .submitCustomGeometry(
                            poses,
                            TorexRenderTypes.FLASH,
                            (pose, buffer) -> flash(buffer, pose, frame));
        super.submit(state, poses, collector, camera);
    }

    private static void billboard(
            VertexConsumer buffer,
            PoseStack.Pose pose,
            float x,
            float y,
            float z,
            float size,
            Vector3f right,
            Vector3f up,
            int color,
            int light) {
        float rx = right.x * size,
                ry = right.y * size,
                rz = right.z * size,
                ux = up.x * size,
                uy = up.y * size,
                uz = up.z * size;
        Vertices.emit(
                buffer, pose, x - rx - ux, y - ry - uy, z - rz - uz, color, 1, 1, light, 0, 1, 0);
        Vertices.emit(
                buffer, pose, x - rx + ux, y - ry + uy, z - rz + uz, color, 1, 0, light, 0, 1, 0);
        Vertices.emit(
                buffer, pose, x + rx + ux, y + ry + uy, z + rz + uz, color, 0, 0, light, 0, 1, 0);
        Vertices.emit(
                buffer, pose, x + rx - ux, y + ry - uy, z + rz - uz, color, 0, 1, light, 0, 1, 0);
    }

    private static void flash(VertexConsumer buffer, PoseStack.Pose pose, LeafiaTorexFrame frame) {
        float[] corners = TorexFlash.CORNERS;
        for (int cone = 0; cone < TorexFlash.CONES; cone++)
            for (int edge = 0; edge < 3; edge++) {
                int a = cone * 9 + edge * 3, b = cone * 9 + (edge + 1) % 3 * 3;
                Vertices.emit(buffer, pose, 0, frame.flashY(), 0, frame.flashColor());
                Vertices.emit(
                        buffer,
                        pose,
                        corners[a] * frame.flashSize(),
                        corners[a + 1] * frame.flashSize() + frame.flashY(),
                        corners[a + 2] * frame.flashSize(),
                        0x00ffffff);
                for (int repeat = 0; repeat < 2; repeat++)
                    Vertices.emit(
                            buffer,
                            pose,
                            corners[b] * frame.flashSize(),
                            corners[b + 1] * frame.flashSize() + frame.flashY(),
                            corners[b + 2] * frame.flashSize(),
                            0x00ffffff);
            }
    }

    public static final class State extends EntityRenderState {
        LeafiaTorexFrame frame;
        boolean retained;
    }
}
