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

package com.leafia.blocks.generic;

import com.hbm.items.CreativeContents;
import com.hbm.registration.RegistryHandle;
import com.hbm.util.TooltipStyle;
import com.leafia.blocks.CursedBlocks;
import com.leafia.sound.CursedSounds;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public final class ReactorDoorContent {
    public static final RegistryHandle<SoundEvent> OPEN = CursedSounds.OPEN,
            CLOSE = CursedSounds.CLOSE;

    private ReactorDoorContent() {}

    public static void register() {
        CreativeContents.insertAfter(
                CreativeContents.Tab.MACHINES,
                Identifier.parse("leafia:regex_filter"),
                () -> new ItemStack(CursedBlocks.REACTOR_DOOR.get()));
    }

    public static final class Item extends BlockItem {
        public Item(Block block, Properties properties) {
            super(block, properties);
        }

        @Override
        public void appendHoverText(
                ItemStack stack,
                TooltipContext context,
                TooltipDisplay display,
                Consumer<Component> output,
                TooltipFlag flag) {
            super.appendHoverText(stack, context, display, output, flag);
            for (var line :
                    TooltipStyle.lines(Component.translatable("block.leafia.reactor_door.paint")))
                output.accept(line);
        }
    }
}
