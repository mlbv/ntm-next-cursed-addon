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

package com.leafia.items.weapon;

import com.hbm.explosion.assembly.ChargeIngredients;
import com.hbm.explosion.assembly.ChargeYield;
import com.hbm.inventory.ItemStackContainer;
import com.hbm.items.weapon.MissileItem;
import com.leafia.inventory.container.CustomNukeMissileMenu;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public final class CustomNukeMissileItem extends MissileItem {

    public CustomNukeMissileItem(Properties properties) {
        super(properties, MissileFormFactor.MICRO, MissileTier.TIER0);
    }

    public static ChargeYield warhead(ItemStack missile) {
        NonNullList<ItemStack> hold =
                NonNullList.withSize(CustomNukeMissileMenu.SLOTS, ItemStack.EMPTY);
        missile.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(hold);
        return warhead(hold);
    }

    public static ChargeYield warhead(Iterable<ItemStack> hold) {
        return ChargeIngredients.evaluate(hold);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            player.openMenu(
                    new SimpleMenuProvider(
                            (id, inventory, opener) ->
                                    new CustomNukeMissileMenu(
                                            id,
                                            inventory,
                                            new ItemStackContainer(
                                                    opener, stack, CustomNukeMissileMenu.SLOTS)),
                            stack.getHoverName()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        adder.accept(
                Component.translatable(
                                "item.hbm.missile.tier." + tier.name().toLowerCase(Locale.ROOT))
                        .withStyle(ChatFormatting.ITALIC));
        adder.accept(
                Component.translatable("item.hbm.missile.desc.fuel")
                        .append(": ")
                        .append(fuel.getDisplay()));
        adder.accept(
                Component.literal("[")
                        .append(Component.translatable(getDescriptionId() + ".desc"))
                        .append("]")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
