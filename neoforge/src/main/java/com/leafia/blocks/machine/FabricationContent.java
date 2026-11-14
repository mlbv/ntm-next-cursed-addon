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

package com.leafia.blocks.machine;

import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blocks.ModBlockEntities;
import com.hbm.platform.ServerEvents;
import com.leafia.blockentity.machine.WelderWetness;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;

public final class FabricationContent {
    private FabricationContent() {}

    public static void register() {
        final Consumer<MinecraftServer> callback = server -> WelderWetness.clear();
        ServerEvents.STOPPING.add(callback);
        ModBlockEntities.ARC_WELDER.ticksClientAt(BlockEntityTicks.CLIENT);
        ModBlockEntities.SOLDERING_STATION.ticksClientAt(BlockEntityTicks.CLIENT);
    }
}
