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

package com.leafia.fabric.regex;

import com.leafia.items.machine.RegexFilterCreativeTabs;
import java.util.LinkedList;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

public final class RegexFilterFabricTabs {
    private RegexFilterFabricTabs() {}

    public static void initialize() {
        RegexFilterCreativeTabs.install(RegexFilterFabricTabs::generate);
        CommonLifecycleEvents.TAGS_LOADED.register(
                (registries, client) -> RegexFilterCreativeTabs.invalidate());
    }

    public static void generate(
            CreativeModeTab tab,
            CreativeModeTab.ItemDisplayParameters parameters,
            RegexFilterCreativeTabs.Snapshot output) {
        RegexFilterCreativeTabs.original(tab).accept(parameters, output);
        var key = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).orElseThrow();
        if (tab.isAlignedRight() && key != CreativeModeTabs.OP_BLOCKS) return;
        if (key == CreativeModeTabs.OP_BLOCKS && !parameters.hasPermissions()) return;
        var display = new LinkedList<>(output.tabContents);
        var search = new LinkedList<>(output.searchTabContents);
        var entries = new FabricCreativeModeTabOutput(parameters, display, search);
        CreativeModeTabEvents.modifyOutputEvent(key).invoker().modifyOutput(entries);
        CreativeModeTabEvents.MODIFY_OUTPUT_ALL.invoker().modifyOutput(tab, entries);
        output.tabContents.clear();
        output.tabContents.addAll(display);
        output.searchTabContents.clear();
        output.searchTabContents.addAll(search);
    }
}
