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
import com.hbm.inventory.container.SyncedData;
import com.hbm.inventory.material.Materials;
import com.hbm.inventory.slot.SlotFiltered;
import com.hbm.items.ModItems;
import com.leafia.blockentity.machine.SlopBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SlopMenu extends BlockEntityMenu<SlopBlockEntity> {
    private final SyncedData data;

    public SlopMenu(int id, Inventory inventory, SlopBlockEntity entity) {
        super(CursedMenus.SLOP_REACTOR.get(), id, entity, entity);
        data =
                inventory.player.level().isClientSide()
                        ? SyncedData.client(SlopBlockEntity.class)
                        : SyncedData.of(entity);
        addSlot(SlotFiltered.gated(entity, 0, 8, 17));
        addSlot(SlotFiltered.gated(entity, 1, 80, 53));
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlots(data);
    }

    public int fuel() {
        return Math.toIntExact(data.get("fuel"));
    }

    public int damage() {
        return Math.toIntExact(data.get("damage"));
    }

    public int partial() {
        return Math.toIntExact(data.get("partialConsumption"));
    }

    public int budget() {
        return Math.toIntExact(data.get("dynaMaxPartialConsumption"));
    }

    public long power() {
        return data.get("power");
    }

    public boolean on() {
        return data.get("on") != 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                false,
                stack -> {
                    if (index < 2) return moveItemStackToFiltered(stack, 2, slots.size(), true);
                    if (stack.is(ModItems.ingotOf(Materials.URANIUM)))
                        return moveItemStackToFiltered(stack, 0, 1, false);
                    if (stack.is(Items.SNOWBALL))
                        return moveItemStackToFiltered(stack, 1, 2, false);
                    return moveItemStackToFiltered(stack, 0, 2, false);
                });
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        return button == 0 && blockEntity().toggle(player);
    }
}
