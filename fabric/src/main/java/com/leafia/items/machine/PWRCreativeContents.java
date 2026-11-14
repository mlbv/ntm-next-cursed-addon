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
import com.hbm.items.ModItems;
import com.leafia.blockentity.machine.pwr.PWRContentConfig;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedCreativeContents;
import java.util.List;
import net.minecraft.resources.Identifier;

public final class PWRCreativeContents {
    public static final List<Identifier> NATIVE =
            List.of(
                    Identifier.parse("hbm:pwr_casing"),
                    Identifier.parse("hbm:pwr_channel"),
                    Identifier.parse("hbm:pwr_control"),
                    Identifier.parse("hbm:pwr_fuel"),
                    Identifier.parse("hbm:pwr_controller"),
                    Identifier.parse("hbm:pwr_heatex"),
                    Identifier.parse("hbm:pwr_heatsink"),
                    Identifier.parse("hbm:pwr_neutron_source"),
                    Identifier.parse("hbm:pwr_port"),
                    Identifier.parse("hbm:pwr_reflector"));
    public static final List<Identifier> ADDON =
            List.of(
                    CursedBlocks.LWR_CASING.id(),
                    CursedBlocks.LWR_CHANNEL.id(),
                    CursedBlocks.REACTOR_CONDUCTOR.id(),
                    CursedBlocks.LWR_EXCHANGER.id(),
                    CursedBlocks.LWR_PORT.id(),
                    CursedBlocks.LWR_ELEMENT.id(),
                    CursedBlocks.REACTOR_ELEMENT.id(),
                    CursedBlocks.REACTOR_ELEMENT_BLANK.id(),
                    CursedBlocks.LWR_CONTROL.id(),
                    CursedBlocks.REACTOR_CONTROL.id(),
                    CursedBlocks.LWR_TERMINAL.id(),
                    CursedBlocks.REACTOR_HATCH.id(),
                    CursedBlocks.REACTOR_HATCH_ALT.id(),
                    CursedBlocks.LWR_SIGNAL.id(),
                    CursedBlocks.LWR_OCCS_IN.id(),
                    CursedBlocks.LWR_OCCS_OUT.id(),
                    CursedBlocks.LWR_REFLECTOR.id());

    private PWRCreativeContents() {}

    public static void register() {
        for (var id : NATIVE)
            CursedCreativeContents.visibleWhen(
                    CreativeContents.Tab.MACHINES, id, () -> !PWRContentConfig.enabled());
        for (var handle : ModItems.PWR_FUELS)
            CursedCreativeContents.visibleWhen(
                    CreativeContents.Tab.CONTROL, handle.id(), () -> !PWRContentConfig.enabled());
        for (var handle : ModItems.PWR_FUEL_HOT)
            CursedCreativeContents.visibleWhen(
                    CreativeContents.Tab.CONTROL, handle.id(), () -> !PWRContentConfig.enabled());
        for (var handle : ModItems.PWR_FUEL_DEPLETED)
            CursedCreativeContents.visibleWhen(
                    CreativeContents.Tab.CONTROL, handle.id(), () -> !PWRContentConfig.enabled());
        for (var id : ADDON)
            CursedCreativeContents.visibleWhen(
                    CreativeContents.Tab.MACHINES, id, PWRContentConfig::enabled);
    }
}
