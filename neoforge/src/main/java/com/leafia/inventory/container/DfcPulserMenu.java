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
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

public final class DfcPulserMenu extends BlockEntityMenu<CorePulserBlockEntity> {
    public int authentication = -1;
    public int authenticationSerial;
    private long authorizedUntil = Long.MIN_VALUE;

    public DfcPulserMenu(int id, Inventory inventory, CorePulserBlockEntity machine) {
        super(CursedMenus.DFC_PULSER.get(), id, machine);
        addStandardInventorySlots(inventory, 8, 88);
        addDataSlot(
                new DataSlot() {
                    @Override
                    public int get() {
                        return authentication;
                    }

                    @Override
                    public void set(int value) {
                        authentication = value;
                    }
                });
        addDataSlot(
                new DataSlot() {
                    @Override
                    public int get() {
                        return authenticationSerial;
                    }

                    @Override
                    public void set(int value) {
                        authenticationSerial = value;
                    }
                });
    }

    public boolean authenticate(Player player, String code, boolean initialize) {
        authenticationSerial = (authenticationSerial + 1) & 0x7FFF;
        boolean accepted = blockEntity().authorize(code, initialize);
        authentication = accepted ? 1 : 0;
        if (accepted) authorizedUntil = player.level().getGameTime() + 5;
        else authorizedUntil = Long.MIN_VALUE;
        return accepted;
    }

    public boolean authorized(Player player) {
        return stillValid(player) && player.level().getGameTime() <= authorizedUntil;
    }

    @Override
    public void removed(Player player) {
        authorizedUntil = Long.MIN_VALUE;
        super.removed(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
