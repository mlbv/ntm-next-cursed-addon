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

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.CoreComponentBlock;
import com.hbm.blocks.machine.CoreCoreBlock;
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.dfc.DfcMachineBlock;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

public final class DfcMachineTooltips {
    private DfcMachineTooltips() {}

    public static void append(Block block, Consumer<Component> out) {
        if (!DfcRuntimeData.enabled()
                || !(block instanceof CoreCoreBlock
                        || block instanceof CoreComponentBlock
                        || block instanceof DfcMachineBlock)) return;
        var row =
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
        if (block instanceof CoreCoreBlock)
            row.append(
                    Component.literal(" -")
                            .append(Component.translatable("trait.leafia.machine.core"))
                            .withStyle(ChatFormatting.RED));
        out.accept(row);
        if (block == ModBlocks.DFC_RECEIVER.get() || block == CursedBlocks.DFC_REINFORCED.get())
            out.accept(
                    Component.literal("< ")
                            .append(Component.translatable("trait.leafia.machine.power"))
                            .append(Component.literal(" >"))
                            .withStyle(ChatFormatting.AQUA));
        else if (block == CursedBlocks.DFC_EXCHANGER.get())
            out.accept(
                    Component.literal("< ")
                            .append(Component.translatable("trait.leafia.machine.steam"))
                            .append(Component.literal(" >"))
                            .withStyle(ChatFormatting.GOLD));
        else if (block == ModBlocks.DFC_STABILIZER.get())
            for (var line : TooltipStyle.lines(Component.translatable("tile.dfc_stabilizer.desc")))
                out.accept(line);
    }
}
