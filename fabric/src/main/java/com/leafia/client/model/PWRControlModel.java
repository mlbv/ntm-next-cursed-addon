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
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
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

public final class PWRControlModel implements BlockStateModel {
    private final BlockStateModelPart body, top, bottom;
    private final Material.Baked particle;

    private PWRControlModel(
            BlockStateModelPart body,
            BlockStateModelPart top,
            BlockStateModelPart bottom,
            Material.Baked particle) {
        this.body = body;
        this.top = top;
        this.bottom = bottom;
        this.particle = particle;
    }

    private static boolean control(BlockState state) {
        return state.getBlock() instanceof PWRColumnBlock column
                && column.kind == PWRColumnBlock.Kind.CONTROL;
    }

    private static int ends(BlockAndTintGetter level, BlockPos position) {
        return (control(level.getBlockState(position.above())) ? 0 : 1)
                | (control(level.getBlockState(position.below())) ? 0 : 2);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(body);
        output.add(top);
        output.add(bottom);
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        output.add(body);
        int ends = ends(level, position);
        if ((ends & 1) != 0) output.add(top);
        if ((ends & 2) != 0) output.add(bottom);
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return ends(level, position);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return body.materialFlags() | top.materialFlags() | bottom.materialFlags();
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
        int ends = ends(level, position);
        if ((ends & 1) != 0) top.emitQuads(emitter, cullTest);
        if ((ends & 2) != 0) bottom.emitQuads(emitter, cullTest);
    }

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(BlockModel.base(block));
        }
    }

    public record Root(Identifier base) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
            resolver.markDependency(base.withSuffix("_top"));
            resolver.markDependency(base.withSuffix("_bottom"));
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            return baker.compute(new Shared(this));
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }

    private record Shared(Root root) implements ModelBaker.SharedOperationKey<BlockStateModel> {
        @Override
        public BlockStateModel compute(ModelBaker baker) {
            var body = baker.getModel(root.base);
            var slots = body.getTopTextureSlots();
            var particle = body.resolveParticleMaterial(slots, baker);
            return new PWRControlModel(
                    part(baker, root.base, particle),
                    part(baker, root.base.withSuffix("_top"), particle),
                    part(baker, root.base.withSuffix("_bottom"), particle),
                    particle);
        }

        private static BlockStateModelPart part(
                ModelBaker baker, Identifier id, Material.Baked particle) {
            var model = baker.getModel(id);
            return new SimpleModelWrapper(
                    model.bakeTopGeometry(model.getTopTextureSlots(), baker, Boxes.IDENTITY),
                    false,
                    particle);
        }
    }
}
