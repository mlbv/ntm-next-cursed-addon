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
import com.leafia.blockentity.machine.RTGHeaterBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class RTGHeaterMenu extends BlockEntityMenu<RTGHeaterBlockEntity> {
    public RTGHeaterMenu(int id, Inventory inventory, RTGHeaterBlockEntity heater) {
        super(CursedMenus.HEATER_RT.get(), id, heater, heater);
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 5; column++)
                addSlot(
                        SlotFiltered.gated(
                                heater, row * 5 + column, 26 + 18 * column, 22 + 18 * row));
        addSlot(SlotFiltered.gated(heater, 15, 4, 40));
        addStandardInventorySlots(inventory, 8, 94);
    }

    @Override
    protected boolean usableBy(Player player) {
        return blockEntity().stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return quickMoveFilteredUnsorted(player, slot, 16);
    }
}
