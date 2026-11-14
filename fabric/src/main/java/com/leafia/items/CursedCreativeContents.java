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

import com.hbm.items.CreativeContents.Tab;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedCreativeContents {
    private static final Map<Tab, List<Supplier<ItemStack>>> APPENDED = new EnumMap<>(Tab.class);
    private static final Map<Tab, Map<Identifier, List<Consumer<Consumer<ItemStack>>>>> BEFORE =
            new EnumMap<>(Tab.class);
    private static final Map<Tab, Map<Identifier, BooleanSupplier>> VISIBILITY =
            new EnumMap<>(Tab.class);

    private CursedCreativeContents() {}

    public static void append(Tab tab, Supplier<ItemStack> entry) {
        APPENDED.computeIfAbsent(tab, ignored -> new ArrayList<>()).add(entry);
    }

    public static void insertBefore(Tab tab, Identifier anchor, Supplier<ItemStack> entry) {
        insertAllBefore(tab, anchor, out -> out.accept(entry.get()));
    }

    public static void insertAllBefore(
            Tab tab, Identifier anchor, Consumer<Consumer<ItemStack>> entries) {
        BEFORE.computeIfAbsent(tab, ignored -> new LinkedHashMap<>())
                .computeIfAbsent(anchor, ignored -> new ArrayList<>())
                .add(entries);
    }

    public static void visibleWhen(Tab tab, Identifier item, BooleanSupplier visible) {
        if (VISIBILITY
                        .computeIfAbsent(tab, ignored -> new LinkedHashMap<>())
                        .putIfAbsent(item, visible)
                != null)
            throw new IllegalArgumentException(
                    "Duplicate creative visibility rule for " + tab + " " + item);
    }

    public static List<Supplier<ItemStack>> appended(Tab tab) {
        return APPENDED.getOrDefault(tab, List.of());
    }

    public static Consumer<ItemStack> output(Tab tab, Consumer<ItemStack> out) {
        var before = BEFORE.getOrDefault(tab, Map.of());
        var rules = VISIBILITY.getOrDefault(tab, Map.of());
        return before.isEmpty() && rules.isEmpty() ? out : new Output(tab, out, before, rules);
    }

    public static final class Output implements Consumer<ItemStack> {
        private final Tab tab;
        private final Consumer<ItemStack> out;
        private final Map<Identifier, List<Consumer<Consumer<ItemStack>>>> before;
        private final Map<Identifier, Boolean> visibility = new LinkedHashMap<>();
        private final Set<Identifier> placed = new HashSet<>();
        private final Set<Identifier> seen = new HashSet<>();
        private Consumer<ItemStack> entries = this;

        private Output(
                Tab tab,
                Consumer<ItemStack> out,
                Map<Identifier, List<Consumer<Consumer<ItemStack>>>> before,
                Map<Identifier, BooleanSupplier> rules) {
            this.tab = tab;
            this.out = out;
            this.before = before;
            rules.forEach((item, predicate) -> visibility.put(item, predicate.getAsBoolean()));
        }

        public void insertVia(Consumer<ItemStack> inserting) {
            entries = inserting;
        }

        @Override
        public void accept(ItemStack stack) {
            Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            var ahead = before.get(id);
            if (ahead != null && placed.add(id)) ahead.forEach(entry -> entry.accept(entries));
            var visible = visibility.get(id);
            if (visible != null) seen.add(id);
            if (visible == null || visible) out.accept(stack);
        }

        public void finish() {
            if (placed.size() != before.size()) {
                Set<Identifier> missing = new HashSet<>(before.keySet());
                missing.removeAll(placed);
                throw new IllegalStateException(
                        tab
                                + " lists none of the anchors "
                                + missing
                                + ", so the entries inserted beside them would be dropped");
            }
            if (seen.size() != visibility.size()) {
                var missing = new HashSet<>(visibility.keySet());
                missing.removeAll(seen);
                throw new IllegalStateException(
                        tab + " lists none of the visibility subjects " + missing);
            }
        }
    }
}
