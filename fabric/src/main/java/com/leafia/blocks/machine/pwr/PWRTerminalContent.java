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

import com.hbm.items.CreativeContents;
import com.leafia.blocks.CursedBlocks;
import com.leafia.packet.PWRMenuActionPayload;
import com.leafia.packet.PWRMenuViewPayload;
import net.minecraft.world.item.ItemStack;

public final class PWRTerminalContent {

    private PWRTerminalContent() {}

    public static void register() {
        CreativeContents.insertAfter(
                CreativeContents.Tab.MACHINES,
                CursedBlocks.LWR_EXCHANGER.id(),
                () -> new ItemStack(CursedBlocks.LWR_TERMINAL.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.MACHINES,
                CursedBlocks.LWR_TERMINAL.id(),
                () -> new ItemStack(CursedBlocks.REACTOR_HATCH.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.MACHINES,
                CursedBlocks.REACTOR_HATCH.id(),
                () -> new ItemStack(CursedBlocks.REACTOR_HATCH_ALT.get()));
        PWRMenuViewPayload.register();
        PWRMenuActionPayload.register();
    }
}
