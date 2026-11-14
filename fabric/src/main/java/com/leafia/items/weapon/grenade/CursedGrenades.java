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

package com.leafia.items.weapon.grenade;

import com.hbm.items.CreativeContents;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.grenade.GrenadeFillingItem;
import com.hbm.items.weapon.grenade.GrenadeFillings;
import com.hbm.registration.Reg;
import com.leafia.items.CursedItems;
import net.minecraft.world.item.ItemStack;

public final class CursedGrenades {
    public static final Reg.Handle<GrenadeFillingItem> NULL =
            CursedItems.GRENADE_FILLINGS.handle(CursedGrenadeFilling.NULL);
    public static final Reg.Handle<GrenadeFillingItem> SOL =
            CursedItems.GRENADE_FILLINGS.handle(CursedGrenadeFilling.SOL);

    private CursedGrenades() {}

    public static void register() {
        for (var filling : CursedGrenadeFilling.values()) GrenadeFillings.register(filling);
        CreativeContents.insertAfter(
                CreativeContents.Tab.WEAPONS,
                ModItems.GRENADE_FILLING.handle(GrenadeFillingItem.EnumGrenadeFilling.SCHRAB).id(),
                () -> new ItemStack(NULL.get()));
        CreativeContents.insertAfter(
                CreativeContents.Tab.WEAPONS, NULL.id(), () -> new ItemStack(SOL.get()));
    }
}
