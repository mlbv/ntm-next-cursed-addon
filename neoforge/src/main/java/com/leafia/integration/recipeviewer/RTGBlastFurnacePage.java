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

import com.hbm.config.InteractionConfig;
import com.hbm.integration.recipeviewer.GenericMachinePage;
import com.hbm.integration.recipeviewer.PageLayout;
import com.hbm.integration.recipeviewer.RTGPage;
import com.hbm.integration.recipeviewer.RecipePages;
import com.hbm.integration.recipeviewer.RecipePanel;
import com.hbm.integration.recipeviewer.TablePage;
import com.leafia.blocks.CursedBlocks;
import com.leafia.client.gui.RTGBlastFurnaceScreen;
import com.leafia.inventory.recipes.RTGBlastFurnaceRecipe;
import com.leafia.inventory.recipes.RTGBlastFurnaceRecipes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class RTGBlastFurnacePage extends TablePage<RTGBlastFurnaceRecipe> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/processing/gui_rtg_difurnace.png");

    private RTGBlastFurnacePage() {
        super(Identifier.parse("leafia:rtg_blast_furnace"), RTGBlastFurnaceRecipe.class);
    }

    public static void register() {
        var page = new RTGBlastFurnacePage();
        RecipePages.addon(page);
        CursedRecipePages.replace(
                new RTGPage() {
                    @Override
                    public List<ItemStack> catalysts() {
                        var machines = new ArrayList<>(RecipePages.RTG.catalysts());
                        machines.add(new ItemStack(CursedBlocks.MACHINE_DIFURNACE_RTG.get()));
                        return machines;
                    }

                    @Override
                    public void layout(RTGPage.Recipe recipe, PageLayout page) {
                        page.input(48, 24).background().item(recipe.pellet());
                        page.output(102, 24).background().item(recipe.depleted());
                        page.catalyst(75, 31).items(catalysts());
                    }
                });
        RecipePages.addonClickArea(RTGBlastFurnaceScreen.class, 102, 36, 21, 14, page);
        RecipePages.addonClickArea(RTGBlastFurnaceScreen.class, 58, 36, 18, 16, RecipePages.RTG);
    }

    @Override
    public Component title() {
        return Component.translatable("container.diFurnaceRTG");
    }

    @Override
    public ItemStack icon() {
        return new ItemStack(CursedBlocks.MACHINE_DIFURNACE_RTG.get());
    }

    @Override
    public int width() {
        return 166;
    }

    @Override
    public int height() {
        return 65;
    }

    @Override
    public List<RTGBlastFurnaceRecipe> rows() {
        return RTGBlastFurnaceRecipes.INSTANCE.recipes();
    }

    @Override
    public List<ItemStack> catalysts() {
        return List.of(icon());
    }

    @Override
    public boolean hidden(RTGBlastFurnaceRecipe recipe) {
        return InteractionConfig.recipeViewerHidesSecrets && GenericMachinePage.isSecret(recipe);
    }

    @Override
    public void layout(RTGBlastFurnaceRecipe recipe, PageLayout page) {
        page.input(75, 7).items(recipe.inputItem[0].displayStacks());
        page.input(75, 43).items(recipe.inputItem[1].displayStacks());
        page.output(129, 25).item(recipe.result());
    }

    @Override
    public void draw(RTGBlastFurnaceRecipe recipe, GuiGraphicsExtractor graphics) {
        RecipePanel.region(graphics, TEXTURE, 0, 0, 5, 11, width(), height());
    }
}
