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

package com.leafia.client.model;

import com.hbm.client.model.BlockModel;
import com.hbm.client.model.Boxes;
import com.hbm.client.model.QuadLighting;
import com.hbm.client.model.SimpleBlockModel;
import com.leafia.blockentity.machine.lftr.MSRArbitraryBlockEntity;
import com.mojang.blaze3d.platform.Transparency;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class MSRArbitraryModel implements BlockStateModel {
    private final BlockStateModelPart base;
    private final Material.Baked particle;

    private MSRArbitraryModel(BlockStateModelPart base, Material.Baked particle) {
        this.base = base;
        this.particle = particle;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(base);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return BakedQuad.FLAG_ANIMATED;
    }

    private static Material.Baked displayMaterial(BlockState state) {
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(0), parts);
        for (var part : parts) {
            var quads = part.getQuads(Direction.NORTH);
            if (!quads.isEmpty())
                return new Material.Baked(quads.getFirst().materialInfo().sprite(), false);
        }
        return model.particleMaterial();
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        output.add(base);
        if (!(level.getBlockEntity(position) instanceof MSRArbitraryBlockEntity entity)) return;
        var display = entity.display();
        if (display.isEmpty()) return;
        Material.Baked material =
                displayMaterial(((BlockItem) display.getItem()).getBlock().defaultBlockState());
        var info =
                QuadLighting.copy(
                        BakedQuad.MaterialInfo.of(
                                material,
                                Transparency.TRANSPARENT,
                                -1,
                                false ? null : Direction.UP,
                                0),
                        QuadLighting.OWN_BLOCK,
                        false);
        QuadCollection.Builder quads = new QuadCollection.Builder();
        for (Direction face : Direction.VALUES) {
            float[] positions = faceVertices(face);
            Vector3f[] points = new Vector3f[4];
            for (int index = 0; index < 4; index++)
                points[index] =
                        new Vector3f(
                                positions[index * 3],
                                positions[index * 3 + 1],
                                positions[index * 3 + 2]);
            var sprite = material.sprite();
            quads.addUnculledFace(
                    new BakedQuad(
                            points[0],
                            points[1],
                            points[2],
                            points[3],
                            UVPair.pack(sprite.getU(0), sprite.getV(1)),
                            UVPair.pack(sprite.getU(1), sprite.getV(1)),
                            UVPair.pack(sprite.getU(1), sprite.getV(0)),
                            UVPair.pack(sprite.getU(0), sprite.getV(0)),
                            face.getOpposite(),
                            info));
        }
        output.add(new SimpleModelWrapper(quads.build(), false, material));
    }

    public static float[] faceVertices(Direction face) {
        Direction right =
                switch (face) {
                    case NORTH -> Direction.EAST;
                    case SOUTH -> Direction.WEST;
                    case EAST -> Direction.SOUTH;
                    case WEST -> Direction.NORTH;
                    case UP, DOWN -> Direction.WEST;
                };
        Direction up =
                switch (face) {
                    case UP -> Direction.NORTH;
                    case DOWN -> Direction.SOUTH;
                    default -> Direction.UP;
                };
        float[] vertices = new float[12];
        float[] xs = {-.375F, .375F, .375F, -.375F}, ys = {-.375F, -.375F, .375F, .375F};
        for (int index = 0; index < 4; index++) {
            vertices[index * 3] =
                    .5F
                            - .502F * face.getStepX()
                            + xs[index] * right.getStepX()
                            + ys[index] * up.getStepX();
            vertices[index * 3 + 1] =
                    .5F
                            - .502F * face.getStepY()
                            + xs[index] * right.getStepY()
                            + ys[index] * up.getStepY();
            vertices[index * 3 + 2] =
                    .5F
                            - .502F * face.getStepZ()
                            + xs[index] * right.getStepZ()
                            + ys[index] * up.getStepZ();
        }
        return vertices;
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return null;
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        collectParts(level, position, state, random, parts);
        for (var part : parts) part.emitQuads(emitter, cullTest);
    }

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(BlockModel.base(block));
        }
    }

    public record Root(Identifier model) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(model);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var carrier = baker.getModel(model);
            var slots = carrier.getTopTextureSlots();
            var material = carrier.resolveParticleMaterial(slots, baker);
            return new MSRArbitraryModel(
                    new SimpleModelWrapper(
                            carrier.bakeTopGeometry(slots, baker, Boxes.IDENTITY),
                            carrier.getTopAmbientOcclusion(),
                            material),
                    material);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
