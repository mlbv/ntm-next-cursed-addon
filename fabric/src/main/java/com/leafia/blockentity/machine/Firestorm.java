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

package com.leafia.blockentity.machine;

import com.hbm.blocks.machine.ChemicalPlantBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.util.ChunkUtil;
import com.leafia.world.CursedWorldServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public final class Firestorm {
    public static final BooleanProperty DESTROYED = BooleanProperty.create("destroyed");

    private Firestorm() {}

    public static void ignite(ServerLevel level, BlockPos position) {
        if (!CursedWorldServerConfig.firestorm()) return;
        var state = ChunkUtil.blockStateIfLoaded(level, position);
        if (state == null) return;
        var core = MultiblockSurface.coreOfAny(level, position, state);
        if (core == null) return;
        var coreState = ChunkUtil.blockStateIfLoaded(level, core);
        if (coreState == null || !(coreState.getBlock() instanceof ChemicalPlantBlock)) return;
        if (ChunkUtil.blockEntityIfLoaded(level, core) instanceof FirestormPlant plant
                && !plant.firestorm$destroyed()) plant.firestorm$ignite();
    }
}
