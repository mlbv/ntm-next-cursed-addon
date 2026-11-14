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
import com.leafia.blocks.network.DuctEquipmentBlock;
import com.leafia.client.render.DuctEquipmentPoses;
import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

public record DuctEquipmentBodyModel() implements SimpleBlockModel {
    @Override
    public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
        return new Root(
                BlockModel.base(block),
                state.getValue(DuctEquipmentBlock.FACING),
                state.getValue(DuctEquipmentBlock.FACE),
                state.getValue(DuctEquipmentBlock.VERTICAL));
    }

    private record Root(
            Identifier base, Direction facing, DuctEquipmentBlock.Face face, boolean vertical)
            implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var model = baker.getModel(base);
            var slots = model.getTopTextureSlots();
            var material = model.resolveParticleMaterial(slots, baker);
            var pose =
                    Boxes.pose(
                            new Transformation(DuctEquipmentPoses.rotation(new Matrix4f(), state)));
            return new SingleVariant(
                    new SimpleModelWrapper(
                            model.bakeTopGeometry(slots, baker, pose), false, material));
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
