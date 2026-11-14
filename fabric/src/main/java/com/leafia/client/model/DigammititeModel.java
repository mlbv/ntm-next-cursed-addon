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
import com.leafia.blocks.generic.DigammititeBlock;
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

public final class DigammititeModel implements BlockStateModel {
    private final BlockStateModelPart[] parts;
    private final Material.Baked particle;

    private DigammititeModel(BlockStateModelPart[] parts, Material.Baked particle) {
        this.parts = parts;
        this.particle = particle;
    }

    private static int variant(BlockPos position) {
        long value =
                position.getX() * 3129871L
                        ^ (long) position.getY() * 116129781L
                        ^ (long) position.getZ();
        value = value * value * 42317861L + value * 11L;
        int variant = (int) (value >> 16 & 3L);
        return variant == 2 ? 1 : variant;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(parts[0]);
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        output.add(parts[variant(position)]);
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return variant(position);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return parts[0].materialFlags() | parts[1].materialFlags() | parts[3].materialFlags();
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        parts[variant(position)].emitQuads(emitter, cullTest);
    }

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(BlockModel.base(block), state.getValue(DigammititeBlock.LEVEL));
        }
    }

    public record Root(Identifier base, int level) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            for (int variant : new int[] {0, 1, 3})
                resolver.markDependency(base.withSuffix("_" + level + "_" + variant));
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var parts = new BlockStateModelPart[4];
            Material.Baked particle = null;
            var pose = Boxes.pose(new Transformation(new Matrix4f()));
            for (int variant : new int[] {0, 1, 3}) {
                var model = baker.getModel(base.withSuffix("_" + level + "_" + variant));
                var slots = model.getTopTextureSlots();
                var sprite = model.resolveParticleMaterial(slots, baker);
                if (variant == 0) particle = sprite;
                parts[variant] =
                        new SimpleModelWrapper(
                                model.bakeTopGeometry(slots, baker, pose), true, sprite);
            }
            parts[2] = parts[1];
            return new DigammititeModel(parts, particle);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
