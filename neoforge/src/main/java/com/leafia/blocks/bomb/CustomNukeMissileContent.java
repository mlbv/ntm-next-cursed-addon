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

package com.leafia.blocks.bomb;

import com.hbm.items.CreativeContents;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedItems;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CustomNukeMissileContent {
    public static final Identifier MESH =
            Identifier.parse("leafia:models/leafia/missileneon_mini_upscaled.obj");
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/models/leafia/missileneonc.png");

    private CustomNukeMissileContent() {}

    public static void register() {
        CursedCreativeContents.append(
                CreativeContents.Tab.MISSILES,
                () -> new ItemStack(CursedItems.MISSILE_CUSTOMNUKE.get()));
    }
}
