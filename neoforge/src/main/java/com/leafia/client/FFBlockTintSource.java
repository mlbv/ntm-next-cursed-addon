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

package com.leafia.client;

import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.leafia.blockentity.network.FFDuctBlockEntity;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class FFBlockTintSource implements BlockTintSource {
    public static final FFBlockTintSource INSTANCE = new FFBlockTintSource();

    private FFBlockTintSource() {}

    @Override
    public int color(BlockState state) {
        return -1;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos position) {
        return level.getBlockEntity(position) instanceof FFDuctBlockEntity duct
                ? FluidPipeTintData.colorFor(duct.fluidType())
                : -1;
    }

    @Override
    public int colorAsTerrainParticle(
            BlockState state, BlockAndTintGetter level, BlockPos position) {
        return colorInWorld(state, level, position);
    }
}
