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

package com.leafia.blocks.machine;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.RTGHeaterBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class RTGHeaterBlock extends MultiblockCoreBlock
        implements TickingEntityBlock, CapabilityBlock, LookOverlayProvider {
    public RTGHeaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new RTGHeaterBlockEntity(position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.HEATER_RT).items().itemsAtCells();
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        var state = ChunkUtil.blockStateIfLoaded(level, position);
        if (state == null) return;
        var core = MultiblockSurface.coreOfAny(level, position, state);
        if (core == null) return;
        if (!(ChunkUtil.blockEntityIfLoaded(level, core) instanceof RTGHeaterBlockEntity heater))
            return;
        info.title(getName())
                .row(
                        Component.translatable(
                                "leafia.heat.tu",
                                String.format(Locale.ROOT, "%,d", heater.heatEnergy)))
                .row(
                        Component.translatable(
                                "leafia.heat.generation",
                                String.format(Locale.ROOT, "%,d", heater.heatGeneration)));
    }

    @java.lang.Override
    public boolean wantsNeighborUpdates() {
        return true;
    }

    @java.lang.Override
    public void cellNeighborChanged(
            net.minecraft.server.level.ServerLevel level,
            net.minecraft.core.BlockPos core,
            net.minecraft.core.BlockPos cell) {
        net.minecraft.world.level.block.entity.BlockEntity hbm$be = level.getBlockEntity(core);
        if (hbm$be instanceof RTGHeaterBlockEntity)
            ((RTGHeaterBlockEntity) hbm$be).refreshHeatBelow();
    }
}
