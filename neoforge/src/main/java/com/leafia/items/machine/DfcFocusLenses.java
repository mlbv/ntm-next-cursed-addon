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

import com.hbm.items.CreativeContents;
import com.hbm.items.ModItems;
import com.leafia.items.CursedItems;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class DfcFocusLenses {

    public static int index(Item item) {
        if (item == ModItems.AMS_LENS.get()) return 0;
        if (item == CursedItems.AMS_FOCUS_BLANK.get()) return 1;
        if (item == CursedItems.AMS_FOCUS_LIMITER.get()) return 2;
        if (item == CursedItems.AMS_FOCUS_BOOSTER.get()) return 3;
        if (item == CursedItems.AMS_FOCUS_OMEGA.get()) return 4;
        if (item == CursedItems.AMS_FOCUS_SAFE.get()) return 5;
        throw new IllegalArgumentException(
                "Unregistered DFC lens " + BuiltInRegistries.ITEM.getKey(item));
    }

    public static Item item(int index) {
        return switch (index) {
            case 0 -> ModItems.AMS_LENS.get();
            case 1 -> CursedItems.AMS_FOCUS_BLANK.get();
            case 2 -> CursedItems.AMS_FOCUS_LIMITER.get();
            case 3 -> CursedItems.AMS_FOCUS_BOOSTER.get();
            case 4 -> CursedItems.AMS_FOCUS_OMEGA.get();
            case 5 -> CursedItems.AMS_FOCUS_SAFE.get();
            default -> throw new IllegalArgumentException("Invalid DFC lens index");
        };
    }

    public static Identifier texture(int index) {
        if (index == 0) return Identifier.parse("hbm:textures/item/ams_lens.png");
        return Identifier.parse(
                "leafia:textures/item/dfc/"
                        + BuiltInRegistries.ITEM.getKey(item(index)).getPath()
                        + ".png");
    }

    private DfcFocusLenses() {}

    public static void register() {
        for (var handle :
                List.of(
                        CursedItems.AMS_FOCUS_BLANK,
                        CursedItems.AMS_FOCUS_LIMITER,
                        CursedItems.AMS_FOCUS_BOOSTER,
                        CursedItems.AMS_FOCUS_OMEGA,
                        CursedItems.AMS_FOCUS_SAFE))
            CreativeContents.insertAfter(
                    CreativeContents.Tab.CONTROL,
                    Identifier.parse("hbm:ams_lens"),
                    () -> new ItemStack(handle.get()));
    }
}
