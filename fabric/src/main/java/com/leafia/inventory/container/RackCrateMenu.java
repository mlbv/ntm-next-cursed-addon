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

import com.hbm.blockentity.machine.storage.CrateType;
import com.hbm.inventory.container.CrateMenu;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.storage.RackBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class RackCrateMenu extends CrateMenu {
    private final RackBlockEntity rack;
    private final int rackSlot;
    private final ItemStack target;

    public RackCrateMenu(
            int id,
            Inventory inventory,
            RackBlockEntity rack,
            int slot,
            CrateType type,
            Container contents) {
        super(CursedMenus.RACK_CRATE.get(), id, inventory, type, contents);
        this.rack = rack;
        rackSlot = slot;
        target = rack.crate(slot);
        if (!rack.getLevel().isClientSide()) rack.opened(this, inventory.player);
    }

    @Override
    public boolean stillValid(Player player) {
        return !rack.isRemoved()
                && player.level() == rack.getLevel()
                && ChunkUtil.blockEntityIfLoaded(player.level(), rack.getBlockPos()) == rack
                && (rack.getLevel().isClientSide()
                        ? !rack.displayStates().get(rackSlot).isAir()
                        : rack.crate(rackSlot) == target && !target.isEmpty())
                && player.distanceToSqr(Vec3.atCenterOf(rack.getBlockPos())) <= 64;
    }

    @Override
    public void removed(Player player) {
        try {
            super.removed(player);
        } finally {
            rack.closed(this);
        }
    }

    public int rackSlot() {
        return rackSlot;
    }
}
