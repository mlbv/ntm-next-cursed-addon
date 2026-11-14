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

package com.leafia.blocks.test;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.leafia.blockentity.DebugFluidSourceBlockEntity;
import com.leafia.blockentity.DebugFluidTankBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class DebugFluidBlock extends Block
        implements TickingEntityBlock, CapabilityBlock, LookOverlayProvider {
    private final boolean source;

    public DebugFluidBlock(boolean source, Properties properties) {
        super(properties);
        this.source = source;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return source
                ? new DebugFluidSourceBlockEntity(pos, state)
                : new DebugFluidTankBlockEntity(pos, state);
    }

    @Override
    public MachineCaps caps() {
        return source
                ? MachineCaps.of(CursedBlockEntities.TEST_FF_SOURCE).fluidOut().selfProvided()
                : MachineCaps.of(CursedBlockEntities.TEST_FF_TANK).fluidIn().selfProvided();
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos pos, LookOverlay info) {
        int amount =
                source
                        ? ((DebugFluidSourceBlockEntity) level.getBlockEntity(pos))
                                .tank
                                .contents()
                                .amount()
                        : ((DebugFluidTankBlockEntity) level.getBlockEntity(pos))
                                .tank
                                .contents()
                                .amount();
        info.title(
                Component.translatable(
                        source ? "overlay.leafia.debug.source" : "overlay.leafia.debug.tank"),
                0xFF00FF,
                0x400040);
        info.row(Component.translatable("gui.leafia.ff.amount", amount));
    }
}
