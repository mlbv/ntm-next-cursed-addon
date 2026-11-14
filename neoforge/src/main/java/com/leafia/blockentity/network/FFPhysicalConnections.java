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

import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class FFPhysicalConnections {
    private FFPhysicalConnections() {}

    public static boolean contact(
            LevelReader view, BlockPos position, Direction side, Fluid fluid) {
        if (!(view instanceof Level level)) return false;
        var target = position.relative(side);
        var state = ChunkUtil.blockStateIfLoaded(level, target);
        if (state == null) return false;
        var incoming = side.getOpposite();
        var conductor = FFContracts.CONDUCTOR.at(level, target, state, incoming);
        if (conductor != null) return conductor.fluidType() == fluid;
        var carrier = FFContracts.CONNECTOR.at(level, target, state, incoming);
        if (carrier == null) {
            var owner = MultiblockSurface.coreOfFoldedCell(level, target, state);
            if (owner != null) {
                var ownerState = ChunkUtil.blockStateIfLoaded(level, owner);
                if (ownerState != null)
                    carrier = FFContracts.CONNECTOR.at(level, owner, ownerState, incoming);
            }
        }
        return carrier != null
                && Capabilities.Fluid.BLOCK.getCapability(level, target, null, null, incoming)
                        != null;
    }
}
