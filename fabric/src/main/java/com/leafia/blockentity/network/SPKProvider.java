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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

public interface SPKProvider extends SPKHandler {
    long getSendable();

    default long getSPKProviderSpeed() {
        return getMaxSPK();
    }

    default void setTransferredSpk(long power) {
        long held = getSPK();
        if (power < 0 || power > held)
            throw new IllegalArgumentException("SPK debit exceeds stored supply");
        if (power != 0) setSPK(held - power);
    }

    default long tryProvideSPK(
            ServerLevel level, BlockPos target, Direction towardTarget, boolean simulate) {
        return SPKNetwork.provide(level, this, target, towardTarget, simulate);
    }
}
