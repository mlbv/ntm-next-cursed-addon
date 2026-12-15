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
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.model.baked.BakedMesh;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

public final class RBMKJumpBlockMeshes {
    private static final Map<Key, Geometry> GEOMETRY = new HashMap<>();

    private RBMKJumpBlockMeshes() {}

    public static final class Geometry {
        private final Key key;
        public final Model model;

        private Geometry(Key key) {
            this.key = key;
            model =
                    new SingleMeshModel(
                            new BakedMesh(
                                    key.positions,
                                    key.uv,
                                    key.normals,
                                    key.colors,
                                    key.overlays,
                                    key.floors,
                                    key.state),
                            RBMKJumpRenderTypes.BLOCK_MATERIAL);
        }

        public int vertices() {
            return key.colors.length;
        }

        public void render(PoseStack.Pose pose, VertexConsumer output, int light) {
            for (int vertex = 0; vertex < key.colors.length; vertex++)
                Vertices.emit(
                        output,
                        pose,
                        key.positions[vertex * 3],
                        key.positions[vertex * 3 + 1],
                        key.positions[vertex * 3 + 2],
                        key.colors[vertex],
                        key.uv[vertex * 2],
                        key.uv[vertex * 2 + 1],
                        key.overlays[vertex],
                        LightCoordsUtil.max(light, key.floors[vertex]),
                        key.normals[vertex * 3],
                        key.normals[vertex * 3 + 1],
                        key.normals[vertex * 3 + 2]);
        }
    }

    private record Key(
            BlockState state,
            float[] positions,
            float[] uv,
            float[] normals,
            int[] colors,
            int[] overlays,
            int[] floors) {
        @Override
        public int hashCode() {
            int hash = state.hashCode();
            hash = 31 * hash + Arrays.hashCode(positions);
            hash = 31 * hash + Arrays.hashCode(uv);
            hash = 31 * hash + Arrays.hashCode(normals);
            hash = 31 * hash + Arrays.hashCode(colors);
            hash = 31 * hash + Arrays.hashCode(overlays);
            return 31 * hash + Arrays.hashCode(floors);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key
                    && state == key.state
                    && Arrays.equals(positions, key.positions)
                    && Arrays.equals(uv, key.uv)
                    && Arrays.equals(normals, key.normals)
                    && Arrays.equals(colors, key.colors)
                    && Arrays.equals(overlays, key.overlays)
                    && Arrays.equals(floors, key.floors);
        }
    }

    public static Geometry bake(
            ClientLevel level,
            BlockPos sourceContext,
            BlockState state,
            LongOpenHashSet dependencies) {
        var minecraft = Minecraft.getInstance();
        var vertices = new Capture();
        var model = minecraft.getModelManager().getBlockStateModelSet().get(state);
        BlockModelLighter.enableCaching();
        try {
            var renderer =
                    Renderer.get()
                            .altModelBlockRenderer(
                                    minecraft.options.ambientOcclusion().get(),
                                    true,
                                    minecraft.getBlockColors());
            var emitter =
                    Renderer.get()
                            .quadEmitter(
                                    quad -> {
                                        vertices.emission = quad.emissive() ? 15 : 0;
                                        quad.buffer(OverlayTexture.NO_OVERLAY, vertices);
                                    });
            renderer.tesselateBlock(
                    emitter,
                    0,
                    0,
                    0,
                    new Context(level, dependencies),
                    sourceContext,
                    state,
                    model,
                    state.getSeed(sourceContext));
        } finally {
            BlockModelLighter.clearCache();
        }
        var key =
                new Key(
                        state,
                        vertices.positions.toFloatArray(),
                        vertices.uv.toFloatArray(),
                        vertices.normals.toFloatArray(),
                        vertices.colors.toIntArray(),
                        vertices.overlays.toIntArray(),
                        vertices.floors.toIntArray());
        return GEOMETRY.computeIfAbsent(key, Geometry::new);
    }

    public static void clear() {
        GEOMETRY.clear();
    }

    private record Context(ClientLevel level, LongOpenHashSet dependencies)
            implements BlockAndTintGetter {
        private void read(BlockPos position) {
            dependencies.add(position.asLong());
        }

        @Override
        public CardinalLighting cardinalLighting() {
            return level.cardinalLighting();
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return level.getLightEngine();
        }

        @Override
        public int getBlockTint(BlockPos position, ColorResolver resolver) {
            read(position);
            return level.getBlockTint(position, resolver);
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos position) {
            read(position);
            return level.getBlockEntity(position);
        }

        @Override
        public BlockState getBlockState(BlockPos position) {
            read(position);
            return level.getBlockState(position);
        }

        @Override
        public FluidState getFluidState(BlockPos position) {
            read(position);
            return level.getFluidState(position);
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinY() {
            return level.getMinY();
        }
    }

    private static final class Capture implements VertexConsumer {
        final FloatArrayList positions = new FloatArrayList(),
                uv = new FloatArrayList(),
                normals = new FloatArrayList();
        final IntArrayList colors = new IntArrayList(),
                overlays = new IntArrayList(),
                floors = new IntArrayList();
        int emission;

        @Override
        public void addVertex(
                float x,
                float y,
                float z,
                int color,
                float u,
                float v,
                int overlay,
                int light,
                float nx,
                float ny,
                float nz) {
            positions.add(x);
            positions.add(y);
            positions.add(z);
            uv.add(u);
            uv.add(v);
            normals.add(nx);
            normals.add(ny);
            normals.add(nz);
            colors.add(color);
            overlays.add(overlay);
            floors.add(LightCoordsUtil.pack(emission, emission));
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setColor(int color) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            throw new IllegalStateException("Expected complete baked block vertex");
        }
    }
}
