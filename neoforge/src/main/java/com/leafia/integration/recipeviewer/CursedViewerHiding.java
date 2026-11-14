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

package com.leafia.integration.recipeviewer;

import com.hbm.inventory.material.MaterialShape;
import com.hbm.items.ModItems;
import com.hbm.items.special.Autogen;
import com.leafia.blockentity.machine.pwr.PWRContentConfig;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedItems;
import com.leafia.items.machine.PWRCreativeContents;
import com.leafia.items.machine.SolBlasterMaterials;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedViewerHiding {
    private CursedViewerHiding() {}

    public static List<ItemStack> stacks() {
        return stacks(PWRContentConfig.enabled());
    }

    private static List<ItemStack> stacks(boolean pwrEnabled) {
        List<ItemStack> hidden = new ArrayList<>();
        if (pwrEnabled) {
            for (var handle : ModItems.PWR_FUELS) hidden.add(new ItemStack(handle.get()));
            for (var handle : ModItems.PWR_FUEL_HOT) hidden.add(new ItemStack(handle.get()));
            for (var handle : ModItems.PWR_FUEL_DEPLETED) hidden.add(new ItemStack(handle.get()));
            for (Identifier id : PWRCreativeContents.NATIVE) hidden.add(item(id));
        } else {
            for (Identifier id : PWRCreativeContents.ADDON) hidden.add(item(id));
        }
        for (var item :
                List.of(
                        CursedItems.BILLET_KYS.get(),
                        CursedItems.LEAFIA_ROD_KYS3000.get(),
                        CursedItems.RECORD_DIGAMMA.get(),
                        CursedItems.DNA_FELID.get(),
                        CursedItems.DNA_CANID.get(),
                        CursedItems.DNA_EEVEE.get(),
                        CursedItems.LEAFIA_ROD_CATSMILIUM.get(),
                        CursedItems.LEAFIA_ROD_CONFUSIUM.get(),
                        CursedItems.LEAFIA_ROD_SHITFUCKIUM.get(),
                        CursedItems.CELLS_MYSTICITE.get(),
                        CursedItems.CELLS_MYSTICITE_FILLED.get())) {
            hidden.add(new ItemStack(item));
        }
        hidden.add(
                new ItemStack(
                        Autogen.require(
                                MaterialShape.LIGHT_RECEIVER, SolBlasterMaterials.MYSTICITE)));
        hidden.add(new ItemStack(CursedBlocks.ELEVATOR_LIGHT.get()));
        return hidden;
    }

    private static ItemStack item(Identifier id) {
        return new ItemStack(
                BuiltInRegistries.ITEM
                        .getOptional(id)
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "Recipe-viewer hiding names no item: " + id)));
    }
}
