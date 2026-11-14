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

package com.leafia.blocks.machine.rbmk;

import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.hbm.blocks.machine.rbmk.RBMKRodReaSimBlock;
import com.hbm.capability.MachineCaps;
import com.leafia.blockentity.machine.rbmk.CursedRealerSimBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class CursedRealerSimBlock extends RBMKRodReaSimBlock {
    public CursedRealerSimBlock(Properties properties, boolean moderated) {
        super(properties, moderated);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.RBMK_REALERSIM).itemsAtCells();
    }

    @Override
    protected BlockEntityType<? extends RBMKBaseBlockEntity> beType() {
        return CursedBlockEntities.RBMK_REALERSIM.get();
    }

    @Override
    protected RBMKBaseBlockEntity createCore(BlockPos position, BlockState state) {
        return new CursedRealerSimBlockEntity(position, state);
    }
}
