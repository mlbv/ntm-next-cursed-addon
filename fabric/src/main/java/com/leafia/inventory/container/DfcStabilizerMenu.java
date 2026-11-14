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

import com.hbm.blockentity.machine.dfc.DfcStabilizerBlockEntity;
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.inventory.slot.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class DfcStabilizerMenu extends BlockEntityMenu<DfcStabilizerBlockEntity> {
    public DfcStabilizerMenu(int id, Inventory inventory, DfcStabilizerBlockEntity machine) {
        super(CursedMenus.DFC_STABILIZER.get(), id, machine);
        addSlot(new SlotFiltered(machine, 0, 80, 17, stack -> machine.canPlaceItem(0, stack)));
        addStandardInventorySlots(inventory, 8, 84);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveUnsorted(player, index, 1);
    }
}
