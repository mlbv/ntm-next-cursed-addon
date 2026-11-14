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

import com.hbm.client.model.SimpleBlockModel;
import com.leafia.blocks.generic.BaleoniteBlock;
import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BaleoniteModel implements BlockStateModel {
    public static Factory FACTORY = BaleoniteModel::new;
    private final BlockStateModelPart[] parts = new BlockStateModelPart[4];
    private final int heat;

    public BaleoniteModel(ModelBaker baker, int heat) {
        this.heat = heat;
        for (int variant = 0; variant < 4; variant++)
            parts[variant] = new Variant(model(heat, variant)).bake(baker);
    }

    private static Identifier model(int heat, int variant) {
        return Identifier.parse("leafia:block/baleonite_" + heat + "_" + variant);
    }

    public static int variant(BlockPos pos) {
        long value = (pos.getX() * 3129871L) ^ (long) pos.getY() * 116129781L ^ (long) pos.getZ();
        value = value * value * 42317861L + value * 11L;
        return (int) (value >> 16 & 3L);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(parts[0]);
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        output.add(parts[variant(pos)]);
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return new Skin(heat, variant(pos));
    }

    @Override
    public Material.Baked particleMaterial() {
        return parts[0].particleMaterial();
    }

    @Override
    public int materialFlags() {
        int flags = 0;
        for (var part : parts) flags |= part.materialFlags();
        return flags;
    }

    public interface Factory {
        BaleoniteModel create(ModelBaker baker, int heat);
    }

    private record Skin(int heat, int variant) {}

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(state.getValue(BaleoniteBlock.LEVEL));
        }
    }

    private record Root(int heat) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            for (int variant = 0; variant < 4; variant++)
                resolver.markDependency(model(heat, variant));
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            return baker.compute(new Key(this));
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }

    private record Key(Root root) implements ModelBaker.SharedOperationKey<BlockStateModel> {
        @Override
        public BlockStateModel compute(ModelBaker baker) {
            return FACTORY.create(baker, root.heat());
        }
    }
}
