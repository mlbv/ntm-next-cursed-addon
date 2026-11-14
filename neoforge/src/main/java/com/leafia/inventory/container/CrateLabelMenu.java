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

import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.storage.CrateLabels;
import net.minecraft.core.Direction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class CrateLabelMenu extends BlockEntityMenu<CrateBlockEntity> {
    public final Direction side;
    public final int sideIndex;
    private final SimpleContainer icon = new SimpleContainer(1);

    public CrateLabelMenu(int id, Inventory inventory, CrateBlockEntity crate, Direction side) {
        super(CursedMenus.CRATE_LABEL.get(), id, crate, null);
        if (!CrateLabels.supported(crate))
            throw new IllegalArgumentException("This crate has no labels");
        this.side = side;
        sideIndex = CrateLabels.sideIndex(side);
        icon.setItem(0, ((com.leafia.blockentity.machine.storage.CrateLabels) (crate)).labelIcon());
        addSlot(
                new Slot(icon, 0, 62, 35) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }

                    @Override
                    public boolean mayPickup(Player player) {
                        return false;
                    }
                });
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 103 + row * 18));
        for (int column = 0; column < 9; column++)
            addSlot(new Slot(inventory, column, 8 + column * 18, 161));
    }

    @Override
    public boolean stillValid(Player player) {
        CrateBlockEntity crate = blockEntity();
        return !crate.isRemoved()
                && crate.getLevel() == player.level()
                && ChunkUtil.blockEntityIfLoaded(player.level(), crate.getBlockPos()) == crate
                && player.distanceToSqr(Vec3.atCenterOf(crate.getBlockPos())) <= 64;
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        if (slot == 0) {
            if (input == ContainerInput.PICKUP && !player.isSpectator() && stillValid(player)) {
                ((com.leafia.blockentity.machine.storage.CrateLabels) (blockEntity()))
                        .labelIcon(getCarried());
                icon.setItem(
                        0,
                        ((com.leafia.blockentity.machine.storage.CrateLabels) (blockEntity()))
                                .labelIcon());
                broadcastChanges();
            }
            return;
        }
        super.clicked(slot, button, input, player);
    }

    @Override
    public void broadcastChanges() {
        icon.setItem(
                0,
                ((com.leafia.blockentity.machine.storage.CrateLabels) (blockEntity())).labelIcon());
        super.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
