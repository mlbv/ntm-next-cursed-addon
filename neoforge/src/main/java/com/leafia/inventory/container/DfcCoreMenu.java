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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.inventory.slot.SlotFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class DfcCoreMenu extends BlockEntityMenu<DfcChamberBlockEntity> {
    public DfcCoreMenu(int id, Inventory inventory, DfcChamberBlockEntity core) {
        super(CursedMenus.DFC_CORE.get(), id, core);
        checkContainerSize(core, 3);
        addSlot(new SlotFiltered(core, 0, 80, 7, stack -> core.canPlaceItem(0, stack)));
        addSlot(new SlotFiltered(core, 1, 80, 39, stack -> core.canPlaceItem(1, stack)));
        addSlot(new SlotFiltered(core, 2, 80, 71, stack -> core.canPlaceItem(2, stack)));
        addStandardInventorySlots(inventory, 8, 122);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveUnsorted(player, index, 3);
    }
}
