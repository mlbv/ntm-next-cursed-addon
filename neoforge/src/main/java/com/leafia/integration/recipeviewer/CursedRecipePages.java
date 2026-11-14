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

package com.leafia.integration.recipeviewer;

import com.hbm.integration.recipeviewer.RecipePage;
import com.hbm.integration.recipeviewer.RecipePages;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;

public final class CursedRecipePages {
    private record Applied(
            List<RecipePage<?>> source,
            Map<Identifier, RecipePage<?>> replaced,
            List<RecipePage<?>> pages) {}

    private static volatile Map<Identifier, RecipePage<?>> replaced = Map.of();
    private static volatile Applied applied = new Applied(List.of(), Map.of(), List.of());

    private CursedRecipePages() {}

    public static synchronized void replace(RecipePage<?> page) {
        List<RecipePage<?>> pages = RecipePages.fixed();
        int index = -1;
        for (int current = 0; current < pages.size(); current++) {
            if (!pages.get(current).id().equals(page.id())) continue;
            if (index != -1) throw new IllegalStateException("Duplicate recipe page: " + page.id());
            index = current;
        }
        if (index == -1) throw new IllegalArgumentException("Unknown recipe page: " + page.id());
        if (pages.get(index).rowType() != page.rowType())
            throw new IllegalArgumentException("Recipe page changes row type: " + page.id());
        if (replaced.containsKey(page.id()))
            throw new IllegalStateException("Recipe page already replaced: " + page.id());
        var next = new LinkedHashMap<>(replaced);
        next.put(page.id(), page);
        replaced = Map.copyOf(next);
    }

    public static List<RecipePage<?>> apply(List<RecipePage<?>> pages) {
        var map = replaced;
        if (map.isEmpty()) return pages;
        var last = applied;
        if (last.source() == pages && last.replaced() == map) return last.pages();
        var next = new ArrayList<RecipePage<?>>(pages.size());
        for (var page : pages) next.add(map.getOrDefault(page.id(), page));
        var result = List.copyOf(next);
        applied = new Applied(pages, map, result);
        return result;
    }
}
