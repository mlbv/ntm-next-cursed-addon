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

import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.ControlPanelBlock;
import com.leafia.blocks.machine.pwr.PWRComponentBlock;
import com.leafia.blocks.machine.pwr.PWRPassiveBlock;
import com.leafia.control.ControlProvider;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import org.jspecify.annotations.Nullable;

public final class CursedItemDiagnostics {
    private static final Map<Block, @Nullable ControlProvider> CONTROLLABLE =
            new IdentityHashMap<>();

    private CursedItemDiagnostics() {}

    public static synchronized boolean compatible(Block block) {
        if (!(block instanceof EntityBlock) || block instanceof ControlPanelBlock) return false;
        var candidate = CONTROLLABLE.get(block);
        if (candidate == null && !CONTROLLABLE.containsKey(block)) {
            var entity =
                    ((EntityBlock) block).newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
            candidate = entity instanceof ControlProvider controllable ? controllable : null;
            CONTROLLABLE.put(block, candidate);
        }
        return candidate != null && candidate.controlEndpointActive();
    }

    public static void append(ItemStack stack, TooltipFlag flags, Consumer<Component> output) {
        if (stack.getItem() instanceof BlockItem item) {
            var block = item.getBlock();
            if (block instanceof PWRComponentBlock || block instanceof PWRPassiveBlock)
                component(output, "pwr");
            else if (block == CursedBlocks.MSR_ELEMENT.get()
                    || block == CursedBlocks.MSR_PLUG.get()
                    || block == CursedBlocks.MSR_ARBITRARY.get()
                    || block == CursedBlocks.MSR_EJECTOR.get()) component(output, "lftr");
        }
        if (flags.isAdvanced()) {
            var tabs = CreativeTabDiagnostics.tabs(stack.getItem());
            if (!tabs.isEmpty()) {
                output.accept(
                        Component.translatable("tooltip.leafia.creative_tab_id")
                                .withStyle(ChatFormatting.GREEN));
                for (var tab : tabs)
                    output.accept(
                            Component.literal(" - " + tab).withStyle(ChatFormatting.DARK_GREEN));
            }
        }
        SeismicPresentation.tooltip(stack, output);
        if (stack.getItem() instanceof BlockItem item && compatible(item.getBlock()))
            output.accept(
                    Component.translatable("tooltip.leafia.ccp_compatible")
                            .withStyle(ChatFormatting.GREEN));
    }

    private static void component(Consumer<Component> output, String family) {
        output.accept(
                Component.literal("[")
                        .append(Component.translatable("trait.leafia.component." + family))
                        .append("]")
                        .withStyle(ChatFormatting.GRAY));
        output.accept(
                Component.literal("-::")
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                                Component.translatable("trait.leafia.component." + family + ".desc")
                                        .withStyle(ChatFormatting.WHITE)));
    }
}
