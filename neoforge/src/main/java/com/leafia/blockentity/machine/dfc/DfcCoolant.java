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

import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.leafia.blocks.CursedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class DfcCoolant {
    private DfcCoolant() {}

    public static boolean consume(
            Level level, BlockPos position, FluidTankNTM input, FluidTankNTM output) {
        int amount =
                input.getTankType() == NTMFluids.CRYOGEL
                        ? 20
                        : input.getTankType() == NTMFluids.PERFLUOROMETHYL_COLD ? 2000 : 0;
        if (amount == 0 || input.getFill() < amount) {
            level.setBlockAndUpdate(
                    position, CursedBlocks.OSMIRIDIUM_FLUID.get().defaultBlockState());
            return false;
        }
        input.setFill(input.getFill() - amount);
        output.setFill(Math.min(output.getMaxFill(), output.getFill() + amount));
        return true;
    }
}
