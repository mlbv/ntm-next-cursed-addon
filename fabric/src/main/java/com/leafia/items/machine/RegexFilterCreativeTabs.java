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

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.Level;

public final class RegexFilterCreativeTabs {
    @FunctionalInterface
    public interface Generator {
        void generate(
                CreativeModeTab tab,
                CreativeModeTab.ItemDisplayParameters parameters,
                Snapshot output);
    }

    public static final class Snapshot implements CreativeModeTab.Output {
        public final Set<ItemStack> tabContents = ItemStackLinkedSet.createTypeAndComponentsSet(),
                searchTabContents = ItemStackLinkedSet.createTypeAndComponentsSet();
        private final CreativeModeTab tab;
        private final FeatureFlagSet features;

        public Snapshot(CreativeModeTab tab, FeatureFlagSet features) {
            this.tab = tab;
            this.features = features;
        }

        @Override
        public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
            if (stack.getCount() != 1)
                throw new IllegalArgumentException("Creative stack size must be exactly 1");
            if (tabContents.contains(stack)
                    && visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY)
                throw new IllegalStateException(
                        "Duplicate creative item "
                                + stack
                                + " in "
                                + tab.getDisplayName().getString());
            if (stack.getItem().isEnabled(features))
                switch (visibility) {
                    case PARENT_AND_SEARCH_TABS -> {
                        tabContents.add(stack);
                        searchTabContents.add(stack);
                    }
                    case PARENT_TAB_ONLY -> tabContents.add(stack);
                    case SEARCH_TAB_ONLY -> searchTabContents.add(stack);
                }
        }
    }

    private static Generator generator;

    private record Catalog(FeatureFlagSet features, Map<Item, List<String>> items) {}

    private static final WeakHashMap<HolderLookup.Provider, Catalog> CATALOGS = new WeakHashMap<>();

    private RegexFilterCreativeTabs() {}

    public static void install(Generator installed) {
        if (generator != null)
            throw new IllegalStateException("Regex creative generator already installed");
        generator = installed;
    }

    public static CreativeModeTab.DisplayItemsGenerator original(CreativeModeTab tab) {
        return tab.displayItemsGenerator;
    }

    public static synchronized void invalidate() {
        CATALOGS.clear();
    }

    public static synchronized List<String> tabs(Level level, Item item) {
        var catalog = CATALOGS.get(level.registryAccess());
        if (catalog == null || !catalog.features.equals(level.enabledFeatures())) {
            var reverse = new HashMap<Item, HashSet<String>>();
            var parameters =
                    new CreativeModeTab.ItemDisplayParameters(
                            level.enabledFeatures(), false, level.registryAccess());
            for (var tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
                if (tab.getType() != CreativeModeTab.Type.CATEGORY) continue;
                var output = new Snapshot(tab, parameters.enabledFeatures());
                generator.generate(tab, parameters, output);
                String name = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab).toString();
                for (var stack : output.tabContents)
                    reverse.computeIfAbsent(stack.getItem(), key -> new HashSet<>()).add(name);
            }
            var built = new HashMap<Item, List<String>>();
            reverse.forEach((key, value) -> built.put(key, value.stream().sorted().toList()));
            catalog = new Catalog(level.enabledFeatures(), Map.copyOf(built));
            CATALOGS.put(level.registryAccess(), catalog);
        }
        return catalog.items.getOrDefault(item, List.of());
    }
}
