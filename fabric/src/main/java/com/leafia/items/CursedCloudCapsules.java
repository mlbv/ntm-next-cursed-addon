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

package com.leafia.items;

import com.hbm.items.CreativeContents;
import com.hbm.registration.Reg;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CursedCloudCapsules {

    public static final List<Reg.Handle<Item>> ALL =
            List.of(
                    CursedItems.PARTICLE_TAINT,
                    CursedItems.PARTICLE_CLOUD,
                    CursedItems.GRENADE_CLOUD,
                    CursedItems.GRENADE_PINK_CLOUD);

    private CursedCloudCapsules() {}

    public static void register() {
        Identifier anchor = Identifier.parse("leafia:pellet_rtg_nc279");
        for (Reg.Handle<Item> item : ALL) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.CONTROL, anchor, () -> new ItemStack(item.get()));
            anchor = item.id();
        }
    }
}
