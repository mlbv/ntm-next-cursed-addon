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

package com.leafia.client.render;

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

final class HeldCore implements Binding {
    @Nullable DfcChamberBlockEntity core;

    void hold(DfcChamberBlockEntity candidate) {
        if (core == candidate) return;
        if (core != null) ForeignBridges.of(core).unbind(this);
        core = candidate;
        ForeignBridges.of(candidate).bind(this);
    }

    @Override
    public void sever() {
        ForeignBridges.of(core).unbind(this);
        core = null;
    }

    @Override
    public void rearm(BlockEntity be) {}
}
