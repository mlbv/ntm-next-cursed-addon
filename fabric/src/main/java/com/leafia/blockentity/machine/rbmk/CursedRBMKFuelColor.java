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

package com.leafia.blockentity.machine.rbmk;

import com.hbm.items.ModItems;
import net.minecraft.world.item.ItemStack;

public interface CursedRBMKFuelColor {
    int SYNC_UNIT = 59;
    long SYNC_MASK = 1L << SYNC_UNIT;

    int cursed$glowProfile();

    static int profile(ItemStack fuel) {
        var item = fuel.getItem();
        if (item == ModItems.RBMK_FUEL_LEAUS.get() || item == ModItems.RBMK_FUEL_HEAUS.get())
            return 1;
        if (item == ModItems.RBMK_FUEL_BALEFIRE_GOLD.get()
                || item == ModItems.RBMK_FUEL_FLASHLEAD.get()) return 2;
        if (item == ModItems.RBMK_FUEL_BALEFIRE.get()) return 3;
        if (item == ModItems.RBMK_FUEL_DRX.get()) return 4;
        return 0;
    }

    static float red(int profile) {
        return switch (profile) {
            case 0 -> .4F;
            case 1, 4 -> 1F;
            case 2 -> .6F;
            case 3 -> .25F;
            default -> throw new IllegalArgumentException("Invalid RBMK glow profile " + profile);
        };
    }

    static float green(int profile) {
        return switch (profile) {
            case 0, 1 -> .9F;
            case 2 -> 0F;
            case 3 -> 1F;
            case 4 -> .25F;
            default -> throw new IllegalArgumentException("Invalid RBMK glow profile " + profile);
        };
    }

    static float blue(int profile) {
        return switch (profile) {
            case 0, 2 -> 1F;
            case 1, 3, 4 -> 0F;
            default -> throw new IllegalArgumentException("Invalid RBMK glow profile " + profile);
        };
    }
}
