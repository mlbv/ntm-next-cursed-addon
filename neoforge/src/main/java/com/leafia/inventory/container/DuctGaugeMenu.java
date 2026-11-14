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
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.network.DuctGaugeBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class DuctGaugeMenu extends BlockEntityMenu<DuctGaugeBlockEntity> {
    public DuctGaugeMenu(int id, Inventory inventory, DuctGaugeBlockEntity gauge) {
        super(CursedMenus.FLUID_DUCT_GAUGE.get(), id, gauge, null);
    }

    @Override
    public boolean stillValid(Player player) {
        var gauge = blockEntity();
        return !gauge.isRemoved()
                && gauge.getLevel() == player.level()
                && ChunkUtil.blockEntityIfLoaded(player.level(), gauge.getBlockPos()) == gauge
                && player.distanceToSqr(Vec3.atCenterOf(gauge.getBlockPos())) <= 64;
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {}

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
