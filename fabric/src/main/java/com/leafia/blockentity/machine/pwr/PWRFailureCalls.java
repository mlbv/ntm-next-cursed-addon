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

package com.leafia.blockentity.machine.pwr;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

final class PWRFailureCalls {
    private static final LongOpenHashSet ACTIVE = new LongOpenHashSet();
    private static long sequence;

    private PWRFailureCalls() {}

    static long begin(PWRStorage payload) {
        long id = Math.incrementExact(sequence);
        sequence = id;
        ACTIVE.add(id);
        if (payload.beginFailure(id)) return id;
        ACTIVE.remove(id);
        return 0;
    }

    static boolean running(long id) {
        return ACTIVE.contains(id);
    }

    static void finish(long id) {
        if (!ACTIVE.remove(id))
            throw new IllegalStateException("PWR failure call already completed");
    }
}
