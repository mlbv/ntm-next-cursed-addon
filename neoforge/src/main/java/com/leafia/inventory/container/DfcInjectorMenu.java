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

import com.hbm.blockentity.machine.dfc.DfcInjectorBlockEntity;
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.inventory.slot.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class DfcInjectorMenu extends BlockEntityMenu<DfcInjectorBlockEntity> {
    public DfcInjectorMenu(int id, Inventory inventory, DfcInjectorBlockEntity injector) {
        super(CursedMenus.DFC_INJECTOR.get(), id, injector);
        checkContainerSize(injector, 4);
        addSlot(new SlotFiltered(injector, 0, 15, 16, stack -> injector.canPlaceItem(0, stack)));
        addSlot(
                new Slot(injector, 1, 15, 52) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }
                });
        addSlot(new SlotFiltered(injector, 2, 146, 17, stack -> injector.canPlaceItem(2, stack)));
        addSlot(
                new Slot(injector, 3, 146, 53) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }
                });
        addStandardInventorySlots(inventory, 8, 84);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                true,
                stack -> index < 4 && moveItemStackTo(stack, 4, slots.size(), true));
    }
}
