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

import com.hbm.blockentity.machine.ReactorZirnoxBlockEntity;
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.inventory.slot.SlotFiltered;
import com.leafia.blockentity.machine.ZirnoxFuelLayout;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CursedZirnoxMenu extends BlockEntityMenu<ReactorZirnoxBlockEntity> {
    private boolean valve;

    public CursedZirnoxMenu(int id, Inventory inventory, ReactorZirnoxBlockEntity owner) {
        super(CursedMenus.ZIRNOX.get(), id, owner, owner);
        for (int slot = 0; slot < 24; slot++) {
            int fuelSlot = slot;
            addSlot(
                    new SlotFiltered(
                            owner,
                            slot,
                            ZirnoxFuelLayout.slotX(slot),
                            ZirnoxFuelLayout.slotY(slot),
                            stack -> owner.canPlaceItem(fuelSlot, stack)));
        }
        addSlot(
                new SlotFiltered(
                        owner,
                        24,
                        6,
                        81,
                        stack -> owner.carbonDioxide.containerContent(stack) > 0));
        addSlot(new SlotFiltered(owner, 25, 6, 99, SlotFiltered.NONE));
        addSlot(
                new SlotFiltered(
                        owner, 26, 193, 81, stack -> owner.water.containerContent(stack) > 0));
        addSlot(new SlotFiltered(owner, 27, 193, 99, SlotFiltered.NONE));
        addStandardInventorySlots(inventory, 27, 161);
    }

    public void valve(boolean open) {
        ((com.leafia.blockentity.machine.CursedZirnox) (blockEntity())).cursed$valveOpen(open);
        valve = open;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (valve) valve(false);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                false,
                stack ->
                        index < 28
                                ? moveItemStackTo(stack, 28, slots.size(), true)
                                : moveItemStackTo(stack, 0, 28, false));
    }
}
