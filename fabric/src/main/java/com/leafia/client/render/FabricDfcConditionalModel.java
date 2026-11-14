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

package com.leafia.client.render;

import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.client.model.DfcConditionalModel;
import java.util.ArrayList;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class FabricDfcConditionalModel extends DfcConditionalModel {
    public FabricDfcConditionalModel(
            DfcModelParts.Kind kind,
            Direction facing,
            HFRWavefrontObject cursed,
            Material.Baked material,
            Material.Baked particle,
            @Nullable BlockStateModelPart baseline) {
        super(kind, facing, cursed, material, particle, baseline);
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cull) {
        var parts = new ArrayList<BlockStateModelPart>(1);
        collectParts(level, position, state, random, parts);
        for (var part : parts) part.emitQuads(emitter, cull);
    }

    @Override
    public @Nullable Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return geometryKey(level, position);
    }
}
