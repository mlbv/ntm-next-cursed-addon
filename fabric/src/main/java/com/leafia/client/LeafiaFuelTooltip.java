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

import com.hbm.client.ModifierKeys;
import com.hbm.util.GameTime;
import com.leafia.items.machine.LeafiaFuelDisplay;
import com.leafia.items.machine.LeafiaFuelItem;
import com.leafia.items.machine.LeafiaFuelPhysics;
import com.leafia.items.machine.LeafiaFuelState;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public final class LeafiaFuelTooltip {
    private LeafiaFuelTooltip() {}

    public static void append(LeafiaFuelItem item, ItemStack stack, Consumer<Component> lines) {
        var fuel = item.stats();
        var state = LeafiaFuelItem.data(stack);
        var definition = item.definition;
        var equation = LeafiaFuelDisplay.equation(definition.function);
        if (ModifierKeys.detailsHeld()) {
            lines.accept(
                    Component.translatable("item.leafiarod.heatfunc_shift")
                            .withStyle(ChatFormatting.YELLOW));
            for (String row : item.heatGraph())
                lines.accept(Component.literal("  " + row).withStyle(color(equation.rating())));
        } else {
            var material =
                    definition.baseItem == null
                            ? Component.empty()
                            : definition
                                    .baseStack()
                                    .getHoverName()
                                    .copy()
                                    .withStyle(ChatFormatting.DARK_GRAY);
            if (fuel.life() != 0)
                material.append(
                        Component.literal(
                                        (definition.baseItem == null ? "" : "  ")
                                                + "["
                                                + (int)
                                                        Math.max(
                                                                Math.ceil(
                                                                        (1
                                                                                        - state
                                                                                                        .depletion()
                                                                                                / fuel
                                                                                                        .life())
                                                                                * 100),
                                                                0)
                                                + "%]")
                                .withStyle(ChatFormatting.DARK_GREEN));
            if (definition.baseItem != null || fuel.life() != 0) lines.accept(material);
            if (definition.decayProduct != null)
                lines.accept(
                        indented("item.leafiarod.decays", item.decayLabel())
                                .withStyle(ChatFormatting.DARK_GRAY));
            if (fuel.life() != 0)
                lines.accept(
                        indented(
                                        "item.leafiarod.life",
                                        temperature(Double.toString(units(fuel.life()))))
                                .withStyle(ChatFormatting.DARK_GREEN));
            if (!equation.expression().equals("0")
                    && !LeafiaFuelPhysics.disablesDecay(definition.function)) {
                double decay = state.decay() * 20;
                if (SludgeUnits.enabled())
                    decay = SludgeUnits.perSecondToPerStevejob(SludgeUnits.celsiusToGrille(decay));
                var rate =
                        Component.translatable(
                                SludgeUnits.enabled()
                                        ? "leafia.fuel.unit.grille_per_stevejob"
                                        : "leafia.fuel.unit.celsius_per_second",
                                "+" + number(decay, 3));
                lines.accept(
                        indented("item.leafiarod.decayheat", rate).withStyle(ChatFormatting.GOLD));
            }
            if (fuel.emission() != 1)
                lines.accept(
                        indented(
                                        "item.leafiarod.reac.out",
                                        LeafiaFuelDisplay.multiplier(fuel.emission()))
                                .withStyle(ChatFormatting.AQUA));
            if (fuel.reactivity() != 1)
                lines.accept(
                        indented(
                                        "item.leafiarod.reac.in",
                                        LeafiaFuelDisplay.multiplier(fuel.reactivity()))
                                .withStyle(ChatFormatting.AQUA));
            if (definition.splitWithAny)
                lines.accept(indented("item.leafiarod.pref.all").withStyle(ChatFormatting.AQUA));
            else if (definition.splitWithFast)
                lines.accept(
                        indented("item.leafiarod.pref.fast")
                                .withStyle(ChatFormatting.LIGHT_PURPLE));
            if (!definition.splitIntoFast)
                lines.accept(indented("item.leafiarod.moderated").withStyle(ChatFormatting.AQUA));
            lines.accept(Component.empty());
            lines.accept(
                    Component.translatable("item.leafiarod.heatfunc", expression(equation, state))
                            .withStyle(ChatFormatting.YELLOW));
            lines.accept(
                    Component.translatable(
                                    "item.leafiarod.temp",
                                    temperature(number(units(state.heat()), 1)))
                            .withStyle(ChatFormatting.GOLD));
        }
        if (fuel.meltingPoint() == 0) return;
        lines.accept(
                Component.translatable(
                                "item.leafiarod.meltingpt",
                                temperature(number(units(fuel.meltingPoint()), 1)))
                        .withStyle(ChatFormatting.DARK_RED));
        int status = LeafiaFuelDisplay.status(state.heat(), fuel.meltingPoint(), state.melting());
        boolean digamma = definition.function.equals("dgomega");
        ChatFormatting color =
                switch (status) {
                    case -1 -> digamma ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_AQUA;
                    case 0 -> digamma ? ChatFormatting.RED : ChatFormatting.LIGHT_PURPLE;
                    case 1 -> digamma ? ChatFormatting.DARK_RED : ChatFormatting.GREEN;
                    case 2 -> digamma ? ChatFormatting.GRAY : ChatFormatting.RED;
                    case 3 -> digamma ? ChatFormatting.GRAY : ChatFormatting.DARK_RED;
                    default -> throw new IllegalStateException("Unknown fuel status " + status);
                };
        int fill = LeafiaFuelDisplay.barFill(state.heat(), fuel.meltingPoint());
        ChatFormatting empty = state.heat() < 0 ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY;
        lines.accept(
                Component.literal("[")
                        .withStyle(color)
                        .append(
                                Component.literal("|".repeat(fill))
                                        .withStyle(
                                                state.heat() < 0
                                                        ? ChatFormatting.DARK_GRAY
                                                        : color))
                        .append(Component.literal("|".repeat(60 - fill)).withStyle(empty))
                        .append(Component.literal("]").withStyle(color)));
        if (status == 3 && Math.floorMod(GameTime.ticks(), 20) >= 11)
            lines.accept(Component.empty());
        else
            lines.accept(
                    indented("item.leafiarod.status." + (status + 1) + (digamma ? "dg" : ""))
                            .withStyle(
                                    status < 0
                                            ? (digamma ? ChatFormatting.GREEN : ChatFormatting.AQUA)
                                            : color));
    }

    private static MutableComponent expression(
            LeafiaFuelDisplay.Equation equation, LeafiaFuelState state) {
        if (equation.expression().isEmpty())
            return Component.translatable("leafia.fuel.equation.indescribable")
                    .withStyle(ChatFormatting.DARK_RED);
        var out = Component.empty();
        String expression = equation.expression();
        int start = 0;
        for (int at = 0; at < expression.length(); at++) {
            if (expression.charAt(at) != '{') continue;
            out.append(Component.literal(expression.substring(start, at)));
            if (expression.startsWith("{x}", at))
                out.append(
                        Component.translatable(
                                        "leafia.fuel.unit.celsius", number(state.incoming(), 2))
                                .withStyle(ChatFormatting.RED));
            else if (expression.startsWith("{t}", at))
                out.append(
                        Component.literal("(")
                                .withStyle(ChatFormatting.GOLD)
                                .append(
                                        Component.translatable(
                                                "leafia.fuel.unit.celsius",
                                                number(state.heat(), 2)))
                                .append(Component.literal("-20)")));
            else
                throw new IllegalStateException(
                        "Unknown heat equation token " + expression.substring(at));
            at += 2;
            start = at + 1;
        }
        out.append(Component.literal(expression.substring(start)));
        if (equation.rating() != LeafiaFuelDisplay.Rating.NONE)
            out.append(Component.literal(" "))
                    .append(
                            Component.translatable(
                                            "leafia.fuel.rating."
                                                    + equation.rating()
                                                            .name()
                                                            .toLowerCase(Locale.ROOT))
                                    .withStyle(color(equation.rating())));
        return out;
    }

    private static ChatFormatting color(LeafiaFuelDisplay.Rating rating) {
        return switch (rating) {
            case FINE -> ChatFormatting.DARK_GREEN;
            case POOR -> ChatFormatting.DARK_AQUA;
            case RISKY -> ChatFormatting.GOLD;
            case DANGEROUS -> ChatFormatting.RED;
            case JUST_NO -> ChatFormatting.DARK_RED;
            case KYS -> ChatFormatting.LIGHT_PURPLE;
            case UNKNOWN -> ChatFormatting.GRAY;
            case NONE -> ChatFormatting.YELLOW;
        };
    }

    private static MutableComponent indented(String key, Object... arguments) {
        return Component.literal("  ").append(Component.translatable(key, arguments));
    }

    private static double units(double value) {
        return SludgeUnits.enabled() ? SludgeUnits.celsiusToGrille(value) : value;
    }

    private static MutableComponent temperature(String value) {
        return Component.translatable(
                SludgeUnits.enabled() ? "leafia.fuel.unit.grille" : "leafia.fuel.unit.celsius",
                value);
    }

    private static String number(double value, int digits) {
        return String.format(Locale.ROOT, "%." + digits + "f", value);
    }
}
