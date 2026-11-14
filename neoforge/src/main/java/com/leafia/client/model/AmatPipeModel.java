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
import com.leafia.blocks.network.AmatPipeBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class AmatPipeModel {
    public static final Identifier MESH =
            Identifier.parse("leafia:models/_integrated/fluids/ntmf/pipe_amat/pipe_amat.obj");

    private AmatPipeModel() {}

    private static boolean has(int mask, Direction side) {
        return (mask & (1 << side.ordinal())) != 0;
    }

    public static String[] parts(int mask) {
        if (mask == 0) return new String[] {"Core"};
        if ((mask & ~((1 << Direction.EAST.ordinal()) | (1 << Direction.WEST.ordinal()))) == 0)
            return new String[] {"pX", "nX"};
        if ((mask & ~((1 << Direction.UP.ordinal()) | (1 << Direction.DOWN.ordinal()))) == 0)
            return new String[] {"pY", "nY"};
        if ((mask & ~((1 << Direction.NORTH.ordinal()) | (1 << Direction.SOUTH.ordinal()))) == 0)
            return new String[] {"pZ", "nZ"};
        var result = new ArrayList<String>(7);
        if (has(mask, Direction.EAST)) result.add("pX");
        if (has(mask, Direction.WEST)) result.add("nX");
        if (has(mask, Direction.UP)) result.add("pY");
        if (has(mask, Direction.DOWN)) result.add("nY");
        if (has(mask, Direction.SOUTH)) result.add("nZ");
        if (has(mask, Direction.NORTH)) result.add("pZ");
        result.add("Core");
        return result.toArray(String[]::new);
    }

    public record Family() implements BlockModel<HFRWavefrontObject> {
        @Override
        public HFRWavefrontObject prepare() {
            var mesh = Meshes.load(MESH);
            mesh.partIds(List.of("Core", "pX", "nX", "pY", "nY", "pZ", "nZ"));
            return mesh;
        }

        @Override
        public BlockStateModel.UnbakedRoot root(
                HFRWavefrontObject mesh, Block block, BlockState state) {
            return new Root(BlockModel.base(block), mesh, AmatPipeBlock.mask(state));
        }
    }

    private record Root(Identifier base, HFRWavefrontObject mesh, int mask)
            implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var model = baker.getModel(base);
            var slots = model.getTopTextureSlots();
            var material = BlockModel.slot(baker, model, slots, "all");
            var overlay = BlockModel.slot(baker, model, slots, "overlay");
            return new SingleVariant(
                    new SimpleModelWrapper(
                            ObjUnbakedGeometry.bakeGroupsWithOverlay(
                                    mesh,
                                    parts(mask),
                                    material,
                                    overlay,
                                    BlockModelRotation.IDENTITY,
                                    0,
                                    .5F,
                                    0,
                                    1),
                            false,
                            model.resolveParticleMaterial(slots, baker)));
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
