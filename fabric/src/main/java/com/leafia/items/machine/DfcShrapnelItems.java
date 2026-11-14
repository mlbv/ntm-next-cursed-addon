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
import com.leafia.items.CursedItems;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class DfcShrapnelItems {

    private DfcShrapnelItems() {}

    public static void register() {
        for (var handle :
                List.of(
                        CursedItems.DFCSH_CABLE,
                        CursedItems.DFCSH_CORE,
                        CursedItems.DFCSH_CORNER,
                        CursedItems.DFCSH_FRONT,
                        CursedItems.DFCSH_BEAM))
            CreativeContents.insertAfter(
                    CreativeContents.Tab.CONTROL,
                    Identifier.parse("leafia:fix_survival"),
                    () -> new ItemStack(handle.get()));
    }
}
