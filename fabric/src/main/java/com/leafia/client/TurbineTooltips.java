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

import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

public final class TurbineTooltips {
    private TurbineTooltips() {}

    public static void append(Block block, Consumer<Component> output) {
        if (!(block instanceof TurbineComponentBlock component)) return;
        var part = component.part();
        output.accept(
                Component.translatable("gui.leafia.turbine.beta")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
        var traits =
                Component.literal("< ")
                        .append(Component.translatable("trait.leafia.machine.multiblock"))
                        .append(Component.literal(" >"))
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                                Component.literal(" -")
                                        .append(
                                                Component.translatable(
                                                        "trait.leafia.machine.modular"))
                                        .withStyle(ChatFormatting.GREEN));
        if (part.role() == TurbinePart.Role.CORE)
            traits.append(
                    Component.literal(" -")
                            .append(Component.translatable("trait.leafia.machine.core"))
                            .withStyle(ChatFormatting.RED));
        output.accept(traits);
        if (part.skin() == TurbinePart.Skin.GLASS)
            for (var row :
                    TooltipStyle.lines(Component.translatable("info.turbine._tooltip.glass")))
                output.accept(row);
        output.accept(
                Component.translatable(
                                "info.turbine.weight",
                                Component.translatable(
                                        "gui.leafia.turbine.weight_unit",
                                        "+" + Double.toString(part.weight())))
                        .withStyle(ChatFormatting.AQUA));
        if (part.role() == TurbinePart.Role.GENERATOR)
            output.accept(
                    Component.translatable("info.turbine._tooltip.power", 5D)
                            .withStyle(ChatFormatting.GOLD));
    }
}
