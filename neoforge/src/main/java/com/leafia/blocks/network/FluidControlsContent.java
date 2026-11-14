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

package com.leafia.blocks.network;

import com.hbm.items.CreativeContents;
import com.hbm.registration.Reg;
import com.leafia.blocks.CursedBlocks;
import com.leafia.packet.DuctGaugeMaximumPayload;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class FluidControlsContent {
    public static final List<Reg.Handle<? extends DuctEquipmentBlock>> ALL =
            List.of(
                    CursedBlocks.FLUID_DUCT_GAUGE_MDL,
                    CursedBlocks.FLUID_DUCT_VALVE_MDL,
                    CursedBlocks.FLUID_DUCT_VALVE_MDL_RS);

    private FluidControlsContent() {}

    public static void register() {
        DuctGaugeMaximumPayload.register();
        Identifier previous = Identifier.parse("leafia:amat_duct_charger");
        for (var handle : ALL) {
            CreativeContents.insertAfter(
                    CreativeContents.Tab.TEMPLATES, previous, () -> new ItemStack(handle.get()));
            previous = handle.id();
        }
    }
}
