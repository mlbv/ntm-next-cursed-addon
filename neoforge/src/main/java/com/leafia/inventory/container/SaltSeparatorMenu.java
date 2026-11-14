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
import com.hbm.items.machine.BlueprintsItem;
import com.hbm.items.machine.upgrade.MachineUpgradeItem;
import com.hbm.platform.Caps;
import com.leafia.blockentity.machine.lftr.SaltSeparatorBlockEntity;
import com.leafia.items.machine.FuzzyMenuLearning;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public final class SaltSeparatorMenu extends BlockEntityMenu<SaltSeparatorBlockEntity> {
    private final SyncedData data;

    public SaltSeparatorMenu(int id, Inventory inventory, SaltSeparatorBlockEntity entity) {
        super(CursedMenus.SALT_SEPARATOR.get(), id, entity, entity);
        data =
                inventory.player.level().isClientSide()
                        ? SyncedData.client(SaltSeparatorBlockEntity.class)
                        : SyncedData.of(entity);
        addSlot(SlotFiltered.gated(entity, 0, 152, 81));
        addSlot(SlotFiltered.gated(entity, 1, 35, 126));
        addSlot(SlotFiltered.gated(entity, 2, 152, 108));
        addSlot(SlotFiltered.gated(entity, 3, 152, 126));
        for (int i = 0; i < 2; i++) addSlot(SlotFiltered.gated(entity, 4 + i, 26 + i * 18, 54));
        for (int i = 0; i < 2; i++)
            addSlot(new SlotFiltered(entity, 6 + i, 26 + i * 18, 72, SlotFiltered.NONE));
        for (int i = 0; i < 3; i++) addSlot(SlotFiltered.gated(entity, 8 + i, 80 + i * 18, 54));
        for (int i = 0; i < 3; i++)
            addSlot(new SlotFiltered(entity, 11 + i, 80 + i * 18, 72, SlotFiltered.NONE));
        addStandardInventorySlots(inventory, 8, 174);
        addDataSlots(data);
    }

    public long power() {
        return data.get("power");
    }

    public long maxPower() {
        return data.get("maxPower");
    }

    private static boolean filled(ResourceHandler<FluidResource> storage) {
        for (int index = 0; index < storage.size(); index++)
            if (storage.getAmountAsLong(index) > 0) return true;
        return false;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!stillValid(player)) return false;
        var entity = blockEntity();
        return switch (button) {
            case 0 -> FuzzyMenuLearning.tagged(player, getCarried(), entity.salt);
            case 1 -> FuzzyMenuLearning.tagged(player, getCarried(), entity.bufferInput);
            case 2 -> FuzzyMenuLearning.tagged(player, getCarried(), entity.bufferOutput);
            case 3, 4 ->
                    FuzzyMenuLearning.ordinary(player, getCarried(), entity.inputTanks[button - 3]);
            case 5, 6, 7 ->
                    FuzzyMenuLearning.ordinary(
                            player, getCarried(), entity.outputTanks[button - 5]);
            case 8 -> FuzzyMenuLearning.ordinary(player, getCarried(), entity.concentrationInput);
            case 9 -> FuzzyMenuLearning.ordinary(player, getCarried(), entity.concentrationOutput);
            default -> false;
        };
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                false,
                stack -> {
                    if (index < 14) return moveItemStackToFiltered(stack, 14, slots.size(), true);
                    if (EnergyItem.matches(stack))
                        return moveItemStackToFiltered(stack, 0, 1, false);
                    if (stack.getItem() instanceof BlueprintsItem)
                        return moveItemStackToFiltered(stack, 1, 2, false);
                    if (MachineUpgradeItem.isUpgrade(stack))
                        return moveItemStackToFiltered(stack, 2, 4, false);
                    var fluid = Caps.findFluidStore(stack);
                    if (fluid == null) return false;
                    return filled(fluid)
                            ? moveItemStackToFiltered(stack, 4, 6, false)
                            : moveItemStackToFiltered(stack, 8, 11, false);
                });
    }
}
