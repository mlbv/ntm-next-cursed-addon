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

package com.leafia.inventory.container;

import com.hbm.explosion.assembly.ChargeYield;
import com.hbm.inventory.container.NtmContainerMenu;
import com.hbm.platform.Platform;
import com.leafia.items.weapon.CustomNukeMissileItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class CustomNukeMissileMenu extends NtmContainerMenu {
    public static final int SLOTS = 27;
    private static final int PLAYER_DROP = 56;

    public CustomNukeMissileMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SLOTS));
    }

    public CustomNukeMissileMenu(int containerId, Inventory playerInventory, Container hold) {
        super(CursedMenus.MISSILE_CUSTOMNUKE.get(), containerId, hold);
        checkContainerSize(hold, SLOTS);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(
                        new Slot(hold, col + row * 9, 8 + col * 18, 18 + row * 18) {
                            @Override
                            public boolean mayPlace(ItemStack stack) {
                                return Platform.canFitInsideContainerItems(stack);
                            }

                            @Override
                            public int getMaxStackSize() {
                                return 1;
                            }
                        });
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(
                        new Slot(
                                playerInventory,
                                col + row * 9 + 9,
                                8 + col * 18,
                                84 + row * 18 + PLAYER_DROP));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142 + PLAYER_DROP));
        }
    }

    public ChargeYield warhead() {
        List<ItemStack> hold = new ArrayList<>(SLOTS);
        for (int slot = 0; slot < SLOTS; slot++) hold.add(slots.get(slot).getItem());
        return CustomNukeMissileItem.warhead(hold);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                false,
                stack ->
                        index < SLOTS
                                ? moveItemStackTo(stack, SLOTS, slots.size(), true)
                                : moveItemStackTo(stack, 0, SLOTS, false));
    }
}
