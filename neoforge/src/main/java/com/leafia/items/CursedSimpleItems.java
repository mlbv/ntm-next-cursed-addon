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

import com.hbm.inventory.material.Material;
import com.hbm.inventory.material.MaterialRegistry;
import com.hbm.inventory.material.MaterialShape;
import com.hbm.inventory.material.Materials;
import com.hbm.items.CreativeContents;
import com.hbm.items.MaterialShapeRoster;
import com.hbm.items.special.Autogen;
import com.hbm.items.special.MaterialShapeItem;
import com.hbm.registration.Reg;
import com.hbm.registration.RegistryHandle;
import com.leafia.Cursed;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import static com.hbm.inventory.material.MaterialShape.*;
import static com.leafia.items.CursedMaterials.*;

public final class CursedSimpleItems {

    private CursedSimpleItems() {}

    public static Reg.Handle<MaterialShapeItem> shape(
            String id, Material material, MaterialShape shape) {
        Reg.Handle<MaterialShapeItem> handle =
                (Reg.Handle<MaterialShapeItem>)
                        MaterialShapeRoster.registerNamed(
                                Cursed.MOD_ID, shape, material, Item.Properties::new);
        return handle;
    }

    public static void register() {
        CursedMaterials.registerAdditions();
        for (RegistryHandle<? extends Item> item : CursedItems.SIMPLE_ITEMS) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.PARTS,
                    Identifier.parse("hbm:orbital_assembly"),
                    () -> new ItemStack(item.get()));
        }
        Autogen.register(Cursed.MOD_ID);
        for (MaterialShape shape : List.of(CAST_PLATE, WELDED_PLATE, FINE_WIRE)) {
            Identifier anchor = null;
            for (Material material : MaterialRegistry.ordered()) {
                if (material.isConfigured()) continue;
                var handle = Autogen.handle(shape, material);
                if (handle == null) continue;
                if (!handle.id().getNamespace().equals(Cursed.MOD_ID)) anchor = handle.id();
                else if (CursedMaterials.ALL.contains(material) || material == Materials.BSCCO) {
                    if (anchor == null)
                        throw new IllegalStateException(
                                "Cursed material precedes the existing shape family");
                    CreativeContents.insertAfter(
                            CreativeContents.Tab.PARTS, anchor, () -> new ItemStack(handle.get()));
                }
            }
        }
    }
}
