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
import com.hbm.client.model.Meshes;
import com.hbm.client.model.ObjUnbakedGeometry;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.blockentity.network.FFDuctBlockEntity;
import com.leafia.blocks.network.FFDuctStandardBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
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

public final class FFPipeModel implements BlockStateModel {
    public static final Identifier MESH =
            Identifier.parse("leafia:models/leafia/lftr/pipe_ff_bright_flat.obj");
    private final BlockStateModelPart[] ends;
    private final Direction first, second;
    private final Material.Baked particle;

    private FFPipeModel(
            BlockStateModelPart[] ends,
            Direction first,
            Direction second,
            Material.Baked particle) {
        this.ends = ends;
        this.first = first;
        this.second = second;
        this.particle = particle;
    }

    private int ends(BlockAndTintGetter level, BlockPos position) {
        if (first == null) return 0;
        var self = (FFDuctBlockEntity) level.getBlockEntity(position);
        int result = 0;
        if (!(level.getBlockEntity(position.relative(first)) instanceof FFDuctBlockEntity other)
                || other.fluidType() != self.fluidType()) result |= 1;
        if (!(level.getBlockEntity(position.relative(second)) instanceof FFDuctBlockEntity other)
                || other.fluidType() != self.fluidType()) result |= 2;
        return result;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(ends[ends.length - 1]);
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        output.add(ends[ends(level, position)]);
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
        return ends[0].materialFlags();
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        ends[ends(level, position)].emitQuads(emitter, cullTest);
    }

    public static Direction[] axis(int mask) {
        if (mask == 0) return null;
        for (var direction : new Direction[] {Direction.EAST, Direction.UP, Direction.SOUTH}) {
            var opposite = direction.getOpposite();
            int pair = (1 << direction.ordinal()) | (1 << opposite.ordinal());
            if ((mask & ~pair) == 0) return new Direction[] {direction, opposite};
        }
        return null;
    }

    public static String[] parts(int mask, int ends) {
        if (mask == 0) return new String[] {"pX", "nX", "pY", "nY", "pZ", "nZ"};
        var axis = axis(mask);
        if (axis != null) {
            String first =
                    switch (axis[0]) {
                        case EAST -> "pX";
                        case UP -> "pY";
                        case SOUTH -> "nZ";
                        default -> throw new IllegalStateException();
                    };
            String second =
                    switch (axis[1]) {
                        case WEST -> "nX";
                        case DOWN -> "nY";
                        case NORTH -> "pZ";
                        default -> throw new IllegalStateException();
                    };
            return new String[] {
                first + ((ends & 1) == 0 ? "f" : ""), second + ((ends & 2) == 0 ? "f" : "")
            };
        }
        boolean px = has(mask, Direction.EAST),
                nx = has(mask, Direction.WEST),
                py = has(mask, Direction.UP),
                ny = has(mask, Direction.DOWN),
                pz = has(mask, Direction.SOUTH),
                nz = has(mask, Direction.NORTH);
        var result = new ArrayList<String>(14);
        if (px) result.add("pX");
        if (nx) result.add("nX");
        if (py) result.add("pY");
        if (ny) result.add("nY");
        if (pz) result.add("nZ");
        if (nz) result.add("pZ");
        if (!px && !py && !pz) result.add("ppn");
        if (!px && !py && !nz) result.add("ppp");
        if (!nx && !py && !pz) result.add("npn");
        if (!nx && !py && !nz) result.add("npp");
        if (!px && !ny && !pz) result.add("pnn");
        if (!px && !ny && !nz) result.add("pnp");
        if (!nx && !ny && !pz) result.add("nnn");
        if (!nx && !ny && !nz) result.add("nnp");
        return result.toArray(String[]::new);
    }

    private static boolean has(int mask, Direction direction) {
        return (mask & (1 << direction.ordinal())) != 0;
    }

    public record Family() implements BlockModel<HFRWavefrontObject> {
        @Override
        public HFRWavefrontObject prepare() {
            var mesh = Meshes.load(MESH);
            for (var part :
                    new String[] {
                        "pX", "nX", "pY", "nY", "pZ", "nZ", "pXf", "nXf", "pYf", "nYf", "pZf",
                        "nZf", "ppn", "ppp", "npn", "npp", "pnn", "pnp", "nnn", "nnp"
                    }) mesh.partId(part);
            return mesh;
        }

        @Override
        public BlockStateModel.UnbakedRoot root(
                HFRWavefrontObject mesh, Block block, BlockState state) {
            return new Root(
                    BlockModel.base(block)
                            .withSuffix("_" + state.getValue(FFDuctStandardBlock.STYLE)),
                    mesh,
                    FFDuctStandardBlock.mask(state));
        }
    }

    public record Root(Identifier carrier, HFRWavefrontObject mesh, int mask)
            implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(carrier);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var base = baker.getModel(carrier);
            var slots = base.getTopTextureSlots();
            var particle = base.resolveParticleMaterial(slots, baker);
            var material = BlockModel.slot(baker, base, slots, "all");
            var overlay = BlockModel.slot(baker, base, slots, "overlay");
            var axis = axis(mask);
            var models = new BlockStateModelPart[axis == null ? 1 : 4];
            for (int ends = 0; ends < models.length; ends++)
                models[ends] =
                        new SimpleModelWrapper(
                                ObjUnbakedGeometry.bakeGroupsWithOverlay(
                                        mesh,
                                        parts(mask, ends),
                                        material,
                                        overlay,
                                        BlockModelRotation.IDENTITY,
                                        0,
                                        .5F,
                                        0,
                                        1),
                                false,
                                particle);
            return new FFPipeModel(
                    models, axis == null ? null : axis[0], axis == null ? null : axis[1], particle);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
