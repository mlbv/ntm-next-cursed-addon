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

import com.hbm.api.energymk2.EnergyItem;
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.inventory.container.SyncedData;
import com.hbm.inventory.slot.SlotFiltered;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.platform.Caps;
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.items.CursedItems;
import com.leafia.items.machine.FuzzyMenuLearning;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class AMSDriverMenu extends BlockEntityMenu<AMSDriverBlockEntity> {
    private final SyncedData data;

    public AMSDriverMenu(int id, Inventory inventory, AMSDriverBlockEntity entity) {
        super(CursedMenus.AMS_DRIVER.get(), id, entity, entity);
        data =
                inventory.player.level().isClientSide()
                        ? SyncedData.client(AMSDriverBlockEntity.class)
                        : SyncedData.of(entity);
        addSlot(SlotFiltered.gated(entity, 0, 44, 17));
        addSlot(new SlotFiltered(entity, 1, 44, 53, SlotFiltered.NONE));
        addSlot(SlotFiltered.gated(entity, 2, 80, 53));
        addSlot(SlotFiltered.gated(entity, 3, 116, 53));
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlots(data);
    }

    public long power() {
        return data.get("power");
    }

    public int heat() {
        return Math.toIntExact(data.get("heat"));
    }

    public int efficiency() {
        return Math.toIntExact(data.get("efficiency"));
    }

    public int warning() {
        return Math.toIntExact(data.get("warning"));
    }

    public int mode() {
        return Math.toIntExact(data.get("mode"));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                false,
                stack -> {
                    if (index < 4) return moveItemStackToFiltered(stack, 4, slots.size(), true);
                    if (stack.getItem() instanceof FluidIdentifierItem)
                        return moveItemStackToFiltered(stack, 0, 1, false);
                    if (EnergyItem.matches(stack))
                        return moveItemStackToFiltered(stack, 3, 4, false);
                    var item = stack.getItem();
                    if (item == CursedItems.AMS_MUZZLE.get()
                            || item == CursedItems.AMS_FOCUS_LIMITER.get()
                            || item == CursedItems.AMS_FOCUS_BOOSTER.get())
                        return moveItemStackToFiltered(stack, 2, 3, false);
                    return Caps.findFluidStore(stack) != null
                            && moveItemStackToFiltered(stack, 0, 1, false);
                });
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        return button == 0
                && stillValid(player)
                && FuzzyMenuLearning.ordinary(player, getCarried(), blockEntity().tank);
    }
}
