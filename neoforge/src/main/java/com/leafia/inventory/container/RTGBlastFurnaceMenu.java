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

import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.inventory.slot.SlotFiltered;
import com.hbm.inventory.slot.SlotRecipeOutput;
import com.hbm.items.machine.RTGPelletItem;
import com.leafia.blockentity.machine.RTGBlastFurnaceBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class RTGBlastFurnaceMenu extends BlockEntityMenu<RTGBlastFurnaceBlockEntity> {
    public RTGBlastFurnaceMenu(int id, Inventory inventory, RTGBlastFurnaceBlockEntity furnace) {
        super(CursedMenus.MACHINE_DIFURNACE_RTG.get(), id, furnace, furnace);
        addSlot(SlotFiltered.gated(furnace, 0, 80, 18));
        addSlot(SlotFiltered.gated(furnace, 1, 80, 54));
        addSlot(new SlotRecipeOutput(inventory.player, furnace, 2, 134, 36));
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 2; column++) {
                int slot = 3 + row * 2 + column;
                addSlot(
                        new SlotFiltered(
                                furnace,
                                slot,
                                22 + 18 * column,
                                18 + 18 * row,
                                stack ->
                                        stack.getItem() instanceof RTGPelletItem
                                                && furnace.canPlaceItem(slot, stack)));
            }
        addStandardInventorySlots(inventory, 8, 84);
        addSlot(SlotFiltered.gated(furnace, 9, 4, 36));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                index == 2,
                stack -> {
                    if (index < 9 || index == 45)
                        return moveItemStackToFiltered(stack, 9, 45, true);
                    return stack.getItem() instanceof RTGPelletItem
                            ? moveItemStackToFiltered(stack, 3, 9, false)
                            : moveItemStackToFiltered(stack, 0, 2, false);
                });
    }

    @Override
    protected boolean usableBy(Player player) {
        return blockEntity().stillValid(player);
    }
}
