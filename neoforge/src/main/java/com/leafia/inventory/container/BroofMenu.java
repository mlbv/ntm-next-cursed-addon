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
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.storage.BroofBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class BroofMenu extends BlockEntityMenu<BroofBlockEntity> {
    public BroofMenu(int id, Inventory inventory, BroofBlockEntity broof) {
        super(CursedMenus.BROOF.get(), id, broof, broof);
        for (int row = 0; row < 6; row++)
            for (int column = 0; column < 9; column++)
                addSlot(
                        SlotFiltered.gated(
                                broof, row * 9 + column, 8 + column * 18, 18 + row * 18));
        addStandardInventorySlots(inventory, 8, 140);
    }

    @Override
    public boolean stillValid(Player player) {
        var broof = blockEntity();
        return !broof.isRemoved()
                && broof.getLevel() == player.level()
                && ChunkUtil.blockEntityIfLoaded(player.level(), broof.getBlockPos()) == broof
                && player.distanceToSqr(Vec3.atCenterOf(broof.getBlockPos())) <= 64;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return quickMoveFilteredUnsorted(player, slot, 54);
    }
}
