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

package com.leafia.blocks.machine.ams;

import com.hbm.capability.MachineCaps;
import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public final class AMSBaseBlock extends AMSBlock {
    public AMSBaseBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BALEFIRE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BALEFIRE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new AMSBaseBlockEntity(position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.AMS_BASE)
                .powerOut()
                .fluidIn()
                .itemsAtCells()
                .fe();
    }
}
