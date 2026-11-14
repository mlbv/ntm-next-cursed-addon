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

package com.leafia.blockentity.machine.dfc;

public final class DfcEnergy {
    public static final long HE_PER_SPK = 5000;

    private DfcEnergy() {}

    public static long addSaturated(long stored, long received) {
        if (stored < 0 || received < 0) throw new IllegalArgumentException("Negative DFC energy");
        return received > Long.MAX_VALUE - stored ? Long.MAX_VALUE : stored + received;
    }

    public static long convertSaturated(long storedHE, long receivedSPK) {
        if (storedHE < 0 || receivedSPK < 0)
            throw new IllegalArgumentException("Negative DFC energy");
        long room = Long.MAX_VALUE - storedHE;
        return receivedSPK > room / HE_PER_SPK
                ? Long.MAX_VALUE
                : storedHE + receivedSPK * HE_PER_SPK;
    }

    public static long acceptPending(long stored, long offered) {
        if (stored < 0 || offered < 0) throw new IllegalArgumentException("Negative DFC energy");
        return Math.min(offered, Long.MAX_VALUE - stored);
    }
}
