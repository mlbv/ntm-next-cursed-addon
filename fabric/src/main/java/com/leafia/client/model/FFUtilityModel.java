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

import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.hbm.client.model.BlockModel;
import com.hbm.client.model.Boxes;
import com.hbm.client.model.Meshes;
import com.hbm.client.model.ObjUnbakedGeometry;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.blockentity.network.FFUtilityBlockEntity;
import com.leafia.blocks.network.FFUtilityBlock;
import com.mojang.blaze3d.platform.Transparency;
import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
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
import net.minecraft.world.level.material.Fluids;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

public final class FFUtilityModel implements BlockStateModel {
    public static final Identifier PUMP = Identifier.parse("leafia:models/leafia/lftr/pump.obj"),
            CONVERTER = Identifier.parse("leafia:models/leafia/lftr/converter.obj");
    private final HFRWavefrontObject mesh;
    private final boolean pump;
    private final Matrix4fc rotation;
    private final Material.Baked[] materials;
    private final Int2ObjectLinkedOpenHashMap<BlockStateModelPart> colors =
            new Int2ObjectLinkedOpenHashMap<>();
    private final BlockStateModelPart fallback;

    private FFUtilityModel(
            HFRWavefrontObject mesh, boolean pump, Matrix4fc rotation, Material.Baked[] materials) {
        this.mesh = mesh;
        this.pump = pump;
        this.rotation = rotation;
        this.materials = materials;
        fallback = part(FluidPipeTintData.DEFAULT_COLOR);
    }

    public static Matrix4f rotation(Direction facing) {
        var result = new Matrix4f();
        return switch (facing) {
            case NORTH -> result;
            case SOUTH -> result.rotateY((float) Math.PI);
            case EAST -> result.rotateY((float) -Math.PI / 2);
            case WEST -> result.rotateY((float) Math.PI / 2);
            case UP -> result.rotateX((float) Math.PI / 2);
            case DOWN -> result.rotateX((float) -Math.PI / 2);
        };
    }

    public static int color(BlockAndTintGetter level, BlockPos position) {
        return FluidPipeTintData.colorFor(
                level.getBlockEntity(position) instanceof FFUtilityBlockEntity utility
                        ? utility.fluidType()
                        : Fluids.EMPTY);
    }

    public static int pipeColor(int color) {
        return 0xFF000000
                | Math.round((color >>> 16 & 255) * 240 / 255F) << 16
                | Math.round((color >>> 8 & 255) * 240 / 255F) << 8
                | Math.round((color & 255) * 240 / 255F);
    }

    public static int boxColor(int color) {
        int sum = (color >>> 16 & 255) + (color >>> 8 & 255) + (color & 255);
        int channel = Math.round((sum > 3 * 255 * .5F ? .4F : .65F) * 255);
        return 0xFF000000 | channel << 16 | channel << 8 | channel;
    }

    private BlockStateModelPart part(int color) {
        synchronized (colors) {
            var present = colors.getAndMoveToLast(color);
            if (present != null) return present;
            var pose = Boxes.pose(new Transformation(new Matrix4f(rotation)));
            var groups = new ArrayList<ObjUnbakedGeometry.Group>(4);
            groups.add(group("pZ", materials[0], pose, pipeColor(color)));
            if (!pump) groups.add(group("nZ", materials[1], pose, pipeColor(color)));
            var body = pump ? "Cylinder" : "Cube";
            groups.add(group(body, materials[2], pose, boxColor(color)));
            groups.add(group(body, materials[3], pose, -1));
            var built =
                    new SimpleModelWrapper(
                            ObjUnbakedGeometry.bakeGroups(groups, 0, .5F, 0), false, materials[0]);
            colors.putAndMoveToLast(color, built);
            if (colors.size() > 256) colors.removeFirst();
            return built;
        }
    }

    private ObjUnbakedGeometry.Group group(
            String part, Material.Baked material, ModelState pose, int color) {
        var original =
                new ObjUnbakedGeometry.Group(
                        mesh,
                        new String[] {part},
                        material,
                        pose,
                        material.sprite().transparency().hasTransparent()
                                ? Transparency.TRANSPARENT
                                : Transparency.NONE,
                        false);
        return new ObjUnbakedGeometry.Group(
                mesh,
                original.parts(),
                material,
                pose,
                original.transparency(),
                false,
                original.uScale(),
                original.vScale(),
                color);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(fallback);
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        output.add(part(color(level, position)));
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return color(level, position);
    }

    @Override
    public Material.Baked particleMaterial() {
        return materials[0];
    }

    @Override
    public int materialFlags() {
        return fallback.materialFlags();
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        part(color(level, position)).emitQuads(emitter, cullTest);
    }

    public record Family(boolean pump) implements BlockModel<HFRWavefrontObject> {
        @Override
        public HFRWavefrontObject prepare() {
            var mesh = Meshes.load(pump ? PUMP : CONVERTER);
            requireParts(mesh, pump);
            return mesh;
        }

        @Override
        public BlockStateModel.UnbakedRoot root(
                HFRWavefrontObject mesh, Block block, BlockState state) {
            return new Root(
                    BlockModel.base(block), mesh, pump, state.getValue(FFUtilityBlock.FACING));
        }
    }

    public static void requireParts(HFRWavefrontObject mesh, boolean pump) {
        var expected = pump ? Set.of("pZ", "Cylinder") : Set.of("pZ", "nZ", "Cube");
        var actual = new HashSet<String>();
        for (var group : mesh.groups)
            if (!actual.add(group.name))
                throw new IllegalStateException("Duplicate FF utility group " + group.name);
        if (!actual.equals(expected))
            throw new IllegalStateException(
                    "Unexpected FF utility groups " + actual + "; expected " + expected);
    }

    public record Root(Identifier carrier, HFRWavefrontObject mesh, boolean pump, Direction facing)
            implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(carrier);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var base = baker.getModel(carrier);
            var slots = base.getTopTextureSlots();
            var materials = new Material.Baked[4];
            String[] names = {"ff", "ntmf", "box", "arrow"};
            for (int i = 0; i < 4; i++)
                materials[i] = BlockModel.slot(baker, base, slots, names[i]);
            return new FFUtilityModel(mesh, pump, rotation(facing), materials);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
