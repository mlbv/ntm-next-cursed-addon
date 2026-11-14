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

package com.leafia.blockentity.network;

import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.GraphResident;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.network.DuctValveBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class DuctValveBlockEntity extends BlockEntity
        implements BlockEntityTicks, GraphResident {
    private volatile int frame;

    public static float angle(int frame, float partial) {
        int previous = frame >>> 4, current = frame & 15;
        return (10 - (previous + (current - previous) * partial)) * 9;
    }

    public DuctValveBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.FLUID_DUCT_VALVE.get(), pos, state);
    }

    public int frame() {
        return frame;
    }

    @Override
    public void tickClient() {
        int previous = frame & 15;
        int next =
                Math.clamp(
                        previous + (getBlockState().getValue(DuctValveBlock.OPEN) ? 1 : -1), 0, 10);
        frame = (previous << 4) | next;
    }

    @Override
    public void onGraphLoad(ServerLevel level) {
        ((DuctValveBlock) getBlockState().getBlock())
                .restoreNode(level, worldPosition, getBlockState());
    }
}
