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

import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public interface SPKReceiver extends SPKHandler {
    default long transferSPK(long power, boolean simulate) {
        if (power < 0) throw new IllegalArgumentException("Negative SPK transfer");
        long held = getSPK();
        long capacity = getMaxSPK() - held;
        if (held < 0 || capacity < 0)
            throw new IllegalStateException("SPK receiver outside its capacity");
        long accepted = Math.min(power, capacity);
        if (!simulate && accepted != 0) setSPK(held + accepted);
        return power - accepted;
    }

    default boolean isInputPreferrable(@Nullable Direction face) {
        return true;
    }

    default long getSPKReceiverSpeed() {
        return getMaxSPK();
    }
}
