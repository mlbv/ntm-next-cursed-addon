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
import com.hbm.registration.ItemSubtype;
import com.hbm.registration.Reg;
import com.leafia.Cursed;
import com.leafia.items.CursedItems;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public final class CursedBatteryPacks {

    private CursedBatteryPacks() {}

    public static Reg.Handle<CursedBatteryPackItem> pack(
            String name, long discharge, long duration) {
        return Cursed.REG
                .item(
                        "battery_pack_battery_" + name,
                        properties -> new CursedBatteryPackItem(properties, discharge, duration),
                        () -> new Item.Properties().stacksTo(1))
                .subtypes(ItemSubtype.BATTERY_CHARGE);
    }

    public static void register() {
        var anchor = Identifier.parse("hbm:battery_sc_empty");
        for (var pack :
                List.of(
                        CursedItems.BATTERY_PACK_BATTERY_DESH,
                        CursedItems.BATTERY_PACK_BATTERY_EUPHEMIUM,
                        CursedItems.BATTERY_PACK_BATTERY_SLOP,
                        CursedItems.BATTERY_PACK_BATTERY_SPK,
                        CursedItems.BATTERY_PACK_BATTERY_ELECTRO,
                        CursedItems.BATTERY_PACK_BATTERY_SATURNITE)) {
            CreativeContents.insertBefore(
                    CreativeContents.Tab.CONTROL, anchor, () -> pack.get().empty());
            CreativeContents.insertBefore(
                    CreativeContents.Tab.CONTROL, anchor, () -> pack.get().full());
        }
    }
}
