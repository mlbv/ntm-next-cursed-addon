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

package com.leafia.blocks.machine.apr;

import com.hbm.items.CreativeContents;
import com.hbm.platform.ServerEvents;
import com.leafia.blockentity.machine.apr.APRAssembly;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

public final class APRContent {

    private APRContent() {}

    public static void register() {
        final Consumer<MinecraftServer> callback = server -> APRAssembly.clear();
        ServerEvents.STOPPING.add(callback);
        CursedCreativeContents.insertBefore(
                CreativeContents.Tab.MACHINES,
                Identifier.parse("leafia:apr_component"),
                () -> new ItemStack(CursedBlocks.APR_CORE.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.MACHINES, () -> new ItemStack(CursedBlocks.APR_PORT.get()));
        CursedCreativeContents.append(
                CreativeContents.Tab.MACHINES, () -> new ItemStack(CursedBlocks.APR_OUTLET.get()));
    }
}
