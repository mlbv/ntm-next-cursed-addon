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

import com.hbm.client.gui.SmoothGaugeElement;
import com.hbm.integration.recipeviewer.GenericMachinePage;
import com.hbm.integration.recipeviewer.PageLayout;
import com.hbm.integration.recipeviewer.RecipePage;
import com.hbm.inventory.fluid.FluidStackNTM;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.recipes.PlasmaForgeRecipe;
import com.hbm.inventory.recipes.SolderingRecipe;
import com.hbm.inventory.recipes.ingredient.CountIngredient;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.machine.BlueprintsItem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

public final class CursedMachinePage<T extends GenericRecipe> extends RecipePage<T> {
    private static final CountIngredient[] NO_INPUTS = new CountIngredient[0];

    public enum Kind {
        CENTRIFUGE("centrifuge", 163, 55),
        CHEMPLANT("chemplant", 163, 55),
        ASSEMBLER("assembler", 163, 61),
        REFINERY("refinery", 163, 37),
        VACUUM("refinery_vacuum", 145, 37),
        CRACKING("cracking", 145, 37),
        REFORMER("reformer", 127, 37),
        HYDROTREATER("hydrotreater", 127, 37),
        ARC_WELDER("arc_welder", 163, 55),
        SOLDERING("solderer", 163, 55),
        ACIDIZER("acidizer", 155, 55),
        PUREX("purex", 163, 55),
        PLASMA_FORGE("plasma_forge", 163, 55);

        final Identifier texture;
        final int width, height;

        Kind(String sheet, int width, int height) {
            texture = Identifier.parse("leafia:textures/gui/jei/" + sheet + ".png");
            this.width = width;
            this.height = height;
        }
    }

    public record FluidBar(
            FluidStackNTM content,
            boolean input,
            int x,
            int y,
            int width,
            int height,
            boolean horizontal) {}

    private final RecipePage<T> original;
    private final Kind kind;

