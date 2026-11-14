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

import com.hbm.client.render.TextRenderTypes;
import com.hbm.render.util.Vertices;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class ControlPanelRenderer
        implements BlockEntityRenderer<ControlPanelBlockEntity, ControlPanelRenderer.State> {
    private final Font font;

    public ControlPanelRenderer(BlockEntityRendererProvider.Context context) {
        font = context.font();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(ControlPanelBlockEntity entity) {
        return InstrumentFrames.current(entity).bounds().move(entity.getBlockPos());
    }

    @Override
    public void extractRenderState(
            ControlPanelBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.frame = InstrumentFrames.current(entity);
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.frame == null) return;
        for (var mesh : state.frame.meshes()) {
            if (mesh.fixed()) continue;
            poses.pushPose();
            poses.mulPose(mesh.pose());
            int light =
                    mesh.surface().fullBright() ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords;
            collector
                    .order(mesh.order())
                    .submitCustomGeometry(
                            poses,
                            InstrumentRenderTypes.get(mesh.surface()),
                            (pose, buffer) -> {
                                float[] vertices = mesh.vertices();
                                for (int at = 0; at < vertices.length; at += 8) {
                                    if (mesh.surface().text()) {
                                        var point =
                                                pose.pose()
                                                        .transformPosition(
                                                                new Vector3f(
                                                                        vertices[at],
                                                                        vertices[at + 1],
                                                                        vertices[at + 2]));
                                        buffer.addVertex(point.x, point.y, point.z)
                                                .setColor(mesh.color())
                                                .setUv(vertices[at + 3], vertices[at + 4])
                                                .setLight(light);
                                    } else
                                        Vertices.emit(
                                                buffer,
                                                pose,
                                                vertices[at],
                                                vertices[at + 1],
                                                vertices[at + 2],
                                                mesh.color(),
                                                vertices[at + 3],
                                                vertices[at + 4],
                                                light,
                                                vertices[at + 5],
                                                vertices[at + 6],
                                                vertices[at + 7]);
                                }
                            });
            poses.popPose();
        }
        for (var text : state.frame.texts()) {
            poses.pushPose();
            poses.mulPose(text.pose());
            int light = text.fullBright() ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords;
            if (text.additive()) {
                poses.translate(text.x(), text.y(), 0);
                TextRenderTypes.submitAdditive(
                        collector,
                        poses,
                        font,
                        text.text().getVisualOrderText(),
                        text.color(),
                        light);
            } else
                collector
                        .order(text.order())
                        .submitText(
                                poses,
                                text.x(),
                                text.y(),
                                text.text().getVisualOrderText(),
                                false,
                                Font.DisplayMode.NORMAL,
                                light,
                                text.color(),
                                0,
                                0);
            poses.popPose();
        }
    }

    public static final class State extends BlockEntityRenderState {
        InstrumentCanvas.@Nullable Frame frame;
    }
}
