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

import com.hbm.api.energymk2.EnergyHandler;
import com.leafia.blocks.CursedBlockEntities;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class AmatChargerBlockEntity extends AmatDuctBlockEntity implements EnergyHandler {
    public static final long CAPACITY = 10000;
    private long power;

    public AmatChargerBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.AMAT_DUCT_CHARGER.get(), position, state);
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public long getMaxPower() {
        return CAPACITY;
    }

    @Override
    public void setPower(long value) {
        if (value < 0 || value > CAPACITY)
            throw new IllegalArgumentException("Invalid charged duct charger power");
        if (power == value) return;
        power = value;
        markChanged();
        syncUnitsChanged(-1, 2L);
        networkPackNTTracking();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("power", power);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        power = input.getLongOr("power", 0);
        if (power < 0 || power > CAPACITY)
            throw new IllegalArgumentException("Invalid saved charged duct charger power");
    }

    @Override
    public long syncUnitMask() {
        return 3L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 1) {
            output.writeLong(power);
            return;
        }
        super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 1) {
            power = input.readLong();
            if (power < 0 || power > CAPACITY)
                throw new IllegalArgumentException("Invalid charger power sync");
            return;
        }
        super.readSyncUnit(unit, input);
    }
}
