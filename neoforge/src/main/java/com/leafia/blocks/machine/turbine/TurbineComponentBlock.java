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

package com.leafia.blocks.machine.turbine;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.turbine.TurbineComponentBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineFluidPortBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineFlywheelBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineLookOverlay;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class TurbineComponentBlock extends MultiblockCoreBlock
        implements TickingEntityBlock, LookOverlayProvider {
    private final TurbinePart part;

    public TurbineComponentBlock(TurbinePart part, Properties properties) {
        super(properties);
        this.part = part;
    }

    public TurbinePart part() {
        return part;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        TurbineLookOverlay.build(this, level, position, info);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return part.role() == TurbinePart.Role.FLYWHEEL
                ? new TurbineFlywheelBlockEntity(pos, state)
                : new TurbineComponentBlockEntity(pos, state);
    }

    @Override
    public boolean wantsNeighborUpdates() {
        return true;
    }

    @Override
    public void cellNeighborChanged(ServerLevel level, BlockPos core, BlockPos cell) {
        if (ChunkUtil.blockEntityIfLoaded(level, core)
                instanceof TurbineComponentBlockEntity component) component.refreshGeometryEdge();
    }

    @Override
    public void hbm$blockEntityRemoved(ServerLevel level, BlockEntity entity) {
        if (entity instanceof TurbineFluidPortBlockEntity port) port.retireForUnload();
        super.hbm$blockEntityRemoved(level, entity);
    }

    public static @Nullable TurbineComponentBlockEntity resolve(
            Level level, BlockPos position, BlockState state) {
        BlockPos core = MultiblockSurface.coreOfAny(level, position, state);
        return core != null
                        && ChunkUtil.blockEntityIfLoaded(level, core)
                                instanceof TurbineComponentBlockEntity component
                ? component
                : null;
    }
}
