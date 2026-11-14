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

package com.leafia.capability;

import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.port.CapabilityPortProvider;
import com.hbm.capability.port.PortDomain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface OwnedFluidHost extends CapabilityPortProvider {
    @Nullable OwnedFluidPort ownedFluidAccess(BlockPos cell, @Nullable Direction side);

    @Override
    @SuppressWarnings("unchecked")
    default <D> @Nullable D portAccess(PortDomain<D> domain, BlockPos cell, Direction side) {
        return domain == PortDomain.FLUID
                ? (D) ownedFluidAccess(cell, side)
                : CapabilityPortProvider.super.portAccess(domain, cell, side);
    }

    static @Nullable BlockEntity at(
            Level level, BlockPos position, BlockState state, @Nullable BlockEntity entity) {
        if (entity != null || !MultiblockSurface.isFoldedCell(state)) return entity;
        return MultiblockSurface.resolveOwner(level, position, state, null);
    }
}
