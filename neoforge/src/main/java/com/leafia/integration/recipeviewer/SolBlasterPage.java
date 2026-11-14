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

import com.hbm.integration.recipeviewer.PageLayout;
import com.hbm.integration.recipeviewer.RecipePanel;
import com.hbm.integration.recipeviewer.TablePage;
import com.leafia.blocks.CursedBlocks;
import com.leafia.inventory.recipes.SolBlasterRecipe;
import com.leafia.inventory.recipes.SolBlasterRecipes;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class SolBlasterPage extends TablePage<SolBlasterRecipe> {
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/jei/blaster.png");

    public SolBlasterPage() {
        super(Identifier.parse("leafia:sol_blaster"), SolBlasterRecipe.class);
    }

    @Override
    public Component title() {
        return Component.translatable("jei.leafia.sol_blaster");
    }

    @Override
    public ItemStack icon() {
        return new ItemStack(CursedBlocks.SOL_BLASTER.get());
    }

    @Override
    public int width() {
        return 109;
    }

    @Override
    public int height() {
        return 19;
    }

    @Override
    public List<SolBlasterRecipe> rows() {
        return SolBlasterRecipes.INSTANCE.recipes().stream()
                .filter(row -> row.kind() == SolBlasterRecipe.Kind.PRIMARY)
                .toList();
    }

    @Override
    public List<ItemStack> catalysts() {
        return List.of(icon());
    }

    @Override
    public void layout(SolBlasterRecipe recipe, PageLayout page) {
        page.input(2, 2).items(recipe.inputItem[0].displayStacks());
        page.output(92, 2).item(recipe.result());
    }

    @Override
    public void draw(SolBlasterRecipe recipe, GuiGraphicsExtractor graphics) {
        RecipePanel.region(graphics, TEXTURE, 0, 0, 33, 33, 109, 19);
    }
}
