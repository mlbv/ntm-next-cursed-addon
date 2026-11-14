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
import com.hbm.client.model.SimpleBlockModel;
import com.leafia.blocks.generic.CatwalkRailingBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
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

import static com.leafia.blocks.generic.CatwalkRailingBlock.*;

public record CatwalkRailingModel() implements SimpleBlockModel {
    public static final Identifier MESH =
            Identifier.parse("leafia:models/leafia/catwalks/railings/curved.obj");
    public static final int POS_X_NZ = 1 << 8,
            POS_X_PZ = 1 << 9,
            POS_Z_NX = 1 << 10,
            POS_Z_PX = 1 << 11,
            NEG_X_NZ = 1 << 12,
            NEG_X_PZ = 1 << 13,
            NEG_Z_NX = 1 << 14,
            NEG_Z_PX = 1 << 15;

    @Override
    public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
        return new Root(BlockModel.base(block), CatwalkRailingBlock.mask(state));
    }

    private record Root(Identifier carrier, int arms) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(carrier);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var model = baker.getModel(carrier);
            var slots = model.getTopTextureSlots();
            return new Baked(BlockModel.slot(baker, model, slots, "sheet"), arms);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }

    public static int diagonals(BlockAndTintGetter level, BlockPos pos) {
        int mask = 0;
        if (hasArm(level, pos.offset(0, 0, -1), POS_X)
                || hasArm(level, pos.offset(1, 0, -1), NEG_X)) mask |= POS_X_NZ;
        if (hasArm(level, pos.offset(0, 0, 1), POS_X) || hasArm(level, pos.offset(1, 0, 1), NEG_X))
            mask |= POS_X_PZ;
        if (hasArm(level, pos.offset(-1, 0, 0), POS_Z)
                || hasArm(level, pos.offset(-1, 0, 1), NEG_Z)) mask |= POS_Z_NX;
        if (hasArm(level, pos.offset(1, 0, 0), POS_Z) || hasArm(level, pos.offset(1, 0, 1), NEG_Z))
            mask |= POS_Z_PX;
        if (hasArm(level, pos.offset(0, 0, -1), NEG_X)
                || hasArm(level, pos.offset(-1, 0, -1), POS_X)) mask |= NEG_X_NZ;
        if (hasArm(level, pos.offset(0, 0, 1), NEG_X) || hasArm(level, pos.offset(-1, 0, 1), POS_X))
            mask |= NEG_X_PZ;
        if (hasArm(level, pos.offset(-1, 0, 0), NEG_Z)
                || hasArm(level, pos.offset(-1, 0, -1), POS_Z)) mask |= NEG_Z_NX;
        if (hasArm(level, pos.offset(1, 0, 0), NEG_Z) || hasArm(level, pos.offset(1, 0, -1), POS_Z))
            mask |= NEG_Z_PX;
        return mask;
    }

    public static List<String> parts(int mask) {
        var parts = new ArrayList<String>();
        if ((mask & MASK_POS_X) != 0) {
            parts.add("post_pX");
            parts.add(
                    (mask & POS_X_PZ) != 0
                            ? "straight_pXpZ"
                            : (mask & MASK_POS_Z) != 0 ? "curve_pXpZ" : "end_pXpZ");
            parts.add(
                    (mask & POS_X_NZ) != 0
                            ? "straight_pXnZ"
                            : (mask & MASK_NEG_Z) != 0 ? "curve_pXnZ" : "end_pXnZ");
        }
        if ((mask & MASK_NEG_X) != 0) {
            parts.add("post_nX");
            parts.add(
                    (mask & NEG_X_PZ) != 0
                            ? "straight_nXpZ"
                            : (mask & MASK_POS_Z) != 0 ? "curve_nXpZ" : "end_nXpZ");
            parts.add(
                    (mask & NEG_X_NZ) != 0
                            ? "straight_nXnZ"
                            : (mask & MASK_NEG_Z) != 0 ? "curve_nXnZ" : "end_nXnZ");
        }
        if ((mask & MASK_POS_Z) != 0) {
            parts.add("post_pZ");
            parts.add(
                    (mask & POS_Z_PX) != 0
                            ? "straight_pZpX"
                            : (mask & MASK_POS_X) != 0 ? "curve_pXpZ" : "end_pZpX");
            parts.add(
                    (mask & POS_Z_NX) != 0
                            ? "straight_pZnX"
                            : (mask & MASK_NEG_X) != 0 ? "curve_nXpZ" : "end_pZnX");
        }
        if ((mask & MASK_NEG_Z) != 0) {
            parts.add("post_nZ");
            parts.add(
                    (mask & NEG_Z_PX) != 0
                            ? "straight_nZpX"
                            : (mask & MASK_POS_X) != 0 ? "curve_pXnZ" : "end_nZpX");
            parts.add(
                    (mask & NEG_Z_NX) != 0
                            ? "straight_nZnX"
                            : (mask & MASK_NEG_X) != 0 ? "curve_nXnZ" : "end_nZnX");
        }
        return parts.stream().distinct().toList();
    }

    public static final class Baked implements BlockStateModel {
        private final Material.Baked material;
        private final int arms;
        private final ConcurrentHashMap<Integer, BlockStateModelPart> parts =
                new ConcurrentHashMap<>();

        private Baked(Material.Baked material, int arms) {
            this.material = material;
            this.arms = arms;
        }

        private BlockStateModelPart part(int mask) {
            return parts.computeIfAbsent(
                    mask,
                    key -> {
                        var quads =
                                ObjUnbakedGeometry.bakeGroups(
                                        List.of(
                                                new ObjUnbakedGeometry.Group(
                                                        Meshes.load(MESH),
                                                        parts(key).toArray(String[]::new),
                                                        material,
                                                        BlockModelRotation.IDENTITY)),
                                        List.of(),
                                        0,
                                        0,
                                        0,
                                        new ObjUnbakedGeometry.Overrides(
                                                null, null, null, null, true));
                        return new SimpleModelWrapper(quads, true, material);
                    });
        }

        @Override
        public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
            output.add(part(arms));
        }

        @Override
        public Material.Baked particleMaterial() {
            return material;
        }

        @Override
        public int materialFlags() {
            return part(arms).materialFlags();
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
                BlockPos pos,
                BlockState state,
                RandomSource random,
                Predicate<@Nullable Direction> cullTest) {
            part(arms | diagonals(level, pos)).emitQuads(emitter, cullTest);
        }
    }
}
