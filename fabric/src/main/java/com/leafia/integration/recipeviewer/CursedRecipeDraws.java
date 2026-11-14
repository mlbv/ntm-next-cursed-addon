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

import com.hbm.client.gui.FluidGauge;
import com.hbm.integration.recipeviewer.RecipePanel;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.FluidTraitTooltip;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.util.GameTime;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class CursedRecipeDraws {
    private static final String[] PREFIX = {"k", "M", "G", "T", "P", "E", "Z", "Y", "R", "Q"};

    private CursedRecipeDraws() {}

    public static void background(
            GuiGraphicsExtractor graphics, Identifier texture, int width, int height) {
        RecipePanel.region(graphics, texture, 0, 0, 6, 15, width, height);
    }

    public static int animationPixels(long millis, int period, int dimension) {
        return (int) (Math.floorMod(millis, period * 50L) * (dimension + 1) / (period * 50L));
    }

    public static void animation(
            GuiGraphicsExtractor graphics,
            Identifier texture,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height,
            int period,
            boolean topInverted) {
        int amount = animationPixels(GameTime.now(), period, topInverted ? height : width);
        if (topInverted)
            RecipePanel.region(
                    graphics, texture, x, y + amount, u, v + amount, width, height - amount);
        else RecipePanel.region(graphics, texture, x, y, u, v, amount, height);
    }

    public static void fluid(
            GuiGraphicsExtractor graphics, CursedMachinePage.FluidBar bar, long maximum) {
        var stack = bar.content();
        int length = bar.horizontal() ? bar.width() : bar.height();
        int filled = maximum == 0 ? 0 : (int) Math.ceil(stack.amount() * length / (float) maximum);
        if (filled == 0) return;
        int color = -1;
        Identifier texture = FluidGauge.sheet(stack.type());
        if (texture == null)
            throw new IllegalArgumentException(
                    "Recipe fluid has no authored sheet: " + stack.type());
        int x = bar.x() + 1, y = bar.y() + 1;
        if (bar.horizontal()) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    x,
                    y,
                    16,
                    0,
                    filled,
                    bar.height(),
                    -filled,
                    bar.height(),
                    16,
                    16,
                    color);
        } else {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    x,
                    y + bar.height() - filled,
                    0,
                    16 - filled,
                    bar.width(),
                    filled,
                    bar.width(),
                    filled,
                    16,
                    16,
                    color);
        }
    }

    public static void fluidTooltip(
            CursedMachinePage.FluidBar bar,
            double mouseX,
            double mouseY,
            Consumer<Component> output) {
        if (mouseX < bar.x() + 1
                || mouseX > bar.x() + bar.width() + 1
                || mouseY < bar.y() + 1
                || mouseY > bar.y() + bar.height() + 1) return;
        output.accept(NTMFluidProperties.getDisplayName(bar.content().type()));
        output.accept(
                Component.translatable(
                                "gui.leafia.recipe.fluid_amount",
                                Long.toString(bar.content().amount()))
                        .withStyle(ChatFormatting.GRAY));
        if (bar.content().pressure() != 0)
            output.accept(
                    Component.translatable(
                                    "gui.leafia.recipe.fluid_pressure", bar.content().pressure())
                            .withStyle(ChatFormatting.RED));
        FluidTraitTooltip.describe(bar.content().type(), output);
    }

    public static String decimalFormat(double value) {
        String fraction = Double.toString(value - Math.floor(value));
        if (fraction.endsWith(".0")) fraction = fraction.substring(0, fraction.length() - 2);
        int dot = fraction.indexOf('.');
        int decimals = dot < 0 ? 0 : Math.clamp(fraction.length() - dot - 1, 0, 3);
        return "%,1." + decimals + "f";
    }

    public static String si(double value, boolean space) {
        int exponent =
                value <= 0 ? 0 : (int) Math.min(Math.floor(Math.log(value) / Math.log(1000)), 9);
        double scaled = value / Math.pow(1000, exponent);
        return String.format(Locale.ROOT, decimalFormat(value), scaled)
                + (space ? " " : "")
                + (exponent <= 0 ? "" : PREFIX[exponent - 1]);
    }

    private static boolean shift() {
        return InputConstants.isKeyDown(
                        Minecraft.getInstance().getWindow(), InputConstants.KEY_LSHIFT)
                || InputConstants.isKeyDown(
                        Minecraft.getInstance().getWindow(), InputConstants.KEY_RSHIFT);
    }

    public static void costs(
            GuiGraphicsExtractor graphics, GenericRecipe row, int width, int height) {
        boolean shift = shift();
        double duration = shift ? row.duration : row.duration / 20F;
        double power = shift ? row.power : row.power * 20F;
        Component time =
                Component.translatable(
                        shift ? "gui.leafia.recipe.time_t" : "gui.leafia.recipe.time_s",
                        String.format(Locale.ROOT, decimalFormat(duration), duration));
        Component energy =
                Component.translatable(
                        shift ? "gui.leafia.recipe.energy_t" : "gui.leafia.recipe.energy_s",
                        Component.translatable("gui.leafia.recipe.energy_value", si(power, true)));
        RecipePanel.rightAligned(graphics, time, width, height - 18, 0xFF404040);
        RecipePanel.rightAligned(graphics, energy, width, height - 9, 0xFF404040);
    }
}
