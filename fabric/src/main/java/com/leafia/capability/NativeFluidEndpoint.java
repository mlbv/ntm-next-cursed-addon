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
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface NativeFluidEndpoint {
    @Nullable Storage<FluidVariant> nativeFluidStore(
            BlockPos queriedPosition, BlockState queriedState, @Nullable Direction side);

    static @Nullable NativeFluidEndpoint ownerAt(
            Level level, BlockPos position, BlockState state, @Nullable BlockEntity entity) {
        if (entity instanceof NativeFluidEndpoint endpoint)
            return entity.isRemoved() ? null : endpoint;
        if (!MultiblockSurface.isFoldedCell(state)) return null;
        return MultiblockSurface.resolveOwner(level, position, state, null)
                        instanceof NativeFluidEndpoint endpoint
                ? endpoint
                : null;
    }
}
