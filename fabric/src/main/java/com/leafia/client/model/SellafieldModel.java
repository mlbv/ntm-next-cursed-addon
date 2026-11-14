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

import com.hbm.blocks.generic.SellafieldBlock;
import com.hbm.client.model.BlockModel;
import com.hbm.client.model.Boxes;
import com.hbm.client.model.SimpleBlockModel;
import com.leafia.world.SellafieldAppearance;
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
import org.jspecify.annotations.Nullable;

public final class SellafieldModel implements BlockStateModel {
    private final BlockStateModelPart[] parts;
    private final Material.Baked particle;
    private final int flags;

    private SellafieldModel(BlockStateModelPart[] parts, Material.Baked particle) {
        this.parts = parts;
        this.particle = particle;
        int flags = 0;
        for (var part : parts) flags |= part.materialFlags();
        this.flags = flags;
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
        output.add(parts[SellafieldAppearance.variant(position)]);
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return parts[SellafieldAppearance.variant(position)];
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return flags;
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        parts[SellafieldAppearance.variant(position)].emitQuads(emitter, cullTest);
    }

    public record Family(boolean active) implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(
                    BlockModel.base(block), active ? state.getValue(SellafieldBlock.LEVEL) : -1);
        }
    }

    public record Root(Identifier base, int level) implements BlockStateModel.UnbakedRoot {
        private Identifier carrier(int variant) {
            return base.withSuffix((level < 0 ? "" : "_" + level) + "_" + variant);
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            for (int variant = 0; variant < 4; variant++) resolver.markDependency(carrier(variant));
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
            var parts = new BlockStateModelPart[4];
            Material.Baked particle = null;
            for (int variant = 0; variant < 4; variant++) {
                var carrier = baker.getModel(root.carrier(variant));
                var slots = carrier.getTopTextureSlots();
                var sprite = carrier.resolveParticleMaterial(slots, baker);
                if (variant == 0) particle = sprite;
                parts[variant] =
                        new SimpleModelWrapper(
                                carrier.bakeTopGeometry(slots, baker, Boxes.IDENTITY),
                                true,
                                sprite);
            }
            return new SellafieldModel(parts, particle);
        }
    }
}