    public CursedMachinePage(RecipePage<T> original, Kind kind) {
        super(original.id(), original.rowType());
        this.original = original;
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    public Identifier texture() {
        return kind.texture;
    }

    @Override
    public Component title() {
        return original.title();
    }

    @Override
    public ItemStack icon() {
        return original.icon();
    }

    @Override
    public int width() {
        return kind.width;
    }

    @Override
    public int height() {
        return kind.height;
    }

    @Override
    public List<T> rows() {
        return original.rows();
    }

    @Override
    public Identifier rowId(T row) {
        return original.rowId(row);
    }

    @Override
    public List<ItemStack> catalysts() {
        return original.catalysts();
    }

    @Override
    public boolean hidden(T row) {
        return original.hidden(row);
    }

    @Override
    public LookupFilter lookupFilter() {
        return original.lookupFilter();
    }

    private static void input(
            PageLayout page, CountIngredient[] ingredients, int slot, int x, int y) {
        if (slot < ingredients.length)
            page.input(x + 1, y + 1).items(ingredients[slot].displayStacks());
    }

    private static void output(PageLayout page, GenericRecipe row, int slot, int x, int y) {
        var outputs = row.outputItems();
        if (outputs == null) return;
        if (slot < outputs.length && !outputs[slot].unwrap().isEmpty())
            GenericMachinePage.outputSlot(page.output(x + 1, y + 1), outputs[slot]);
    }

    private static void blueprint(PageLayout page, GenericRecipe row, int x, int y) {
        if (row.isPooled() && row.getPools().length > 0) {
            page.input(x + 1, y + 1).item(BlueprintsItem.make(row.getPools()[0]));
        }
    }

    private static void battery(PageLayout page, int x, int y) {
        page.display(x + 1, y + 1).items(CursedMachinePages.batteries());
    }

    @Override
    public void layout(T row, PageLayout page) {
        CountIngredient[] inputs = row.inputItem == null ? NO_INPUTS : row.inputItem;
        switch (kind) {
            case CENTRIFUGE -> {
                input(page, inputs, 0, 19, 1);
                for (int i = 0; i < 4; i++) output(page, row, i, 127 + i % 2 * 18, 1 + i / 2 * 36);
                battery(page, 19, 37);
            }
            case CHEMPLANT, PUREX -> {
                for (int i = 0; i < 3; i++) input(page, inputs, i, 37 + i * 18, 37);
                blueprint(page, row, 19, 1);
                if (kind == Kind.CHEMPLANT) {
                    for (int i = 0; i < 3; i++) output(page, row, i, 109 + i * 18, 37);
                } else {
                    for (int i = 0; i < 6; i++)
                        output(page, row, i, 109 + i % 2 * 18, 1 + i / 2 * 18);
                }
                battery(page, 1, 37);
            }
            case ASSEMBLER, PLASMA_FORGE -> {
                int x = kind == Kind.ASSEMBLER ? 28 : 37;
                for (int i = 0; i < 12; i++) input(page, inputs, i, x + i % 4 * 18, 1 + i / 4 * 18);
                blueprint(page, row, kind == Kind.ASSEMBLER ? 109 : 127, 1);
                output(page, row, 0, kind == Kind.ASSEMBLER ? 136 : 145, 19);
                if (kind == Kind.PLASMA_FORGE) battery(page, 1, 36);
            }
            case REFINERY -> output(page, row, 0, 145, 10);
            case ARC_WELDER -> {
                for (int i = 0; i < 3; i++) input(page, inputs, i, 37 + i * 18, 10);
                output(page, row, 0, 127, 10);
                battery(page, 1, 37);
            }
            case SOLDERING -> {
                var solder = (SolderingRecipe) row;
                for (int i = 0; i < 3; i++) input(page, solder.toppings(), i, 37 + i * 18, 1);
                for (int i = 0; i < 2; i++) input(page, solder.pcb(), i, 37 + i * 18, 19);
                input(page, solder.solder(), 0, 73, 19);
                output(page, row, 0, 127, 10);
                battery(page, 1, 37);
            }
            case ACIDIZER -> {
                input(page, inputs, 0, 73, 19);
                output(page, row, 0, 133, 19);
                battery(page, 1, 37);
            }
            case VACUUM, CRACKING, REFORMER, HYDROTREATER -> {}
        }
        for (FluidBar bar : fluidBars(row)) {
            if (bar.content().type() == Fluids.EMPTY) continue;
            var slot = bar.input() ? page.lookupInput() : page.lookupOutput();
            slot.fluid(bar.content());
        }
    }

    private static void bars(
            List<FluidBar> result,
            FluidStackNTM[] contents,
            int limit,
            boolean input,
            int x,
            int y,
            int width,
            int height,
            int step,
            boolean horizontal) {
        for (int i = 0; i < Math.min(contents.length, limit); i++) {
            result.add(
                    new FluidBar(contents[i], input, x + i * step, y, width, height, horizontal));
        }
    }

    public List<FluidBar> fluidBars(T row) {
        List<FluidBar> bars = new ArrayList<>();
        FluidStackNTM[] in = row.inputFluid, out = row.outputFluid;
        switch (kind) {
            case CHEMPLANT, PUREX -> {
                bars(bars, in, 3, true, 37, 1, 16, 26, 18, false);
                if (kind == Kind.CHEMPLANT) bars(bars, out, 3, false, 109, 1, 16, 26, 18, false);
                else bars(bars, out, 1, false, 145, 1, 16, 52, 0, false);
            }
            case ASSEMBLER -> {
                bars(bars, in, 1, true, 28, 55, 52, 4, 0, true);
                bars(bars, out, 1, false, 100, 55, 52, 4, 0, true);
            }
            case REFINERY, VACUUM, REFORMER -> {
                if (in.length > 0)
                    bars.add(
                            new FluidBar(
                                    new FluidStackNTM(in[0].type(), 1000, in[0].pressure()),
                                    true,
                                    37,
                                    1,
                                    16,
                                    34,
                                    false));
                bars(bars, out, kind == Kind.REFORMER ? 3 : 4, false, 73, 1, 16, 34, 18, false);
            }
            case CRACKING -> {
                bars(bars, in, 1, true, 37, 1, 16, 34, 0, false);
                bars.add(
                        new FluidBar(
                                new FluidStackNTM(NTMFluids.STEAM, 200),
                                true,
                                55,
                                1,
                                16,
                                34,
                                false));
                bars(bars, out, 2, false, 91, 1, 16, 34, 18, false);
                bars.add(
                        new FluidBar(
                                new FluidStackNTM(NTMFluids.SPENTSTEAM, 2),
                                false,
                                127,
                                1,
                                16,
                                34,
                                false));
            }
            case HYDROTREATER -> {
                if (in.length > 1) bars.add(new FluidBar(in[1], true, 37, 1, 16, 34, false));
                if (in.length > 0)
                    bars.add(
                            new FluidBar(
                                    new FluidStackNTM(in[0].type(), 1000, in[0].pressure()),
                                    true,
                                    55,
                                    1,
                                    16,
                                    34,
                                    false));
                bars(bars, out, 2, false, 91, 1, 16, 34, 18, false);
            }
            case ARC_WELDER, SOLDERING -> bars(bars, in, 1, true, 37, 37, 52, 16, 0, true);
            case ACIDIZER -> bars(bars, in, 1, true, 37, 1, 16, 52, 0, false);
            case PLASMA_FORGE -> bars(bars, in, 1, true, 109, 1, 16, 52, 0, false);
            case CENTRIFUGE -> {}
        }
        return bars;
    }

    @Override
    public void draw(T row, GuiGraphicsExtractor graphics) {
        CursedRecipeDraws.background(graphics, kind.texture, width(), height());
        switch (kind) {
            case CENTRIFUGE -> {
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 55, 1, 176, 0, 54, 54, 144, false);
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 19, 19, 194, 54, 18, 18, 48, true);
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 1, 1, 176, 54, 17, 54, 480, true);
            }
            case ASSEMBLER -> {
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 100, 19, 16, 104, 36, 18, 48, false);
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 2, 2, 0, 104, 16, 58, 480, true);
            }
            case ARC_WELDER, SOLDERING -> {
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 2, 2, 176, 0, 16, 34, 480, true);
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 93, 11, 192, 0, 32, 14, 144, false);
                CursedRecipeDraws.costs(graphics, row, width(), height());
            }
            case ACIDIZER -> {
                CursedRecipeDraws.animation(graphics, kind.texture, 2, 2, 176, 0, 16, 34, 60, true);
                CursedRecipeDraws.animation(
                        graphics, kind.texture, 98, 19, 192, 0, 22, 16, 600, false);
            }
            case PUREX -> {}
            default ->
                    CursedRecipeDraws.animation(
                            graphics, kind.texture, 2, 2, 176, 0, 16, 34, 480, true);
        }
        List<FluidBar> bars = fluidBars(row);
        long maximum = 0;
        for (FluidBar bar : bars) maximum = Math.max(maximum, bar.content().amount());
        for (FluidBar bar : bars) CursedRecipeDraws.fluid(graphics, bar, maximum);
        if (kind == Kind.PLASMA_FORGE) {
            long maximumIgnition = 1;
            for (T recipe : rows())
                maximumIgnition =
                        Math.max(maximumIgnition, ((PlasmaForgeRecipe) recipe).ignitionTemp);
            SmoothGaugeElement.draw(
                    graphics,
                    28,
                    28,
                    ((PlasmaForgeRecipe) row).ignitionTemp / (double) maximumIgnition,
                    5,
                    2,
                    1,
                    0xA00000,
                    0);
        }
    }

    @Override
    public void tooltip(T row, double mouseX, double mouseY, Consumer<Component> output) {
        for (FluidBar bar : fluidBars(row))
            CursedRecipeDraws.fluidTooltip(bar, mouseX, mouseY, output);
        if (kind == Kind.PLASMA_FORGE
                && mouseX >= 19
                && mouseX <= 37
                && mouseY >= 19
                && mouseY <= 37) {
            output.accept(
                    Component.translatable(
                            "gui.leafia.recipe.ignition_value",
                            CursedRecipeDraws.si(((PlasmaForgeRecipe) row).ignitionTemp, false)));
        }
    }
}
