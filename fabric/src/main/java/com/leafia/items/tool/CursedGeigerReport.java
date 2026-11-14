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

package com.leafia.items.tool;

import com.hbm.extprop.LivingHazards;
import com.hbm.handler.HazmatRegistry;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.packet.PacketWire;
import com.hbm.platform.Platform;
import com.hbm.util.ContaminationUtil;
import com.leafia.hazard.CursedHazardData;
import com.leafia.packet.GeigerReportPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class CursedGeigerReport {
    public record Readings(
            double chunk,
            double environment,
            double received,
            double accumulated,
            double resistance,
            double coefficient,
            boolean classification,
            double activation) {}

    private CursedGeigerReport() {}

    public static Readings capture(Player player) {
        double modifier = ContaminationUtil.calculateRadiationMod(player);
        double environment = ContaminationUtil.getPlayerRads(player);
        return new Readings(
                RadiationSystemNT.getRadForCoord(
                        (ServerLevel) player.level(), player.blockPosition()),
                environment,
                environment * modifier,
                LivingHazards.radiation(player),
                (1 - modifier) * 100,
                HazmatRegistry.getResistance(player) * 100.0,
                CursedHazardData.ENABLE_CLASSIFICATION.get(),
                Platform.isModLoaded("hbmspace") ? LivingHazards.neutron(player) : Double.NaN);
    }

    public static void report(Player player) {
        PacketWire.sendTo(new GeigerReportPayload(capture(player)), (ServerPlayer) player);
    }

    public static List<Component> lines(Readings raw, boolean novelty) {
        double chunk = raw.chunk,
                environment = raw.environment,
                received = raw.received,
                accumulated = raw.accumulated;
        if (raw.classification) {
            environment /= 100;
            received /= 100;
            accumulated /= 100;
        }
        if (novelty) {
            chunk = chunk / 100 / .8571429;
            if (raw.classification) {
                environment /= 6;
                received /= 6;
                accumulated /= 6;
            } else {
                environment = environment / 100 / .8571429;
                received = received / 100 / .8571429;
                accumulated = accumulated / 100 / .8571429;
            }
            chunk *= 37;
            environment *= 37;
            received *= 37;
        }
        String doseUnit =
                novelty
                        ? (raw.classification ? "dyatlov" : "expie")
                        : (raw.classification ? "sv" : "rad");
        ChatFormatting resistanceColor =
                raw.coefficient > 0 ? ChatFormatting.GREEN : ChatFormatting.WHITE;
        List<Component> lines =
                new ArrayList<>(
                        List.of(
                                Component.translatable(
                                                "leafia.geiger.title_format",
                                                Component.translatable("geiger.title"))
                                        .withStyle(ChatFormatting.GOLD),
                                row(
                                        "geiger.chunkRad",
                                        novelty ? "expie_rate" : "rad_rate",
                                        number(raw.chunk, chunk, 1E-3, 3),
                                        rateColor(raw.chunk)),
                                row(
                                        "geiger.envRad",
                                        doseUnit + "_rate",
                                        number(raw.environment, environment, 1E-3, 3),
                                        rateColor(raw.environment)),
                                row(
                                        "geiger.recievedRad",
                                        doseUnit + "_rate",
                                        number(raw.received, received, 1E-3, 3),
                                        rateColor(raw.received)),
                                row(
                                        "geiger.playerRad",
                                        doseUnit,
                                        number(raw.accumulated, accumulated, 1E-3, 3),
                                        doseColor(raw.accumulated))));
        if (!Double.isNaN(raw.activation))
            lines.add(
                    Component.translatable("geiger.playerAct")
                            .withStyle(ChatFormatting.YELLOW)
                            .append(Component.literal(" "))
                            .append(
                                    Component.translatable(
                                                    "desc.hbmspace.geiger.activation",
                                                    ((int) (raw.activation * 10D)) / 10D)
                                            .withStyle(rateColor(raw.environment))));
        lines.add(
                Component.translatable("geiger.playerRes")
                        .withStyle(ChatFormatting.YELLOW)
                        .append(Component.literal(" "))
                        .append(
                                Component.translatable(
                                                "leafia.geiger.value.resistance",
                                                number(raw.resistance, raw.resistance, 1E-6, 6),
                                                number(raw.coefficient, raw.coefficient, 1E-2, 2))
                                        .withStyle(resistanceColor)));
        return lines;
    }

    private static Component row(String label, String unit, String value, ChatFormatting color) {
        return Component.translatable(label)
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(" "))
                .append(
                        Component.translatable("leafia.geiger.value." + unit, value)
                                .withStyle(color));
    }

    private static String number(double raw, double converted, double minimum, int precision) {
        double absolute = Math.abs(raw);
        return String.format(
                Locale.ROOT,
                "%."
                        + precision
                        + (absolute >= 1E6 || absolute > 0 && absolute < minimum ? "e" : "f"),
                converted);
    }

    private static ChatFormatting rateColor(double value) {
        if (value == 0) return ChatFormatting.GREEN;
        if (value < 1) return ChatFormatting.YELLOW;
        if (value < 10) return ChatFormatting.GOLD;
        if (value < 100) return ChatFormatting.RED;
        if (value < 1000) return ChatFormatting.DARK_RED;
        return ChatFormatting.DARK_GRAY;
    }

    private static ChatFormatting doseColor(double value) {
        if (value < 200) return ChatFormatting.GREEN;
        if (value < 400) return ChatFormatting.YELLOW;
        if (value < 600) return ChatFormatting.GOLD;
        if (value < 800) return ChatFormatting.RED;
        if (value < 1000) return ChatFormatting.DARK_RED;
        return ChatFormatting.DARK_GRAY;
    }
}
