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

package com.leafia.blocks.machine.ams;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.multiblock.CellBuckets;
import com.hbm.items.CreativeContents;
import com.hbm.platform.ServerEvents;
import com.leafia.blockentity.machine.ams.AMSLinks;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.machine.AMSMaterials;
import com.leafia.items.machine.CursedBatteryPacks;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;

public final class AMSContent {

    private AMSContent() {}

    public static void register() {
        ModBlocks.plainCell(CellBuckets.Plain.of(5, 60, MapColor.METAL));
        CursedBatteryPacks.register();
        AMSMaterials.register();
        final Consumer<MinecraftServer> callback = server -> AMSLinks.clear();
        ServerEvents.STOPPING.add(callback);
        for (var block :
                List.of(CursedBlocks.AMS_BASE, CursedBlocks.AMS_EMITTER, CursedBlocks.AMS_LIMITER))
            CursedCreativeContents.insertBefore(
                    CreativeContents.Tab.MACHINES,
                    Identifier.parse("leafia:ff_tank"),
                    () -> new ItemStack(block.get()));
    }
}
