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

import com.hbm.inventory.container.NtmContainerMenu;
import com.hbm.inventory.slot.SlotFiltered;
import com.leafia.entity.logic.ElevatorCabinEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ElevatorCabinMenu extends NtmContainerMenu {
    private final Player viewer;
    private final @Nullable ElevatorCabinEntity owner;
    private final ContainerData data;

    public ElevatorCabinMenu(int id, Inventory inventory) {
        this(id, inventory, null, new SimpleContainer(8), new SimpleContainerData(2));
    }

    public ElevatorCabinMenu(int id, Inventory inventory, ElevatorCabinEntity cabin) {
        this(
                id,
                inventory,
                cabin,
                cabin,
                new ContainerData() {
                    @Override
                    public int get(int index) {
                        return index == 0 ? cabin.getId() & 0xFFFF : cabin.getId() >>> 16;
                    }

                    @Override
                    public void set(int index, int value) {}

                    @Override
                    public int getCount() {
                        return 2;
                    }
                });
    }

    private ElevatorCabinMenu(
            int id,
            Inventory inventory,
            @Nullable ElevatorCabinEntity owner,
            Container store,
            ContainerData data) {
        super(CursedMenus.ELEVATOR_CABIN.get(), id, store);
        this.viewer = inventory.player;
        this.owner = owner;
        this.data = data;
        addSlot(SlotFiltered.gated(store, 0, 30, 35));
        addSlot(SlotFiltered.gated(store, 1, 9, 56));
        addSlot(SlotFiltered.gated(store, 2, 9, 14));
        addSlot(SlotFiltered.gated(store, 3, 30, 14));
        addSlot(SlotFiltered.gated(store, 4, 9, 35));
        addSlot(SlotFiltered.gated(store, 5, 30, 56));
        addSlot(SlotFiltered.gated(store, 6, 51, 35));
        addSlot(SlotFiltered.gated(store, 7, 51, 56));
        addStandardInventorySlots(inventory, 8, 91);
        addDataSlots(data);
    }

    public int actorId() {
        return (data.get(0) & 0xFFFF) | (data.get(1) & 0xFFFF) << 16;
    }

    public @Nullable ElevatorCabinEntity cabin() {
        if (owner != null) return owner;
        return viewer.level().getEntity(actorId()) instanceof ElevatorCabinEntity cabin
                ? cabin
                : null;
    }

    @Override
    protected boolean usableBy(Player player) {
        return owner == null || owner.near(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveFilteredUnsorted(player, index, 8);
    }
}
