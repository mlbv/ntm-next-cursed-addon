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

package com.leafia.blockentity.machine.turbine;

import com.hbm.interfaces.LookOverlay;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.util.GameTime;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;

public final class TurbineLookOverlay {
    private TurbineLookOverlay() {}

    public static void build(
            TurbineComponentBlock block, Level level, BlockPos position, LookOverlay info) {
        info.title(block.getName(), 0xff55ff, 0x3f153f);
        var entity = level.getBlockEntity(position);
        TurbineCoreBlockEntity core;
        if (entity instanceof TurbineCoreBlockEntity controller) core = controller;
        else if (entity instanceof TurbineComponentBlockEntity component)
            core = component.controller();
        else return;
        if (core == null || !core.assembled())
            info.row(Component.translatable("info.turbine.assembly.unassembled"), blink());
        else {
            if (core.turbulence() > 20) {
                info.row(Component.translatable("info.turbine.turbulence.warning"), blink());
                if (core.surgeReason() || core.inverseReason() || core.stackReason()) {
                    info.row(
                            Component.translatable("info.turbine.turbulence.reasons")
                                    .withStyle(ChatFormatting.GOLD));
                    if (core.surgeReason()) reason(info, "surge");
                    if (core.inverseReason()) reason(info, "wrongblades");
                    if (core.stackReason()) reason(info, "toomanyblades");
                }
            }
            info.row(
                    Component.translatable(
                            "info.turbine.rps", String.format("%01.2f", core.rps())));
            info.row(
                    Component.literal("- ")
                            .append(
                                    Component.translatable(
                                            "info.turbine.overdrive",
                                            "+"
                                                    + TurbineRotorMath.overdriveBoost(
                                                            core.overdrive())))
                            .withStyle(ChatFormatting.GRAY));
            if (core.overdrive() > 0)
                info.row(
                        Component.literal("- ")
                                .append(Component.translatable("info.turbine.downgrade"))
                                .withStyle(ChatFormatting.GRAY));
            info.row(
                    Component.translatable(
                            "info.turbine.weight",
                            Component.translatable(
                                    "gui.leafia.turbine.weight_unit",
                                    String.format("%01.2f", core.weight()))));
            info.row(
                    Component.translatable(
                            "info.turbine.turbulence",
                            Component.translatable(
                                    "gui.leafia.turbine.percent",
                                    String.format("%01.2f", core.turbulence()))));
        }
        if (entity instanceof TurbineFluidPortBlockEntity port) {
            info.row(
                    Component.translatable(
                            "info.turbine.identifier",
                            port.identifier() == null
                                    ? Component.translatable("gui.leafia.turbine.no_identifier")
                                    : NTMFluidProperties.getDisplayName(port.identifier())));
            var stage = port.stageData();
            if (stage != null) {
                info.row(
                        Component.literal("-> ")
                                .withStyle(ChatFormatting.GREEN)
                                .append(
                                        Component.translatable(
                                                        "gui.leafia.turbine.buffer",
                                                        NTMFluidProperties.getDisplayName(
                                                                stage.input.getTankType()),
                                                        stage.input.getFill(),
                                                        stage.input.getMaxFill())
                                                .withStyle(ChatFormatting.WHITE)));
                info.row(
                        Component.literal("<- ")
                                .withStyle(ChatFormatting.RED)
                                .append(
                                        Component.translatable(
                                                        "gui.leafia.turbine.buffer",
                                                        NTMFluidProperties.getDisplayName(
                                                                stage.output.getTankType()),
                                                        stage.output.getFill(),
                                                        stage.output.getMaxFill())
                                                .withStyle(ChatFormatting.WHITE)));
            }
        }
        if (entity instanceof TurbineComponentBlockEntity && core != null)
            info.row(
                    Component.literal("-> ")
                            .withStyle(ChatFormatting.RED)
                            .append(power(core.generated()).withStyle(ChatFormatting.WHITE)));
    }

    private static int blink() {
        return GameTime.ticks() % 20 < 10 ? 0xff0000 : 0xffff00;
    }

    private static void reason(LookOverlay info, String suffix) {
        info.row(
                Component.literal("- ")
                        .append(Component.translatable("info.turbine.turbulence.reason." + suffix))
                        .withStyle(ChatFormatting.GOLD));
    }

    private static MutableComponent power(long amount) {
        double value = amount;
        int exponent = amount < 1000 ? 0 : (int) Math.floor(Math.log(value) / Math.log(1000));
        if (exponent == 0)
            return Component.translatable("gui.leafia.turbine.power", Double.toString(value), "");
        double rounded = Math.floor(value / Math.pow(1000, exponent) * 100 + .5D) / 100;
        String prefix =
                switch (exponent) {
                    case 1 -> "k";
                    case 2 -> "M";
                    case 3 -> "G";
                    case 4 -> "T";
                    case 5 -> "P";
                    case 6 -> "E";
                    default -> throw new IllegalStateException("Turbine power exceeds long range");
                };
        return Component.translatable("gui.leafia.turbine.power", Double.toString(rounded), prefix);
    }
}
