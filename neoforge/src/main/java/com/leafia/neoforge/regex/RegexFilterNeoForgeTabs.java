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

package com.leafia.neoforge.regex;

import com.leafia.items.machine.RegexFilterCreativeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

public final class RegexFilterNeoForgeTabs {
    private RegexFilterNeoForgeTabs() {}

    public static void initialize() {
        RegexFilterCreativeTabs.install(RegexFilterNeoForgeTabs::generate);
        NeoForge.EVENT_BUS.addListener(
                (TagsUpdatedEvent event) -> RegexFilterCreativeTabs.invalidate());
    }

    public static void generate(
            CreativeModeTab tab,
            CreativeModeTab.ItemDisplayParameters parameters,
            RegexFilterCreativeTabs.Snapshot output) {
        EventHooks.onCreativeModeTabBuildContents(
                tab, RegexFilterCreativeTabs.original(tab), parameters, output);
    }
}
