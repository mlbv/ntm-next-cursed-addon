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

import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blocks.machine.pwr.PWRWreckBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class PWRWreckRenderer
        implements BlockEntityRenderer<PWRWreckBlockEntity, PWRWreckRenderer.State> {
    public PWRWreckRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(PWRWreckBlockEntity entity) {
        var state = entity.getBlockState();
        return PWRWreckMeshes.get(((PWRWreckBlock) state.getBlock()).variant(state))
                .bounds()[state.getValue(PWRWreckBlock.FACING).ordinal()]
                .move(entity.getBlockPos());
    }

    @Override
    public void extractRenderState(
            PWRWreckBlockEntity entity,
            State output,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, output, partial, camera, breaking);
        var state = entity.getBlockState();
        var data = entity.display();
        var variant = ((PWRWreckBlock) state.getBlock()).variant(state);
        output.active = data.original() != null && PWRWreckMeshes.runtime(variant, data);
        if (!output.active) return;
        output.meshes = PWRWreckMeshes.get(variant);
        output.facing = state.getValue(PWRWreckBlock.FACING);
        var skins = PWRWreckSkins.get(data.original());
        output.skins = skins;
        output.repeating = PWRWreckMeshes.repeating(variant);
        output.types = new RenderType[output.meshes.parts().size()];
        output.repeatFrames = new PWRSpriteRepeats.Request[output.types.length];
        for (int i = 0; i < output.types.length; i++) {
            var face = output.meshes.parts().get(i).face();
            var sprite = skins.material(face).sprite();
            if (output.repeating && sprite.isAnimated())
                output.repeatFrames[i] = PWRSpriteRepeats.request(sprite);
            output.types[i] =
                    PWRWreckRenderTypes.get(skins.texture(face, output.repeating), data.scorch());
        }
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.active) return;
        poses.pushPose();
        poses.mulPose(PWRWreckPose.apply(new Matrix4f(), state.facing));
        for (int i = 0; i < state.types.length; i++) {
            var request = state.repeatFrames[i];
            if (request != null && !request.ensureNative()) continue;
            var sourcePart = state.meshes.parts().get(i);
            int part = sourcePart.id();
            collector
                    .order(i)
                    .submitCustomGeometry(
                            poses,
                            state.types[i],
                            (pose, buffer) ->
                                    state.meshes
                                            .source()
                                            .renderPart(
                                                    pose,
                                                    state.skins.wrap(
                                                            sourcePart.face(),
                                                            state.repeating,
                                                            buffer),
                                                    state.lightCoords,
                                                    -1,
                                                    part));
        }
        poses.popPose();
    }

    public static final class State extends BlockEntityRenderState {
        public boolean active;
        public Direction facing;
        public PWRWreckMeshes.Loaded meshes;
        public PWRWreckSkins.Skin skins;
        public boolean repeating;
        public PWRSpriteRepeats.Request[] repeatFrames = new PWRSpriteRepeats.Request[0];
        public RenderType[] types = new RenderType[0];
    }
}
