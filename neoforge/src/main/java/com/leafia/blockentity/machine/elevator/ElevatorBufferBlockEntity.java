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

package com.leafia.blockentity.machine.elevator;

import com.hbm.blockentity.BlockEntityTicks;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.entity.logic.ElevatorCabinEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public final class ElevatorBufferBlockEntity extends BlockEntity implements BlockEntityTicks {
    private volatile @Nullable ElevatorCabinEntity cabin;

    public ElevatorBufferBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.ELEVATOR_BUFFER.get(), position, state);
    }

    public @Nullable ElevatorCabinEntity cabin() {
        var owner = cabin;
        return owner == null || owner.isRemoved() ? null : owner;
    }

    @Override
    public void tickClient() {
        double nearest = Double.POSITIVE_INFINITY;
        ElevatorCabinEntity selected = null;
        var area =
                new AABB(
                        worldPosition.getX(),
                        worldPosition.getY(),
                        worldPosition.getZ(),
                        worldPosition.getX() + 1,
                        worldPosition.getY() + 50,
                        worldPosition.getZ() + 1);
        for (var entity : level.getEntitiesOfClass(ElevatorCabinEntity.class, area)) {
            if (Math.abs(entity.getX() - (worldPosition.getX() + .5)) >= .5
                    || Math.abs(entity.getZ() - (worldPosition.getZ() + .5)) >= .5
                    || entity.getY() < worldPosition.getY()) continue;
            double height = entity.getY() - worldPosition.getY();
            if (height < nearest) {
                nearest = height;
                selected = entity;
            }
        }
        cabin = selected;
    }
}
