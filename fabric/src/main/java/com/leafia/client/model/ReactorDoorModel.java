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
import com.hbm.client.model.DoorModel;
import com.hbm.client.model.ObjUnbakedGeometry;
import com.hbm.client.model.SimpleBlockModel;
import com.hbm.util.Facing;
import com.leafia.blockentity.ReactorDoorBlockEntity;
import com.leafia.client.render.ReactorDoor;
import com.leafia.client.render.ReactorDoorMeshes;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public record ReactorDoorModel() implements SimpleBlockModel {
    private static final String[] FRAMES = {"FrameA", "FrameB"};

    private record Frame(TextureAtlasSprite sprite, Direction facing, boolean frameA) {}

    private static final RendererReloadCache<Frame, BlockStateModelPart> FRAME_PARTS =
            new RendererReloadCache<>(
                    frame -> {
                        var pose =
                                BlockModelRotation.get(
                                        Facing.yawRotation(frame.facing(), 90)
                                                .compose(
                                                        Facing.ry(
                                                                ReactorDoor.KIND
                                                                        .getRenderDefinition()
                                                                        .getYaw())));
                        var offset = ReactorDoor.KIND.getRenderDefinition().getOffset();
                        var material = new Material.Baked(frame.sprite(), false);
                        var quads =
                                ObjUnbakedGeometry.bakeGroups(
                                        List.of(
                                                new ObjUnbakedGeometry.Group(
                                                        ReactorDoorMeshes.mesh(),
                                                        new String[] {
                                                            frame.frameA() ? "FrameA" : "FrameB"
                                                        },
                                                        material,
                                                        pose)),
                                        List.of(),
                                        offset.x(),
                                        offset.y(),
                                        offset.z(),
                                        new ObjUnbakedGeometry.Overrides(null, FRAMES, null, null));
                        return new SimpleModelWrapper(quads, false, material);
                    });

    @Override
    public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
        return new Root(DoorModel.Root.of(state));
    }

    private record Root(DoorModel.Root wall) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            wall.resolveDependencies(resolver);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            return new Baked(
                    wall.bake(state, baker), wall.state().getValue(MultiblockCoreBlock.FACING));
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return wall.visualEqualityGroup(state);
        }
    }

    static TextureAtlasSprite sprite(BlockState paint) {
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(paint);
        var parts = new ArrayList<BlockStateModelPart>();
        model.collectParts(RandomSource.create(0), parts);
        for (var part : parts)
            for (var quad : part.getQuads(Direction.NORTH)) return quad.materialInfo().sprite();
        return model.particleMaterial().sprite();
    }

    public static final class Baked implements BlockStateModel {
        private final BlockStateModel wall;
        private final Direction facing;

        private Baked(BlockStateModel wall, Direction facing) {
            this.wall = wall;
            this.facing = facing;
        }

        @Override
        public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
            wall.collectParts(random, output);
        }

        @Override
        public Material.Baked particleMaterial() {
            return wall.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return wall.materialFlags() | BakedQuad.FLAG_TRANSLUCENT | BakedQuad.FLAG_ANIMATED;
        }

        private void frames(
                BlockAndTintGetter level, BlockPos position, List<BlockStateModelPart> output) {
            if (!(level.getBlockEntity(position) instanceof ReactorDoorBlockEntity door)) return;
            output.add(FRAME_PARTS.get(new Frame(sprite(door.paintA()), facing, true)));
            output.add(FRAME_PARTS.get(new Frame(sprite(door.paintB()), facing, false)));
        }

        @Override
        public @Nullable Object createGeometryKey(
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
            wall.emitQuads(emitter, level, position, state, random, cullTest);
            var parts = new ArrayList<BlockStateModelPart>();
            frames(level, position, parts);
            for (var part : parts) part.emitQuads(emitter, cullTest);
        }
    }
}
