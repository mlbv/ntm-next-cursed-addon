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

package com.leafia.items.weapon;

import com.leafia.items.CursedItems;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;

public final class CursedShields {

    private CursedShields() {}

    public static void register() {}

    public static void acceptCombat(Consumer<ItemStack> output) {
        output.accept(new ItemStack(CursedItems.STEEL_SHIELD.get()));
        output.accept(new ItemStack(CursedItems.TITANIUM_SHIELD.get()));
        output.accept(new ItemStack(CursedItems.ELEC_SHIELD.get()));
        output.accept(new ItemStack(CursedItems.PU238_SHIELD.get()));
        output.accept(new ItemStack(CursedItems.FISSITE_SHIELD.get()));
        output.accept(new ItemStack(CursedItems.MYSTICITE_SHIELD.get()));
    }
}
