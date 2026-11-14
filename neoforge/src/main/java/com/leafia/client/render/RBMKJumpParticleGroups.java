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

import com.hbm.render.util.Vertices;
import com.leafia.client.RBMKJumpReplay;
import com.leafia.client.particle.RBMKJumpBodyParticle;
import com.leafia.client.particle.RBMKJumpJetParticle;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;

public final class RBMKJumpParticleGroups {
    private RBMKJumpParticleGroups() {}

    public static void forEachGroup(
            BiConsumer<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> registrar) {
        registrar.accept(RBMKJumpJetParticle.GROUP, Jets::new);
        registrar.accept(RBMKJumpBodyParticle.GROUP, Bodies::new);
    }

    private record Jet(Matrix4f pose, int frame, float alpha) {}

    private static final class Jets extends ParticleGroup<RBMKJumpJetParticle> {
        Jets(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(
                Frustum frustum, Camera camera, float partial) {
            var draws = new ArrayList<Jet>();
            for (var actor : particles)
                if (actor.isAlive() && !actor.ownsVisual())
                    draws.add(
                            new Jet(
                                    actor.pose(camera, camera.position()),
                                    actor.frame(),
                                    actor.alpha()));
            return new JetState(List.copyOf(draws));
        }
    }

    private record JetState(List<Jet> draws) implements ParticleGroupRenderState {
        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState camera) {
            var poses = new PoseStack();
            for (var draw : draws) {
                poses.pushPose();
                poses.mulPose(draw.pose());
                collector.submitCustomGeometry(
                        poses,
                        RBMKJumpRenderTypes.jet(draw.alpha()),
                        (pose, output) -> {
                            float u = draw.frame() * (1 / 20F), v = u + 1 / 20F;
                            int light = LightCoordsUtil.FULL_BRIGHT,
                                    overlay = OverlayTexture.NO_OVERLAY;
                            Vertices.emit(
                                    output, pose, -1, 0, 0, -1, v, 1, overlay, light, 0, 1, 0);
                            Vertices.emit(
                                    output, pose, -1, 4, 0, -1, v, 0, overlay, light, 0, 1, 0);
                            Vertices.emit(output, pose, 1, 4, 0, -1, u, 0, overlay, light, 0, 1, 0);
                            Vertices.emit(output, pose, 1, 0, 0, -1, u, 1, overlay, light, 0, 1, 0);
                        });
                poses.popPose();
            }
        }
    }

    private record Body(
            RBMKJumpBodyParticle.Geometry geometry,
            Matrix4f pose,
            int topOffset,
            int light,
            BlockEntityRenderer renderer,
            BlockEntityRenderState state,
            boolean blocks) {}

    private static final class Bodies extends ParticleGroup<RBMKJumpBodyParticle> {
        Bodies(ParticleEngine engine) {
            super(engine);
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        @Override
        public ParticleGroupRenderState extractRenderState(
                Frustum frustum, Camera camera, float partial) {
            var draws = new ArrayList<Body>();
            var minecraft = Minecraft.getInstance();
            for (var actor : particles) {
                if (!actor.isAlive()) continue;
                boolean blocks = !actor.ownsVisual();
                if (!blocks && VisualizerRegistry.getVisualizer(actor.owner.getType()) != null)
                    continue;
                var renderer = minecraft.getBlockEntityRenderDispatcher().getRenderer(actor.owner);
                if (!blocks && renderer == null) continue;
                BlockEntityRenderState state = null;
                if (renderer != null) {
                    state = (BlockEntityRenderState) renderer.createRenderState();
                    ((BlockEntityRenderer) renderer)
                            .extractRenderState(
                                    actor.owner, state, partial, camera.position(), null);
                    if (state instanceof RBMKJumpReplay replay) replay.cursed$jumpReplay(true);
                }
                var position = actor.core;
                var cameraPos = camera.position();
                var pose =
                        new Matrix4f()
                                .translation(
                                        (float) (position.getX() - cameraPos.x),
                                        (float)
                                                (position.getY()
                                                        - cameraPos.y
                                                        + actor.height(partial)),
                                        (float) (position.getZ() - cameraPos.z));
                draws.add(
                        new Body(
                                actor.geometry(),
                                pose,
                                actor.top.getY() - position.getY(),
                                LightCoordsUtil.getLightCoords(actor.level(), actor.above),
                                renderer,
                                state,
                                blocks));
            }
            return new BodyState(List.copyOf(draws));
        }
    }

    private record BodyState(List<Body> draws) implements ParticleGroupRenderState {
        @SuppressWarnings("unchecked")
        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState camera) {
            var poses = new PoseStack();
            for (var draw : draws) {
                poses.pushPose();
                poses.mulPose(draw.pose());
                if (draw.blocks()) {
                    collector.submitCustomGeometry(
                            poses,
                            RBMKJumpRenderTypes.BLOCKS,
                            (pose, output) ->
                                    draw.geometry().core().render(pose, output, draw.light()));
                    poses.pushPose();
                    poses.translate(0, draw.topOffset(), 0);
                    collector.submitCustomGeometry(
                            poses,
                            RBMKJumpRenderTypes.BLOCKS,
                            (pose, output) ->
                                    draw.geometry().top().render(pose, output, draw.light()));
                    poses.popPose();
                }
                if (draw.renderer() != null)
                    draw.renderer().submit(draw.state(), poses, collector, camera);
                poses.popPose();
            }
        }
    }
}
