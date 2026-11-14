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

package com.leafia.blocks.machine.pwr;

import com.leafia.blockentity.machine.pwr.PWRComputerBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRNeutronMap;
import com.leafia.blockentity.machine.pwr.PWROccsBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRTopology;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PWRPeripheralBlock extends PWRComponentBlock {
    public enum Kind {
        COMPUTER,
        INLET,
        OUTLET
    }

    public final Kind kind;

    public PWRPeripheralBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return kind == Kind.COMPUTER
                ? new PWRComputerBlockEntity(position, state)
                : new PWROccsBlockEntity(position, state);
    }

    @Override
    protected boolean receivesFluids() {
        return kind == Kind.INLET;
    }

    @Override
    public int pwrTopologyFlags(BlockState state) {
        return PWRTopology.ACTIVE | PWRTopology.CANDIDATE;
    }

    @Override
    public int pwrNeutronFlags(BlockState state) {
        return PWRNeutronMap.RESISTANT;
    }
}
