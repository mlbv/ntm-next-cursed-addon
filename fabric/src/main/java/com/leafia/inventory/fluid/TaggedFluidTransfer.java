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

package com.leafia.inventory.fluid;

public final class TaggedFluidTransfer {
    private TaggedFluidTransfer() {}

    public static int move(
            TaggedFluidTank source, TaggedFluidTank target, int maximum, boolean execute) {
        if (source == target) return 0;
        TaggedFluidStack offered = source.drain(maximum, false);
        int accepted = target.fill(offered, false);
        if (execute && accepted > 0) {
            target.fill(offered.withAmount(accepted), true);
            source.drain(accepted, true);
        }
        return accepted;
    }
}
