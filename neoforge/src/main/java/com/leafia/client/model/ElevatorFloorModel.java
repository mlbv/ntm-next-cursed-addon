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

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.client.model.PaintableDuctModel;
import com.hbm.client.model.QuadLighting;
import com.hbm.client.model.SimpleBlockModel;
import com.hbm.util.Facing;
import com.leafia.blockentity.machine.elevator.ElevatorFloorBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import org.joml.Vector3f;

public record ElevatorFloorModel() implements SimpleBlockModel {
    @Override
    public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
        var id = BuiltInRegistries.BLOCK.getKey(block);
        return new Root(
                id.withPath("block/" + id.getPath()), state.getValue(MultiblockCoreBlock.FACING));
    }

    private record Root(Identifier carrier, Direction facing)
            implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(carrier);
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
            var carrier = baker.getModel(root.carrier());
            var slots = carrier.getTopTextureSlots();
            int yaw =
                    switch (root.facing()) {
                        case NORTH -> 180;
                        case SOUTH -> 0;
                        case WEST -> 270;
                        case EAST -> 90;
                        default ->
                                throw new IllegalArgumentException(
                                        "Vertical elevator floor facing");
                    };
            var frames =
                    new SimpleModelWrapper(
                            carrier.bakeTopGeometry(
                                    slots, baker, BlockModelRotation.get(Facing.ry(yaw))),
                            false,
                            carrier.resolveParticleMaterial(slots, baker));
            return new Baked(frames, root.facing());
        }
    }

    public static final class Baked implements BlockStateModel {
        private final BlockStateModelPart frames;
        private final Direction facing;

        private Baked(BlockStateModelPart frames, Direction facing) {
            this.frames = frames;
            this.facing = facing;
        }

        @Override
        public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
            output.add(frames);
        }

        @Override
        public Material.Baked particleMaterial() {
            return frames.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return frames.materialFlags() | BakedQuad.FLAG_TRANSLUCENT | BakedQuad.FLAG_ANIMATED;
        }

        private BlockState paint(BlockAndTintGetter level, BlockPos position) {
            var owner = level.getBlockEntity(position);
            if (owner instanceof ElevatorFloorBlockEntity floor) {
                var paint = floor.paint();
                if (paint != null) return paint;
            }
            return BuiltInRegistries.BLOCK
                    .getOptional(Identifier.parse("hbm:block_steel"))
                    .orElseThrow()
                    .defaultBlockState();
        }

        private void visit(BlockAndTintGetter level, BlockPos position, Visitor visitor) {
            var paint = paint(level, position);
            var model =
                    Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(paint);
            var lateral = facing.getCounterClockWise();
            for (int y = 0; y < 3; y++)
                for (int x = -1; x <= 1; x++) {
                    if (x == 0 && y < 2) continue;
                    int dx = lateral.getStepX() * x, dz = lateral.getStepZ() * x;
                    var cell = position.offset(dx, y, dz);
                    var parts = new ArrayList<BlockStateModelPart>();
                    model.collectParts(RandomSource.create(paint.getSeed(cell)), parts);
                    for (var part : parts) visitor.accept(part, paint, cell, dx, y, dz);
                }
        }

        private interface Visitor {
            void accept(
                    BlockStateModelPart part,
                    BlockState paint,
                    BlockPos cell,
                    int dx,
                    int dy,
                    int dz);
        }

        @Override
        public void collectParts(
                BlockAndTintGetter level,
                BlockPos position,
                BlockState state,
                RandomSource random,
                List<BlockStateModelPart> output) {
            visit(
                    level,
                    position,
                    (part, paint, cell, dx, dy, dz) -> {
                        var quads = new QuadCollection.Builder();
                        for (var quad : part.getQuads(facing))
                            quads.addUnculledFace(posed(quad, paint, level, cell, dx, dy, dz));
                        for (var quad : part.getQuads(null))
                            quads.addUnculledFace(posed(quad, paint, level, cell, dx, dy, dz));
                        output.add(
                                new SimpleModelWrapper(
                                        quads.build(),
                                        part.useAmbientOcclusion(),
                                        part.particleMaterial()));
                    });
            output.add(frames);
        }

        private static BakedQuad posed(
                BakedQuad quad,
                BlockState paint,
                BlockAndTintGetter level,
                BlockPos cell,
                int dx,
                int dy,
                int dz) {
            var original = quad.materialInfo();
            int color =
                    original.isTinted()
                            ? PaintableDuctModel.Baked.camoTint(
                                    paint, level, cell, original.tintIndex())
                            : -1;
            final TextureAtlasSprite sprite = original.sprite();
            final RenderType itemType = original.itemRenderType();
            final int emission = original.lightEmission();
            var info =
                    new BakedQuad.MaterialInfo(
                            sprite,
                            original.layer(),
                            itemType,
                            original.itemGlintRenderType(),
                            original.itemGlintSpecialRenderType(),
                            CuboidFace.NO_TINT,
                            original.shadeDirectionOverride(),
                            emission,
                            original.ambientOcclusion() && true);
            ((com.hbm.interfaces.injected.QuadLightOriginAccess) (java.lang.Object) (info))
                    .hbm$setLightOrigin(QuadLighting.cell(dx, dy, dz));
            var colors = quad.bakedColors();
            return new BakedQuad(
                    new Vector3f(quad.position0()).add(dx, dy, dz),
                    new Vector3f(quad.position1()).add(dx, dy, dz),
                    new Vector3f(quad.position2()).add(dx, dy, dz),
                    new Vector3f(quad.position3()).add(dx, dy, dz),
                    quad.packedUV0(),
                    quad.packedUV1(),
                    quad.packedUV2(),
                    quad.packedUV3(),
                    quad.direction(),
                    info,
                    quad.bakedNormals(),
                    BakedColors.of(
                            ARGB.multiply(colors.color(0), color),
                            ARGB.multiply(colors.color(1), color),
                            ARGB.multiply(colors.color(2), color),
                            ARGB.multiply(colors.color(3), color)));
        }
    }
}
