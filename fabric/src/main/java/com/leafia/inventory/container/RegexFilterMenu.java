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
import com.leafia.blockentity.machine.RegexFilterBlockEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class RegexFilterMenu extends BlockEntityMenu<RegexFilterBlockEntity> {
    private final DataSlot status = DataSlot.standalone(), response = DataSlot.standalone();
    public boolean editing;

    public RegexFilterMenu(int id, Inventory inventory, RegexFilterBlockEntity owner) {
        super(CursedMenus.REGEX_FILTER.get(), id, owner);
        addSlot(slot(owner, 0, 8, 35));
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                addSlot(slot(inventory, 9 + 9 * row + column, 8 + 18 * column, 103 + 18 * row));
        for (int column = 0; column < 9; column++)
            addSlot(slot(inventory, column, 8 + 18 * column, 161));
        addDataSlot(status);
        addDataSlot(response);
        if (inventory.player instanceof ServerPlayer player) owner.syncTo(player);
    }

    private Slot slot(Container container, int index, int x, int y) {
        return new Slot(container, index, x, y) {
            @Override
            public boolean isActive() {
                return !editing;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return container != blockEntity() || blockEntity().canPlaceItem(0, stack);
            }
        };
    }

    public int response() {
        return response.get();
    }

    public RegexFilterBlockEntity.Refusal responseRefusal() {
        return RegexFilterBlockEntity.Refusal.values()[status.get()];
    }

    public RegexFilterBlockEntity.Refusal refusal() {
        return status.get() == 0
                ? blockEntity().evaluationRefusal()
                : RegexFilterBlockEntity.Refusal.values()[status.get()];
    }

    public void respond(RegexFilterBlockEntity.Refusal refusal) {
        status.set(refusal.ordinal());
        response.set((response.get() + 1) & 65535);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveFilteredUnsorted(player, index, 1);
    }
}
