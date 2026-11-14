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
import com.leafia.blockentity.machine.elevator.ElevatorBufferBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorFloorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ElevatorBlockRenderer<T extends BlockEntity>
        implements BlockEntityRenderer<T, ElevatorBlockRenderer.State> {
    private final Font font;

    public ElevatorBlockRenderer(Font font) {
        this.font = font;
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
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(T entity) {
        return capture(entity, 1).bounds().move(entity.getBlockPos());
    }

    public static ElevatorFrame capture(BlockEntity entity, float partial) {
        if (entity instanceof ElevatorBufferBlockEntity buffer)
            return ElevatorFrames.buffer(buffer, partial);
        if (entity instanceof ElevatorFloorBlockEntity floor) return ElevatorFrames.floor(floor);
        throw new IllegalArgumentException("Unknown elevator block entity " + entity.getType());
    }

    @Override
    public void extractRenderState(
            T entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.frame =
                !state.forceNative && VisualizationManager.supportsVisualization(entity.getLevel())
                        ? null
                        : capture(entity, partial);
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.frame != null)
            ElevatorNative.submit(state.frame, pose, collector, font, state.lightCoords);
    }

    public static final class State extends HybridBlockEntityRenderState {
        @Nullable ElevatorFrame frame;
    }
}
