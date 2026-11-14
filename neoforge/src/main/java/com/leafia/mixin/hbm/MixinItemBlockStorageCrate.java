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

package com.leafia.mixin.hbm;

import com.hbm.blockentity.machine.storage.CrateType;
import com.hbm.blocks.machine.storage.CrateBlock;
import com.hbm.items.block.StorageCrateBlockItem;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = StorageCrateBlockItem.class, remap = false)
public abstract class MixinItemBlockStorageCrate {
    @Inject(method = "appendHoverText", at = @At("HEAD"))
    private void leafia$labelHint(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> output,
            TooltipFlag flag,
            CallbackInfo callback) {
        var type = ((CrateBlock) ((StorageCrateBlockItem) (Object) this).getBlock()).crateType();
        if (type == CrateType.SAFE) return;
        if (type == CrateType.TUNGSTEN)
            output.accept(
                    Component.translatable("tile.crate_tungsten.desc")
                            .withStyle(ChatFormatting.RED));
        output.accept(Component.translatable("desc.leafia.crate_labelling"));
    }
}
