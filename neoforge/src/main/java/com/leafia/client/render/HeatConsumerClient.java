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
import com.leafia.client.gui.HPBoilerScreen;
import com.leafia.client.gui.RTGBlastFurnaceScreen;
import com.leafia.client.gui.RTGHeaterScreen;
import com.leafia.inventory.container.CursedMenus;
import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class HeatConsumerClient {
    private HeatConsumerClient() {}

    public static void registerScreens(ClientRegistry.MenuScreenRegistrar registrar) {
        registrar.accept(CursedMenus.HEATER_RT.get(), RTGHeaterScreen::new);
        registrar.accept(CursedMenus.HP_BOILER.get(), HPBoilerScreen::new);
        registrar.accept(CursedMenus.MACHINE_DIFURNACE_RTG.get(), RTGBlastFurnaceScreen::new);
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var type = Identifier.parse("leafia:hp_boiler");
        registrar.accept(type, HPBoilerItemModel.MAP_CODEC);
        CursedItemVisuals.include(type);
    }
}
