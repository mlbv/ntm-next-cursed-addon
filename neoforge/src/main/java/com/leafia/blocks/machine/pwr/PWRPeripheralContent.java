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

package com.leafia.blocks.machine.pwr;

import com.hbm.compat.computercraft.ComputerCraft;
import com.hbm.items.CreativeContents;
import com.leafia.blockentity.machine.pwr.PWRComputerCompat;
import com.leafia.blocks.CursedBlocks;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public final class PWRPeripheralContent {

    private PWRPeripheralContent() {}

    public static void register() {
        for (var handle :
                List.of(
                        CursedBlocks.LWR_SIGNAL,
                        CursedBlocks.LWR_OCCS_IN,
                        CursedBlocks.LWR_OCCS_OUT))
            CreativeContents.insertAfter(
                    CreativeContents.Tab.MACHINES,
                    CursedBlocks.LWR_PORT.id(),
                    () -> new ItemStack(handle.get()));
        if (ComputerCraft.LOADED) PWRComputerCompat.register();
    }
}
