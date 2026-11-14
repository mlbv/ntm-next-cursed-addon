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

import com.leafia.entity.effect.PWRDebrisEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class PWRDebrisRenderer
        extends EntityRenderer<PWRDebrisEntity, PWRDebrisRenderer.State> {
    public PWRDebrisRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static Matrix4f pose(int id, float last, float rotation, float partial) {
        return new Matrix4f()
                .translation(0, .125F, 0)
                .rotateY((float) Math.toRadians(id % 360))
                .rotate(
                        (float) Math.toRadians(Mth.lerp(partial, last, rotation)),
                        new Vector3f(1, 1, 1).normalize());
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PWRDebrisEntity entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.pose = pose(entity.getId(), entity.lastRot, entity.rot, partial);
        state.meshes = PWRDebrisMeshes.get(entity.kind());
        state.skin = PWRWreckSkins.get(entity.original());
        state.types = new RenderType[state.meshes.parts().size()];
        state.requests = new PWRSpriteRepeats.Request[state.types.length];
        for (int i = 0; i < state.types.length; i++) {
            var face = state.meshes.parts().get(i).face();
            var sprite = state.skin.material(face).sprite();
            if (state.meshes.repeating() && sprite.isAnimated())
                state.requests[i] = PWRSpriteRepeats.request(sprite);
            state.types[i] =
                    RenderTypes.entityCutoutCull(
                            state.skin.texture(face, state.meshes.repeating()));
        }
    }

    @Override
    public void submit(
            State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.mulPose(state.pose);
        for (int i = 0; i < state.types.length; i++) {
            var request = state.requests[i];
            if (request != null && !request.ensureNative()) continue;
            var part = state.meshes.parts().get(i);
            collector
                    .order(i)
                    .submitCustomGeometry(
                            poses,
                            state.types[i],
                            (pose, buffer) ->
                                    state.meshes
                                            .mesh()
                                            .renderPart(
                                                    pose,
                                                    state.skin.wrap(
                                                            part.face(),
                                                            state.meshes.repeating(),
                                                            buffer),
                                                    state.lightCoords,
                                                    -1,
                                                    part.id()));
        }
        poses.popPose();
    }

    public static final class State extends EntityRenderState {
        public Matrix4f pose;
        public PWRDebrisMeshes.Loaded meshes;
        public PWRWreckSkins.Skin skin;
        public RenderType[] types = new RenderType[0];
        public PWRSpriteRepeats.Request[] requests = new PWRSpriteRepeats.Request[0];
    }
}
