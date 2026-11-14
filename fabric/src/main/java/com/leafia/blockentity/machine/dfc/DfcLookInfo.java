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

import com.hbm.blockentity.machine.*;
import com.hbm.blockentity.machine.dfc.*;
import com.hbm.interfaces.LookOverlay;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.util.TooltipStyle;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public final class DfcLookInfo {
    private DfcLookInfo() {}

    public static void populate(Level level, BlockPos position, LookOverlay info) {
        if (!DfcRuntimeData.enabled()) return;
        var entity = level.getBlockEntity(position);
        FluidTankNTM input, output;
        if (entity instanceof DfcEmitterBlockEntity emitter) {
            input = emitter.tank;
            output = ((com.leafia.blockentity.machine.dfc.DfcEmitter) (emitter)).dfc$exhaust();
        } else if (entity instanceof DfcReceiverBlockEntity receiver) {
            input = receiver.tank;
            output = ((com.leafia.blockentity.machine.dfc.DfcAbsorber) (receiver)).dfc$exhaust();
        } else return;
        info.title(Component.translatable(entity.getBlockState().getBlock().getDescriptionId()));
        info.row(
                Component.translatable(
                        "overlay.leafia.dfc.coolant_input",
                        NTMFluidProperties.getDisplayName(input.getTankType()),
                        input.getFill(),
                        input.getMaxFill()));
        info.row(
                Component.translatable(
                        "overlay.leafia.dfc.coolant_output",
                        NTMFluidProperties.getDisplayName(output.getTankType()),
                        output.getFill(),
                        output.getMaxFill()));
        for (var line : TooltipStyle.lines(Component.translatable("info.dfc.cooling")))
            info.row(line);
    }
}
