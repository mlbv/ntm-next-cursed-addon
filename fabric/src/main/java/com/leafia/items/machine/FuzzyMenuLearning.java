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

package com.leafia.items.machine;

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.leafia.inventory.fluid.TaggedFluidTank;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

public final class FuzzyMenuLearning {
    private FuzzyMenuLearning() {}

    public static boolean tagged(Player player, ItemStack carried, TaggedFluidTank tank) {
        var contents = tank.contents();
        return !contents.isEmpty()
                && NTMFluidProperties.get(contents.fluid()) != null
                && FuzzyIdentifierItem.learnFromMenu(player, carried, contents.fluid());
    }

    public static boolean ordinary(Player player, ItemStack carried, FluidTankNTM tank) {
        var selected = tank.getFluid();
        return FuzzyIdentifierItem.learnFromMenu(
                player, carried, selected == null ? Fluids.EMPTY : selected);
    }
}
