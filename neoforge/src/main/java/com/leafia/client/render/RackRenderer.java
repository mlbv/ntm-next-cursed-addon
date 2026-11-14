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
import com.leafia.blockentity.machine.storage.RackBlockEntity;
import com.leafia.blocks.machine.storage.RackBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class RackRenderer
        implements BlockEntityRenderer<RackBlockEntity, RackRenderer.State>,
                ConcurrentRenderStateExtraction {
    public static final Identifier MESH = Identifier.parse("leafia:models/rackfinal.obj");
    public static final Identifier TEXTURE = Identifier.parse("leafia:textures/block/rack.png");
    public static final Identifier PALLET =
            Identifier.parse("minecraft:textures/block/spruce_planks.png");
    private final HFRWavefrontObject mesh = Meshes.load(MESH);
    private final int[] pallets = {mesh.partId("palletLower"), mesh.partId("palletUpper")};
    private final RenderType type = RenderTypes.entityCutoutCull(PALLET);

    public RackRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(RackBlockEntity rack) {
        return RackPoses.bounds(rack);
    }

    @Override
    public void extractRenderState(
            RackBlockEntity rack,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(rack, state, partial, camera, breaking);
        state.facing = rack.getBlockState().getValue(RackBlock.FACING);
        state.states = rack.displayStates();
        for (int index = 0; index < 4; index++)
            RackPoses.extract(state.blocks[index], rack, state.states.get(index), false);
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Matrix4f local = new Matrix4f();
        for (int index = 0; index < 4; index++)
            if (!state.states.get(index).isAir()) {
                pose.pushPose();
                pose.mulPose(RackPoses.stored(local, state.facing, index));
                collector.submitMovingBlock(pose, state.blocks[index], 0);
                pose.popPose();
            }
        for (int level = 0; level < 2; level++)
            if (!state.states.get(level * 2).isAir() || !state.states.get(level * 2 + 1).isAir()) {
                int part = pallets[level];
                pose.pushPose();
                pose.mulPose(RackPoses.world(local, state.facing));
                collector.submitCustomGeometry(
                        pose,
                        type,
                        (matrix, buffer) ->
                                mesh.renderPart(matrix, buffer, state.lightCoords, -1, part));
                pose.popPose();
            }
    }

    public static final class State extends BlockEntityRenderState {
        public Direction facing = Direction.NORTH;
        public List<BlockState> states =
                List.of(
                        Blocks.AIR.defaultBlockState(),
                        Blocks.AIR.defaultBlockState(),
                        Blocks.AIR.defaultBlockState(),
                        Blocks.AIR.defaultBlockState());
        public final MovingBlockRenderState[] blocks = {
            new MovingBlockRenderState(),
            new MovingBlockRenderState(),
            new MovingBlockRenderState(),
            new MovingBlockRenderState()
        };
    }
}
