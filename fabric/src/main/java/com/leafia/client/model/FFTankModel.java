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
import com.hbm.client.model.SimpleBlockModel;
import com.leafia.blocks.machine.storage.FFTankBlock;
import com.mojang.math.Transformation;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class FFTankModel implements BlockStateModel {
    private final BlockStateModelPart body, frame;
    private final Material.Baked particle;

    private FFTankModel(
            BlockStateModelPart body, BlockStateModelPart frame, Material.Baked particle) {
        this.body = body;
        this.frame = frame;
        this.particle = particle;
    }

    private static boolean covered(BlockAndTintGetter level, BlockPos position) {
        var roof = position.above(3);
        var state = level.getBlockState(roof);
        return Block.isShapeFullBlock(state.getShape(level, roof));
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(body);
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        output.add(body);
        if (covered(level, position)) output.add(frame);
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return covered(level, position);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return body.materialFlags() | frame.materialFlags();
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        body.emitQuads(emitter, cullTest);
        if (covered(level, position)) frame.emitQuads(emitter, cullTest);
    }

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(
                    BlockModel.base(block),
                    BlockModel.base(block).withSuffix("_frame"),
                    state.getValue(FFTankBlock.FACING));
        }
    }

    public record Root(Identifier body, Identifier frame, Direction facing)
            implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(body);
            resolver.markDependency(frame);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            float yaw =
                    switch (facing) {
                        case NORTH -> 180;
                        case SOUTH -> 0;
                        case EAST -> 90;
                        case WEST -> 270;
                        default ->
                                throw new IllegalArgumentException(
                                        "FFtank requires horizontal facing " + facing);
                    };
            var pose =
                    Boxes.pose(
                            new Transformation(
                                    new Matrix4f().rotateY((float) Math.toRadians(yaw))));
            var b = baker.getModel(body);
            var bs = b.getTopTextureSlots();
            var particle = b.resolveParticleMaterial(bs, baker);
            var f = baker.getModel(frame);
            var fs = f.getTopTextureSlots();
            return new FFTankModel(
                    new SimpleModelWrapper(b.bakeTopGeometry(bs, baker, pose), false, particle),
                    new SimpleModelWrapper(f.bakeTopGeometry(fs, baker, pose), false, particle),
                    particle);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
