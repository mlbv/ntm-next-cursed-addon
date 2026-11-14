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

import com.leafia.blockentity.machine.turbine.TurbineComponentBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class TurbineRenderer<T extends TurbineComponentBlockEntity>
        implements BlockEntityRenderer<T, TurbineRenderer.State>, ConcurrentRenderStateExtraction {
    public TurbineRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(T entity) {
        var p = entity.getBlockPos();
        return new AABB(
                p.getX() - 5,
                p.getY() - 1,
                p.getZ() - 5,
                p.getX() + 5,
                p.getY() + 10,
                p.getZ() + 5);
    }

    @Override
    public void extractRenderState(
            T entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, breaking);
        var frame = entity.frame();
        state.part = entity.part();
        state.facing = entity.direction().getOpposite();
        state.angle = frame.angle(partial);
        state.diameter = frame.bladeDiameter();
        state.parts = TurbineMeshes.parts();
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Matrix4f rotor = TurbineMotion.rotor(new Matrix4f(), state.part, state.facing, state.angle);
        draw(
                state,
                pose,
                collector,
                TurbineMotion.shaft(new Matrix4f(rotor), state.part),
                RenderTypes.entityCutoutCull(TurbineMeshes.HARDWARE),
                false,
                state.parts.shaftId());
        if (state.part.role() == TurbinePart.Role.BLADES) {
            int blade = state.parts.bladeId();
            for (int copy = 0; copy < 2; copy++)
                draw(
                        state,
                        pose,
                        collector,
                        TurbineMotion.blade(
                                new Matrix4f(rotor), state.facing, state.diameter, copy),
                        RenderTypes.entityCutout(TurbineMeshes.HARDWARE),
                        false,
                        blade);
        } else if (state.part.role() == TurbinePart.Role.FLYWHEEL) {
            int index = TurbineMeshes.wheelIndex(state.part.size());
            int copies = state.part.size() <= 3 ? 2 : 1;
            for (int copy = 0; copy < copies; copy++) {
                var transform =
                        TurbineMotion.flywheel(new Matrix4f(rotor), state.part.size(), copy);
                for (int surface = 0; surface < 2; surface++)
                    draw(
                            state,
                            pose,
                            collector,
                            transform,
                            TurbineRenderTypes.flywheel(surface == 0),
                            true,
                            state.parts.wheelIds()[index + surface]);
            }
        }
    }

    private static void draw(
            State state,
            PoseStack pose,
            SubmitNodeCollector collector,
            Matrix4f transform,
            RenderType type,
            boolean flywheel,
            int part) {
        pose.pushPose();
        pose.mulPose(transform);
        collector.submitCustomGeometry(
                pose,
                type,
                (matrix, buffer) ->
                        (flywheel ? state.parts.flywheel() : state.parts.mesh())
                                .renderPart(matrix, buffer, state.lightCoords, -1, part));
        pose.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        TurbinePart part;
        Direction facing;
        TurbineMeshes.Parts parts;
        double angle, diameter;
    }
}
