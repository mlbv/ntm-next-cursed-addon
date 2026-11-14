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
import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class SolBlasterMenu extends BlockEntityMenu<SolBlasterBlockEntity> {
    public SolBlasterMenu(int id, Inventory inventory, SolBlasterBlockEntity entity) {
        super(CursedMenus.SOL_BLASTER.get(), id, entity);
        addSlot(SlotFiltered.gated(entity, 0, 23, 23));
        addSlot(SlotFiltered.gated(entity, 1, 8, 77));
        addSlot(SlotFiltered.gated(entity, 2, 26, 77));
        addSlot(SlotFiltered.gated(entity, 3, 8, 95));
        addSlot(SlotFiltered.gated(entity, 4, 26, 95));
        for (int x = 0; x < 5; x++)
            for (int y = 0; y < 3; y++)
                addSlot(SlotFiltered.gated(entity, 5 + x + y * 5, 80 + x * 18, 59 + y * 18));
        addStandardInventorySlots(inventory, 8, 145);
        entity.startOpen(inventory.player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        blockEntity().stopOpen(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveFilteredUnsorted(player, index, 20);
    }
}
