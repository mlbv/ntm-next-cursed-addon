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
import com.hbm.integration.recipeviewer.PageIds;
import com.hbm.integration.recipeviewer.PageLayout;
import com.hbm.integration.recipeviewer.RecipePage;
import com.hbm.integration.recipeviewer.RecipePages;
import com.hbm.integration.recipeviewer.RecipePanel;
import com.hbm.util.TooltipStyle;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.CursedItems;
import com.leafia.items.machine.LeafiaFuelItem;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class LeafiaRodPages {
    private LeafiaRodPages() {}

    public static void register() {
        RecipePages.addon(new Uncrafting());
        RecipePages.addon(new Breeding());
    }

    public static final class Uncrafting extends RecipePage<LeafiaFuelItem> {
        private static final Identifier TEXTURE =
                Identifier.parse("leafia:textures/gui/jei/generic_fuel_uncrafting.png");
        private final List<LeafiaFuelItem> rows =
                CursedItems.LEAFIA_RODS.stream()
                        .map(handle -> handle.get())
                        .filter(rod -> rod.definition.baseItem != null)
                        .toList();

        private Uncrafting() {
            super(Identifier.parse("leafia:generic_rod_uncrafting"), LeafiaFuelItem.class);
        }

        @Override
        public Component title() {
            return Component.translatable("info.leafiarod.jei.name");
        }

        @Override
        public ItemStack icon() {
            return new ItemStack(CursedItems.LEAFIA_ROD.get());
        }

        @Override
        public int width() {
            return 96;
        }

        @Override
        public int height() {
            return 56;
        }

        @Override
        public List<LeafiaFuelItem> rows() {
            return rows;
        }

        @Override
        public Identifier rowId(LeafiaFuelItem rod) {
            return PageIds.derived(id(), BuiltInRegistries.ITEM.getKey(rod).getPath());
        }

        @Override
        public List<ItemStack> catalysts() {
            return List.of(new ItemStack(Blocks.CRAFTING_TABLE));
        }

        @Override
        public void layout(LeafiaFuelItem rod, PageLayout page) {
            page.input(3, 3).item(rod);
            page.output(59, 13).item(rod.definition.baseStack());
            page.output(77, 13).item(CursedItems.LEAFIA_ROD.get());
        }

        @Override
        public void draw(LeafiaFuelItem rod, GuiGraphicsExtractor graphics) {
            RecipePanel.region(graphics, TEXTURE, 0, 0, 0, 0, width(), height());
            int y = 39;
            for (var line :
                    TooltipStyle.lines(Component.translatable("info.leafiarod.jei.message"))) {
                RecipePanel.centred(graphics, line, 48, y, 0xFF404040);
                y += 9;
            }
        }
    }

    public record Decay(LeafiaFuelItem input, LeafiaFuelItem output) {}

    public static final class Breeding extends RecipePage<Decay> {
        private static final Identifier TEXTURE =
                Identifier.parse("leafia:textures/gui/jei/gui_nei_fusion.png");
        private final List<Decay> rows =
                CursedItems.LEAFIA_RODS.stream()
                        .map(handle -> handle.get())
                        .filter(rod -> rod.definition.decayProduct != null)
                        .map(
                                rod ->
                                        new Decay(
                                                rod,
                                                CursedItems.LEAFIA_RODS.stream()
                                                        .map(handle -> handle.get())
                                                        .filter(
                                                                product ->
                                                                        product.definition.function
                                                                                .equals(
                                                                                        rod.definition
                                                                                                .decayProduct))
                                                        .findFirst()
                                                        .orElseThrow()))
                        .toList();

        private Breeding() {
            super(Identifier.parse("leafia:generic_rod_decay"), Decay.class);
        }

        @Override
        public Component title() {
            return Component.translatable("info.leafiarod.jei.decay");
        }

        @Override
        public ItemStack icon() {
            return new ItemStack(CursedBlocks.LWR_ELEMENT.get());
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
        public List<Decay> rows() {
            return rows;
        }

        @Override
        public Identifier rowId(Decay row) {
            return PageIds.derived(id(), BuiltInRegistries.ITEM.getKey(row.input()).getPath());
        }

        @Override
        public List<ItemStack> catalysts() {
            return List.of(
                    new ItemStack(CursedBlocks.LWR_ELEMENT.get()),
                    new ItemStack(CursedBlocks.REACTOR_ELEMENT.get()),
                    new ItemStack(CursedBlocks.REACTOR_ELEMENT_BLANK.get()),
                    new ItemStack(ModBlocks.REACTOR_ZIRNOX.get()),
                    new ItemStack(ModBlocks.REACTOR_RESEARCH.get()),
                    new ItemStack(CursedBlocks.MACHINE_DIFURNACE_RTG.get()),
                    new ItemStack(CursedBlocks.HEATER_RT.get()));
        }

        @Override
        public void layout(Decay row, PageLayout page) {
            page.input(2, 2).item(row.input());
            page.output(92, 2).item(row.output());
        }

        @Override
        public void draw(Decay row, GuiGraphicsExtractor graphics) {
            RecipePanel.region(graphics, TEXTURE, 0, 0, 33, 33, width(), height());
        }
    }
}
