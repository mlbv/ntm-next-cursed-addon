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

import com.leafia.blockentity.machine.elevator.ElevatorRadioData;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.ElevatorRadioItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ElevatorRadioMenu extends AbstractContainerMenu {
    private final @Nullable ItemStack boundStack;
    private final @Nullable InteractionHand boundHand;
    private final ContainerData data;

    public ElevatorRadioMenu(int id, Inventory inventory) {
        super(CursedMenus.ELEVATOR_RADIO.get(), id);
        boundStack = null;
        boundHand = null;
        var values = new SimpleContainerData(4);
        for (int index = 0; index < 4; index++) values.set(index, -1);
        data = values;
        addDataSlots(data);
    }

    public ElevatorRadioMenu(int id, Inventory inventory, InteractionHand hand) {
        super(CursedMenus.ELEVATOR_RADIO.get(), id);
        boundHand = hand;
        boundStack = inventory.player.getItemInHand(hand);
        data =
                new ContainerData() {
                    @Override
                    public int get(int index) {
                        if (index == 3) return hand == InteractionHand.OFF_HAND ? 1 : 0;
                        var radio =
                                boundStack.getOrDefault(
                                        CursedDataComponents.RADIO.get(), ElevatorRadioData.SILENT);
                        return radio.forDirection(index);
                    }

                    @Override
                    public void set(int index, int value) {}

                    @Override
                    public int getCount() {
                        return 4;
                    }
                };
        addDataSlots(data);
    }

    public boolean ready() {
        return data.get(3) >= 0;
    }

    public ElevatorRadioData selection() {
        return new ElevatorRadioData(data.get(0), data.get(1), data.get(2));
    }

    public void selection(Player player, ElevatorRadioData selection) {
        if (player.isSpectator() || !stillValid(player)) return;
        boundStack.set(CursedDataComponents.RADIO.get(), selection);
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return boundStack == null
                || player.getItemInHand(boundHand) == boundStack
                        && boundStack.getItem() instanceof ElevatorRadioItem;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
