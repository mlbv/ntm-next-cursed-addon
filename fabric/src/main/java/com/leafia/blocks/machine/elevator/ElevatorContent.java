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

package com.leafia.blocks.machine.elevator;

import com.hbm.items.CreativeContents;
import com.leafia.blockentity.machine.elevator.ElevatorPackets;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedItems;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public final class ElevatorContent {
    private ElevatorContent() {}

    public static void register() {
        ElevatorPackets.register();
        for (var block :
                List.of(
                        CursedBlocks.ELEVATOR_PULLEY,
                        CursedBlocks.ELEVATOR_SHAFT,
                        CursedBlocks.ELEVATOR_BUFFER,
                        CursedBlocks.ELEVATOR_S6FLOOR,
                        CursedBlocks.ELEVATOR_SKYLIFTFLOOR))
            CursedCreativeContents.append(
                    CreativeContents.Tab.MACHINES, () -> new ItemStack(block.get()));
        for (var item :
                List.of(
                        CursedItems.EV_CHIP_S6,
                        CursedItems.EV_CHIP_SKYLIFT,
                        CursedItems.EV_S6FLOOR,
                        CursedItems.EV_S6CEILING,
                        CursedItems.EV_S6DOOR,
                        CursedItems.EV_S6WALL,
                        CursedItems.EV_S6WINDOW,
                        CursedItems.EV_SKYLIFTDOOR,
                        CursedItems.EV_SPAWN,
                        CursedItems.WEIGHT_SPAWN,
                        CursedItems.EV_RADIO))
            CursedCreativeContents.append(
                    CreativeContents.Tab.CONTROL, () -> new ItemStack(item.get()));
    }
}
