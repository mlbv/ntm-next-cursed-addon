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

package com.leafia.blocks.test;

import com.hbm.items.CreativeContents;
import com.leafia.blockentity.DebugFluidSourceBlockEntity;
import com.leafia.blockentity.DebugFluidTankBlockEntity;
import com.leafia.blocks.CursedBlocks;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.items.CursedCreativeContents;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public final class DebugContent {

    private DebugContent() {}

    public static void register() {
        for (var block :
                List.of(
                        CursedBlocks.TEST_BOOM,
                        CursedBlocks.TEST_RBMK_JET,
                        CursedBlocks.TEST_BLACKHOLE_RENDER,
                        CursedBlocks.TEST_FLUID_VOIDER,
                        CursedBlocks.TEST_RENDER,
                        CursedBlocks.TEST_TOM,
                        CursedBlocks.TEST_CIRCLE))
            CursedCreativeContents.append(
                    CreativeContents.Tab.CONTROL, () -> new ItemStack(block.get()));
        CursedTaggedFluidCapabilities.registerProvider(
                CursedBlocks.TEST_FF_SOURCE,
                (level, pos, state, entity, side) ->
                        ((DebugFluidSourceBlockEntity) entity).nativeFluidStore(pos, state, side));
        CursedTaggedFluidCapabilities.registerProvider(
                CursedBlocks.TEST_FF_TANK,
                (level, pos, state, entity, side) ->
                        ((DebugFluidTankBlockEntity) entity).nativeFluidStore(pos, state, side));
    }
}
