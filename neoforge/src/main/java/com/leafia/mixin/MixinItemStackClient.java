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

package com.leafia.mixin;

import com.hbm.blocks.ModBlocks;
import com.leafia.client.CursedItemDiagnostics;
import com.leafia.client.DfcMachineTooltips;
import com.leafia.client.TurbineTooltips;
import com.leafia.client.render.CursedMachineTooltips;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class MixinItemStackClient {
    @Inject(
            method = "addDetailsToTooltip",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"))
    private void leafia$authoredGlobalTraits(
            Item.TooltipContext context,
            TooltipDisplay display,
            Player player,
            TooltipFlag flags,
            Consumer<Component> out,
            CallbackInfo callback) {
        CursedMachineTooltips.append(((ItemStack) (Object) this).getItem(), out);
    }

    @Inject(
            method = "addDetailsToTooltip",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
                            shift = At.Shift.AFTER))
    private void leafia$traits(
            Item.TooltipContext context,
            TooltipDisplay display,
            Player player,
            TooltipFlag flags,
            Consumer<Component> out,
            CallbackInfo callback) {
        if (((ItemStack) (Object) this).getItem() instanceof BlockItem item)
            DfcMachineTooltips.append(item.getBlock(), out);
    }

    @Inject(
            method = "addDetailsToTooltip",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
                            shift = At.Shift.AFTER))
    private void leafia$turbineTraits(
            Item.TooltipContext context,
            TooltipDisplay display,
            Player player,
            TooltipFlag flags,
            Consumer<Component> output,
            CallbackInfo callback) {
        if (((ItemStack) (Object) this).getItem() instanceof BlockItem block)
            TurbineTooltips.append(block.getBlock(), output);
    }

    @Inject(
            method = "addDetailsToTooltip",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"))
    private void leafia$waterWarning(
            Item.TooltipContext context,
            TooltipDisplay display,
            Player player,
            TooltipFlag flags,
            Consumer<Component> output,
            CallbackInfo callback) {
        if (((ItemStack) (Object) this).is(ModBlocks.MACHINE_ARC_WELDER.get().asItem()))
            output.accept(
                    Component.translatable("tile.machine_arc_welder.warn")
                            .withStyle(ChatFormatting.RED));
    }

    @Inject(
            method = "addDetailsToTooltip",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
                            shift = At.Shift.AFTER))
    private void leafia$sourceDiagnostics(
            Item.TooltipContext context,
            TooltipDisplay display,
            Player player,
            TooltipFlag flags,
            Consumer<Component> output,
            CallbackInfo callback) {
        CursedItemDiagnostics.append((ItemStack) (Object) this, flags, output);
    }
}
