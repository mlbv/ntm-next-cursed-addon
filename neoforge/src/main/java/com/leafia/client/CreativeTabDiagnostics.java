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

package com.leafia.client;

import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class CreativeTabDiagnostics {
    private static final Map<Item, LinkedHashSet<Identifier>> TABS_BY_ITEM =
            new IdentityHashMap<>();

    private CreativeTabDiagnostics() {}

    public static synchronized void rebuilt() {
        TABS_BY_ITEM.clear();
        for (var tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
            if (tab.getType() != CreativeModeTab.Type.CATEGORY) continue;
            var id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
            for (var stack : tab.getDisplayItems())
                TABS_BY_ITEM
                        .computeIfAbsent(stack.getItem(), item -> new LinkedHashSet<>())
                        .add(id);
        }
    }

    public static List<Identifier> tabs(Item item) {
        var client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return List.of();
        CreativeModeTabs.tryRebuildTabContents(
                client.level.enabledFeatures(),
                client.player.canUseGameMasterBlocks() && client.options.operatorItemsTab().get(),
                client.level.registryAccess());
        synchronized (CreativeTabDiagnostics.class) {
            var tabs = TABS_BY_ITEM.get(item);
            return tabs == null ? List.of() : List.copyOf(tabs);
        }
    }
}
