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
import com.leafia.blockentity.machine.HPBoilerBlockEntity;
import com.leafia.items.machine.FuzzyMenuLearning;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class HPBoilerMenu extends BlockEntityMenu<HPBoilerBlockEntity> {
    public static final int LEARN_INPUT = 100, LEARN_OUTPUT = 101;

    public HPBoilerMenu(int id, Inventory inventory, HPBoilerBlockEntity boiler) {
        super(CursedMenus.HP_BOILER.get(), id, boiler, boiler);
        addSlot(SlotFiltered.gated(boiler, 0, 26, 17));
        addSlot(SlotFiltered.gated(boiler, 1, 26, 53));
        addSlot(SlotFiltered.gated(boiler, 2, 134, 17));
        addSlot(SlotFiltered.gated(boiler, 3, 134, 53));
        addSlot(SlotFiltered.gated(boiler, 4, 71, 53));
        addStandardInventorySlots(inventory, 8, 103);
    }

    @Override
    protected boolean usableBy(Player player) {
        return blockEntity().stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return quickMoveFilteredUnsorted(player, slot, 5);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (player.isSpectator() || !stillValid(player)) return false;
        return switch (button) {
            case LEARN_INPUT ->
                    FuzzyMenuLearning.ordinary(player, getCarried(), blockEntity().input);
            case LEARN_OUTPUT ->
                    FuzzyMenuLearning.ordinary(player, getCarried(), blockEntity().output);
            default -> false;
        };
    }
}
