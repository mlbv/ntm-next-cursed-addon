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
import com.hbm.items.machine.upgrade.MachineUpgradeItem;
import com.hbm.platform.Caps;
import com.leafia.blockentity.machine.lftr.MixingVatBlockEntity;
import com.leafia.items.machine.FuzzyMenuLearning;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class MixingVatMenu extends BlockEntityMenu<MixingVatBlockEntity> {
    private static final int MACHINE_SLOTS = 13;
    private final SyncedData data;

    public MixingVatMenu(int id, Inventory inventory, MixingVatBlockEntity entity) {
        super(CursedMenus.MIXINGVAT.get(), id, entity, entity);
        data =
                inventory.player.level().isClientSide()
                        ? SyncedData.client(MixingVatBlockEntity.class)
                        : SyncedData.of(entity);
        addSlot(SlotFiltered.gated(entity, 0, 186, 55));
        addSlot(SlotFiltered.gated(entity, 1, 186, 86));
        addSlot(SlotFiltered.gated(entity, 2, 186, 104));
        addSlot(SlotFiltered.gated(entity, 13, 44, 17));
        addSlot(new SlotFiltered(entity, 14, 44, 53, SlotFiltered.NONE));
        for (int x = 0; x <= 2; x++)
            for (int y = 0; y <= 1; y++)
                addSlot(SlotFiltered.gated(entity, 15 + x + y * 3, 71 + x * 18, 17 + y * 18));
        addSlot(SlotFiltered.gated(entity, 21, 7, 17));
        addSlot(new SlotFiltered(entity, 22, 7, 53, SlotFiltered.NONE));
        addStandardInventorySlots(inventory, 8, 121);
        addDataSlots(data);
    }

    public long power() {
        return data.get("power");
    }

    public int progress() {
        return (int) data.get("progress");
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                false,
                stack -> {
                    if (index < MACHINE_SLOTS)
                        return moveItemStackToFiltered(stack, MACHINE_SLOTS, slots.size(), true);
                    if (stack.getItem() instanceof FluidIdentifierItem)
                        return moveItemStackToFiltered(stack, 11, 12, false);
                    if (EnergyItem.matches(stack))
                        return moveItemStackToFiltered(stack, 0, 1, false);
                    if (MachineUpgradeItem.isUpgrade(stack))
                        return moveItemStackToFiltered(stack, 1, 3, false);
                    if (MixingVatBlockEntity.fuel(stack) != null)
                        return moveItemStackToFiltered(stack, 5, 11, false);
                    if (Caps.findFluidStore(stack) != null)
                        return moveItemStackToFiltered(stack, 3, 4, false);
                    return false;
                });
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!stillValid(player)) return false;
        if (button == 0) {
            blockEntity().clearOutput();
            return true;
        }
        return switch (button) {
            case 1 -> FuzzyMenuLearning.tagged(player, getCarried(), blockEntity().input);
            case 2 -> FuzzyMenuLearning.tagged(player, getCarried(), blockEntity().output);
            default -> false;
        };
    }
}
