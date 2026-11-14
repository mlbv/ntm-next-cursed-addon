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

import com.hbm.blocks.ModBlocks;
import com.hbm.integration.recipeviewer.PageLayout;
import com.hbm.integration.recipeviewer.RecipePanel;
import com.hbm.integration.recipeviewer.TablePage;
import com.leafia.inventory.recipes.CursedDfcRecipe;
import com.leafia.inventory.recipes.CursedDfcRecipes;
import java.text.DecimalFormat;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedDfcPage extends TablePage<CursedDfcRecipe> {
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/jei/gui_nei_dfc.png");
    private static final DecimalFormat FLUX = new DecimalFormat("0.00");

    public CursedDfcPage() {
        super(Identifier.parse("leafia:dfc"), CursedDfcRecipe.class);
    }

    @Override
    public Component title() {
        return Component.translatable("jei.leafia.dfc");
    }

    @Override
    public ItemStack icon() {
        return new ItemStack(ModBlocks.CRATE_TUNGSTEN);
    }

    @Override
    public int width() {
        return 134;
    }

    @Override
    public int height() {
        return 52;
    }

    @Override
    public List<CursedDfcRecipe> rows() {
        return CursedDfcRecipes.INSTANCE.recipes();
    }

    @Override
    public List<ItemStack> catalysts() {
        return List.of(icon());
    }

    @Override
    public void layout(CursedDfcRecipe recipe, PageLayout page) {
        page.input(60, 31).items(recipe.inputItem[0].displayStacks());
        page.output(96, 31).item(recipe.result());
    }

    @Override
    public void draw(CursedDfcRecipe recipe, GuiGraphicsExtractor graphics) {
        RecipePanel.region(graphics, TEXTURE, 0, 0, 0, 0, width(), height());
        RecipePanel.leftAligned(
                graphics, Component.translatable("gui.leafia.recipe.dfc.spark"), 8, 8, 0xFF404040);
        RecipePanel.rightAligned(
                graphics, Component.literal(fluxText(recipe.requiredFlux())), 80, 8, 0xFFA82A0E);
    }

    public static String fluxText(long flux) {
        long divisor = 1;
        int unit = -1;
        while (unit < 5 && flux / (double) divisor >= 1000) {
            divisor *= 1000;
            unit++;
        }
        if (unit < 0) return Long.toString(flux);
        float rounded = Math.round(flux / (double) divisor * 100) / (float) 100;
        return FLUX.format(rounded) + "kMGTPE".charAt(unit);
    }
}
