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

package com.leafia.blocks.machine.pwr;

import com.hbm.items.CreativeContents;
import com.hbm.registration.Reg;
import com.hbm.registration.Registrar;
import com.leafia.Cursed;
import com.leafia.blockentity.machine.pwr.PWRTuning;
import com.leafia.inventory.recipes.LeafiaFuelUnpacking;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.CursedItems;
import com.leafia.items.machine.LeafiaFuelDefinition;
import com.leafia.items.machine.LeafiaFuelHazards;
import com.leafia.items.machine.LeafiaFuelItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class LeafiaFuelContent {
    private LeafiaFuelContent() {}

    public static Reg.Handle<LeafiaFuelItem> rod(LeafiaFuelDefinition definition) {
        var handle =
                Cursed.REG
                        .item(
                                definition.id().getPath(),
                                properties -> new LeafiaFuelItem(properties, definition),
                                () ->
                                        new Item.Properties()
                                                .stacksTo(1)
                                                .craftRemainder(CursedItems.LEAFIA_ROD.get()))
                        .state(CursedDataComponents.THERMAL);
        return definition.creative && definition != LeafiaFuelDefinition.SHITFUCKIUM
                ? handle
                : handle;
    }

    public static void register() {
        PWRTuning.register();
        Registrar.registerRecipeSerializer(
                "leafia:generic_fuel_handler", LeafiaFuelUnpacking.SERIALIZER);
        Reg.afterRegistration(
                CursedItems.LEAFIA_ROD,
                item -> {
                    for (var handle : CursedItems.LEAFIA_RODS) {
                        LeafiaFuelItem rod = handle.get();
                        String product = rod.definition.decayProduct;
                        if (product != null)
                            rod.setDecayProduct(
                                    CursedItems.LEAFIA_RODS.stream()
                                            .map(Reg.Handle::get)
                                            .filter(
                                                    candidate ->
                                                            candidate.definition.function.equals(
                                                                    product))
                                            .findFirst()
                                            .orElseThrow());
                    }
                });
        CreativeContents.insertAfter(
                CreativeContents.Tab.CONTROL,
                Identifier.parse("hbm:meltdown_tool"),
                () -> new ItemStack(CursedItems.LEAFIA_ROD.get()));
        for (var handle : CursedItems.LEAFIA_RODS)
            if (handle.id().equals(LeafiaFuelDefinition.KYS3000.id())
                    || handle.id().equals(LeafiaFuelDefinition.CATSMILIUM.id())
                    || handle.id().equals(LeafiaFuelDefinition.CONFUSIUM.id())) continue;
            else
                CreativeContents.insertAfter(
                        CreativeContents.Tab.CONTROL,
                        CursedItems.LEAFIA_ROD.id(),
                        () -> new ItemStack(handle.get()));
        for (var handle : CursedItems.LEAFIA_FUEL_WASTES) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.PARTS,
                    Identifier.parse("hbm:waste_schrabidium"),
                    () -> new ItemStack(handle.get()));
            CreativeContents.insertAfter(
                    CreativeContents.Tab.PARTS,
                    Identifier.parse("hbm:waste_schrabidium"),
                    () -> handle.get().hot());
        }
        LeafiaFuelHazards.register();
    }
}
