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

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.leafia.blockentity.machine.pwr.PWRDebrisKind;
import com.leafia.blockentity.machine.pwr.PWRDebrisOrigin;
import com.leafia.inventory.recipes.PWRDebrisRestoration;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.CursedItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.state.BlockState;

public final class PWRDebrisItems {
    public static final RegistryHandle<RecipeSerializer<PWRDebrisRestoration>> RESTORATION =
            Registrar.registerRecipeSerializer(
                    "leafia:pwr_debris_restoration", PWRDebrisRestoration.SERIALIZER);

    public static ItemStack fragment(PWRDebrisKind kind, BlockState original) {
        var handle =
                kind == PWRDebrisKind.BLANK || kind == PWRDebrisKind.SHRAPNEL
                        ? CursedItems.LWR_SHRAPNEL
                        : CursedItems.LWR_PIECE;
        if (BuiltInRegistries.BLOCK.getKey(original.getBlock()).toString().contains("glass"))
            handle = CursedItems.LWR_SHARD;
        var result = new ItemStack(handle.get());
        result.set(CursedDataComponents.ORIGIN.get(), new PWRDebrisOrigin(original));
        return result;
    }

    public static void register() {}
}
