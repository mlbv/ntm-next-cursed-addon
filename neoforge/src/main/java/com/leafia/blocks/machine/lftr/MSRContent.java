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

package com.leafia.blocks.machine.lftr;

import com.hbm.items.CreativeContents;
import com.leafia.blockentity.machine.lftr.MSREjectorBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRPlugBlockEntity;
import com.leafia.blockentity.network.FFContracts;
import com.leafia.blockentity.network.FFGraph;
import com.leafia.blocks.CursedBlocks;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class MSRContent {

    private MSRContent() {}

    public static void register() {
        FFContracts.register();
        FFGraph.register();
        CursedTaggedFluidCapabilities.registerProvider(
                CursedBlocks.MSR_PLUG,
                (level, position, state, entity, side) ->
                        entity instanceof MSRPlugBlockEntity plug && plug.canConnectFF(side)
                                ? plug.nativeStore()
                                : null);
        CursedTaggedFluidCapabilities.registerProvider(
                CursedBlocks.MSR_EJECTOR,
                (level, position, state, entity, side) ->
                        entity instanceof MSREjectorBlockEntity ejector
                                        && ejector.canConnectFF(side)
                                ? ejector.nativeStore()
                                : null);
        Identifier anchor = Identifier.parse("leafia:salt_separator");
        for (var block :
                List.of(
                        CursedBlocks.MSR_ELEMENT,
                        CursedBlocks.MSR_PLUG,
                        CursedBlocks.MSR_CONTROL,
                        CursedBlocks.MSR_CONTROL_EXTENSION,
                        CursedBlocks.MSR_ARBITRARY,
                        CursedBlocks.MSR_EJECTOR,
                        CursedBlocks.LWR_REFLECTOR)) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.MACHINES, anchor, () -> new ItemStack(block.get()));
            anchor = block.id();
        }
    }
}
