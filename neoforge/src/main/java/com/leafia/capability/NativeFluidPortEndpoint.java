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

import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface NativeFluidPortEndpoint {
    @Nullable OwnedFluidPort nativeFluidPort(
            BlockPos position, BlockState state, @Nullable Direction side);

    static @Nullable BlockEntity ownerAt(
            Level level, BlockPos position, BlockState state, @Nullable BlockEntity entity) {
        BlockEntity owner = OwnedFluidHost.at(level, position, state, entity);
        return owner instanceof NativeFluidPortEndpoint ? owner : null;
    }

    static boolean readable(BlockEntity owner, Level level, BlockPos position) {
        return !owner.isRemoved()
                && owner.getLevel() == level
                && ChunkUtil.blockStateIfLoaded(level, position) != null
                && ChunkUtil.blockEntityIfLoaded(level, owner.getBlockPos()) == owner;
    }
}
