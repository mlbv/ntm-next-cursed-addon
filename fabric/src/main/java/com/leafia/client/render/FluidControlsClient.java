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

package com.leafia.client.render;

import com.hbm.client.ClientRegistry;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.gui.DuctGaugeScreen;
import com.leafia.inventory.container.CursedMenus;
import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class FluidControlsClient {
    private FluidControlsClient() {}

    public static void registerItemModels(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        registrar.accept(DuctEquipmentItemModel.TYPE, DuctEquipmentItemModel.MAP_CODEC);
        CursedItemVisuals.include(DuctEquipmentItemModel.TYPE);
    }

    public static void registerScreens(ClientRegistry.MenuScreenRegistrar registrar) {
        registrar.accept(CursedMenus.FLUID_DUCT_GAUGE.get(), DuctGaugeScreen::new);
    }
}
