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
import com.leafia.blockentity.machine.pwr.PWRControlBlockEntity;
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
import com.leafia.client.PWRControlPoses;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class PWRControlRenderer
        implements BlockEntityRenderer<PWRControlBlockEntity, PWRControlRenderer.State> {
    public static final Identifier
            MODERN_MESH = Identifier.parse("leafia:models/leafia/pwr_control_final.obj"),
            CLASSIC_MESH = Identifier.parse("leafia:models/leafia/pwr_control_classic.obj");
    public static final Identifier
            MODERN_SIDE = Identifier.parse("leafia:textures/block/pwr/pwr_control_side.png"),
            MODERN_TOP = Identifier.parse("leafia:textures/block/pwr/pwr_control_top.png"),
            CLASSIC_SIDE = Identifier.parse("leafia:textures/block/reactor_control_side.png"),
            CLASSIC_TOP = Identifier.parse("leafia:textures/block/reactor_control_top.png");
    private final Draw modern = new Draw(MODERN_MESH, MODERN_SIDE, MODERN_TOP),
            classic = new Draw(CLASSIC_MESH, CLASSIC_SIDE, CLASSIC_TOP);

    public PWRControlRenderer(BlockEntityRendererProvider.Context context) {}

    private static final class Draw {
        final HFRWavefrontObject mesh;
        final int side, end, top, bottom;
        final RenderType sideType, topType;

        Draw(Identifier id, Identifier side, Identifier top) {
            mesh = Meshes.load(id);
            this.side = mesh.partId("RodsSide");
            end = mesh.partId("RodsEnd");
            this.top = mesh.partId("RodsEndTop");
            bottom = mesh.partId("RodsEndBtm");
            sideType = RenderTypes.entityCutout(side);
            topType = RenderTypes.entityCutout(top);
        }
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
    public AABB getRenderBoundingBox(PWRControlBlockEntity entity) {
        return PWRControlPoses.bounds(
                entity.getBlockPos(),
                entity.height(),
                entity.pwrControlPosition(),
                ((PWRColumnBlock) entity.getBlockState().getBlock()).modern);
    }

    @Override
    public void extractRenderState(
            PWRControlBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, breaking);
        state.active = entity.active();
        state.modern = ((PWRColumnBlock) entity.getBlockState().getBlock()).modern;
        state.height = entity.height();
        state.position = entity.pwrControlPosition();
        if (!state.active) return;
        if (state.light.length != state.height) state.light = new int[state.height];
        int raised = (int) (state.position * state.height);
        for (int cell = 0; cell < state.height; cell++)
            state.light[cell] =
                    LightCoordsUtil.getLightCoords(
                            entity.getLevel(), entity.getBlockPos().below(cell).above(raised));
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.active) return;
        Draw draw = state.modern ? modern : classic;
        double displacement = state.position * state.height;
        pose.pushPose();
        pose.translate(.5, displacement, .5);
        for (int cell = 0; cell < state.height; cell++) {
            int light = state.light[cell];
            collector
                    .order(0)
                    .submitCustomGeometry(
                            pose,
                            draw.sideType,
                            (matrix, buffer) ->
                                    draw.mesh.renderPart(matrix, buffer, light, -1, draw.side));
            pose.translate(0, -1, 0);
        }
        pose.popPose();
        pose.pushPose();
        pose.translate(.5, displacement, .5);
        for (int cell = 0; cell < state.height; cell++) {
            int light = state.light[cell];
            if (PWRControlPoses.endVisible(displacement, cell))
                collector
                        .order(1)
                        .submitCustomGeometry(
                                pose,
                                state.modern ? draw.topType : draw.sideType,
                                (matrix, buffer) ->
                                        draw.mesh.renderPart(matrix, buffer, light, -1, draw.end));
            if (cell == 0)
                collector
                        .order(1)
                        .submitCustomGeometry(
                                pose,
                                draw.topType,
                                (matrix, buffer) ->
                                        draw.mesh.renderPart(matrix, buffer, light, -1, draw.top));
            if (cell == state.height - 1)
                collector
                        .order(1)
                        .submitCustomGeometry(
                                pose,
                                draw.topType,
                                (matrix, buffer) ->
                                        draw.mesh.renderPart(
                                                matrix, buffer, light, -1, draw.bottom));
            pose.translate(0, -1, 0);
        }
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        public boolean active, modern;
        public int height = 1;
        public double position;
        public int[] light = new int[0];
    }
}
