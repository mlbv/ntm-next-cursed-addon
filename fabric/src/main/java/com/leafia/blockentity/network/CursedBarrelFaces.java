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

import com.hbm.api.fluidmk2.FluidFace;
import com.hbm.blockentity.machine.storage.FluidBarrelBlockEntity;
import com.hbm.capability.MachineCaps;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.leafia.data.CursedMachineData;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public final class CursedBarrelFaces {
    private CursedBarrelFaces() {}

    public static boolean allowed(@Nullable Direction side) {
        return side == null
                || CursedMachineData.BARREL_SIDE_PORTS.get()
                || side.getAxis() == Direction.Axis.Y;
    }

    public static boolean contact(FluidBarrelBlockEntity barrel, Direction side) {
        return MachineCaps.accepts(
                barrel, FluidFace.of(side, barrel.tank.getDeclaredFluid()), CapRole.FLUID_OUT);
    }

    public static int mask(FluidBarrelBlockEntity barrel) {
        int mask = 0;
        for (Direction side : Direction.VALUES)
            if (contact(barrel, side)) mask |= 1 << side.ordinal();
        return mask;
    }
}
