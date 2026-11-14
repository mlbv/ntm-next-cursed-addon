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
import com.hbm.inventory.slot.SlotFiltered;
import com.hbm.items.ModItems;
import com.hbm.items.machine.CatalystItem;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.items.special.AMSCoreItem;
import com.hbm.platform.Caps;
import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.items.machine.FuzzyMenuLearning;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class AMSBaseMenu extends BlockEntityMenu<AMSBaseBlockEntity> {
    private final SyncedData data;

    public AMSBaseMenu(int id, Inventory inventory, AMSBaseBlockEntity entity) {
        super(CursedMenus.AMS_BASE.get(), id, entity, entity);
        data =
                inventory.player.level().isClientSide()
                        ? SyncedData.client(AMSBaseBlockEntity.class)
                        : SyncedData.of(entity);
        addSlot(SlotFiltered.gated(entity, 0, 8, 18));
        addSlot(new SlotFiltered(entity, 1, 8, 54, SlotFiltered.NONE));
        addSlot(SlotFiltered.gated(entity, 2, 152, 18));
        addSlot(new SlotFiltered(entity, 3, 152, 54, SlotFiltered.NONE));
        addSlot(SlotFiltered.gated(entity, 4, 8, 72));
        addSlot(new SlotFiltered(entity, 5, 8, 108, SlotFiltered.NONE));
        addSlot(SlotFiltered.gated(entity, 6, 152, 72));
        addSlot(new SlotFiltered(entity, 7, 152, 108, SlotFiltered.NONE));
        addSlot(SlotFiltered.gated(entity, 8, 80, 45));
        addSlot(SlotFiltered.gated(entity, 9, 62, 63));
        addSlot(SlotFiltered.gated(entity, 10, 98, 63));
        addSlot(SlotFiltered.gated(entity, 11, 80, 81));
        addSlot(SlotFiltered.gated(entity, 12, 80, 63));
        for (int slot = 13; slot < 16; slot++)
            addSlot(SlotFiltered.gated(entity, slot, 62 + (slot - 13) * 18, 108));
        addStandardInventorySlots(inventory, 8, 140);
        addDataSlots(data);
    }

    public long power() {
        return data.get("power");
    }

    public int heat() {
        return Math.toIntExact(data.get("heat"));
    }

    public int field() {
        return Math.toIntExact(data.get("field"));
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
                    if (index < 16) return moveItemStackToFiltered(stack, 16, slots.size(), true);
                    if (stack.getItem() instanceof FluidIdentifierItem)
                        return moveToTankInputs(stack);
                    if (stack.getItem() instanceof CatalystItem)
                        return moveItemStackToFiltered(stack, 8, 12, false);
                    if (stack.getItem() instanceof AMSCoreItem)
                        return moveItemStackToFiltered(stack, 12, 13, false);
                    if (stack.getItem() == ModItems.SAT_CHIP.get())
                        return moveItemStackToFiltered(stack, 13, 16, false);
                    if (Caps.findFluidStore(stack) != null) return moveToTankInputs(stack);
                    return false;
                });
    }

    private boolean moveToTankInputs(ItemStack stack) {
        for (int slot = 0; slot < 8; slot += 2) {
            if (moveItemStackToFiltered(stack, slot, slot + 1, false)) return true;
        }
        return false;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        return button >= 0
                && button < 4
                && stillValid(player)
                && FuzzyMenuLearning.ordinary(player, getCarried(), blockEntity().tanks[button]);
    }
}
