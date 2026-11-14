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
import com.hbm.client.model.ObjUnbakedGeometry;
import com.hbm.client.model.SimpleBlockModel;
import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blocks.machine.pwr.PWRWreckBlock;
import com.leafia.client.render.PWRWreckMeshes;
import com.leafia.client.render.PWRWreckPose;
import com.leafia.client.render.PWRWreckSkins;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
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
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class PWRWreckModel implements BlockStateModel {
    private record Key(BlockState wreck, BlockState original) {}

    private final Material.Baked particle;
    private final RendererReloadCache<Key, BlockStateModelPart> cold =
            new RendererReloadCache<>(PWRWreckModel::bakeCold);

    private PWRWreckModel(Material.Baked particle) {
        this.particle = particle;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {}

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return BakedQuad.FLAG_ANIMATED;
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        if (!(level.getBlockEntity(position) instanceof PWRWreckBlockEntity entity)) return;
        var display = entity.display();
        var variant = ((PWRWreckBlock) state.getBlock()).variant(state);
        if (display.original() != null && !PWRWreckMeshes.runtime(variant, display))
            output.add(cold.get(new Key(state, display.original())));
    }

    private static BlockStateModelPart bakeCold(Key key) {
        var variant = ((PWRWreckBlock) key.wreck().getBlock()).variant(key.wreck());
        var meshes = PWRWreckMeshes.get(variant);
        var skins = PWRWreckSkins.get(key.original());
        var pose = PWRWreckPose.apply(new Matrix4f(), key.wreck().getValue(PWRWreckBlock.FACING));
        var groups = new ArrayList<ObjUnbakedGeometry.Group>(meshes.parts().size());
        for (var part : meshes.parts())
            groups.add(
                    ObjUnbakedGeometry.Group.rawCutout(
                            meshes.twoSided(),
                            new String[] {meshes.source().groups[part.id()].name},
                            skins.material(part.face()),
                            pose));
        return new SimpleModelWrapper(
                ObjUnbakedGeometry.bakeGroups(groups, 0, .5F, 0), false, skins.particle());
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return level.getBlockEntity(position) instanceof PWRWreckBlockEntity entity
                ? entity.display()
                : null;
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        var parts = new ArrayList<BlockStateModelPart>(1);
        collectParts(level, position, state, random, parts);
        for (var part : parts) part.emitQuads(emitter, cullTest);
    }

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(BlockModel.base(block));
        }
    }

    public record Root(Identifier carrier) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(carrier);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var model = baker.getModel(carrier);
            return new PWRWreckModel(
                    model.resolveParticleMaterial(model.getTopTextureSlots(), baker));
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
