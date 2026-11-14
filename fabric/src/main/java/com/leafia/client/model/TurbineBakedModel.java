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
import com.hbm.util.Facing;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.mojang.math.Transformation;
import java.util.ArrayList;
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

public final class TurbineBakedModel implements BlockStateModel {
    private final List<BlockStateModelPart> parts;
    private final Material.Baked particle;
    private final int flags;

    private TurbineBakedModel(List<BlockStateModelPart> parts, Material.Baked particle, int flags) {
        this.parts = List.copyOf(parts);
        this.particle = particle;
        this.flags = flags;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.addAll(parts);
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
            BlockPos pos,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        for (var part : parts) part.emitQuads(emitter, cullTest);
    }

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            var part = ((TurbineComponentBlock) block).part();
            return new Root(
                    BlockModel.base(block),
                    Facing.yaw(state.getValue(TurbineComponentBlock.FACING), 180),
                    part.role() == TurbinePart.Role.BLADES);
        }
    }

    public record Root(Identifier base, float yaw, boolean shell)
            implements BlockStateModel.UnbakedRoot {
        private List<Identifier> carriers() {
            return shell ? List.of(base, base.withSuffix("_shell")) : List.of(base);
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            for (var id : carriers()) resolver.markDependency(id);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var pose =
                    Boxes.pose(
                            new Transformation(
                                    new Matrix4f().rotateY((float) Math.toRadians(yaw))));
            var parts = new ArrayList<BlockStateModelPart>();
            Material.Baked particle = null;
            int flags = 0;
            for (var id : carriers()) {
                var model = baker.getModel(id);
                var slots = model.getTopTextureSlots();
                var material = model.resolveParticleMaterial(slots, baker);
                if (particle == null) particle = material;
                var part =
                        new SimpleModelWrapper(
                                model.bakeTopGeometry(slots, baker, pose), false, material);
                parts.add(part);
                flags |= part.materialFlags();
            }
            return new TurbineBakedModel(parts, particle, flags);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
