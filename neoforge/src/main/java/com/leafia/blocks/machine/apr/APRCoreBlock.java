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

package com.leafia.blocks.machine.apr;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.inventory.container.APRMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class APRCoreBlock extends MultiblockCoreBlock
        implements TickingEntityBlock, CapabilityBlock {
    public APRCoreBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new APRCoreBlockEntity(CursedBlockEntities.APR_CORE.get(), position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.APR_CORE).items().fluidOut();
    }

    @Override
    protected InteractionResult useAtCore(
            BlockState state, Level level, BlockPos core, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive() || level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(ChunkUtil.blockEntityIfLoaded(level, core) instanceof APRCoreBlockEntity reactor))
            return InteractionResult.PASS;
        if (!reactor.assembled() && reactor.assemble()) return InteractionResult.SUCCESS;
        APRMenus.open(player, reactor);
        return InteractionResult.SUCCESS;
    }
}
