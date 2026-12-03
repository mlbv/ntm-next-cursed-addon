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
import com.hbm.inventory.slot.SlotFiltered;
import com.leafia.blockentity.machine.CoolantHeatexBlockEntity;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.leafia.items.machine.FuzzyMenuLearning;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CoolantHeatexMenu extends BlockEntityMenu<CoolantHeatexBlockEntity> {
    public static final int LEARN_INPUT_A = 100,
            LEARN_OUTPUT_A = 101,
            LEARN_INPUT_B = 102,
            LEARN_OUTPUT_B = 103;

    public CoolantHeatexMenu(int id, Inventory inventory, CoolantHeatexBlockEntity entity) {
        super(CursedMenus.COOLANT_HEATEX.get(), id, entity, entity);
        addSlot(SlotFiltered.gated(entity, 0, 17, 72));
        addSlot(new SlotFiltered(entity, 1, 152, 72, EnergyItem::matches));
        addStandardInventorySlots(inventory, 8, 122);
    }

    public long power() {
        return blockEntity().power;
    }

    @Override
    protected boolean usableBy(Player player) {
        return blockEntity().stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveFilteredUnsorted(player, index, 2);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (player.isSpectator() || !stillValid(player)) return false;
        var entity = blockEntity();
        switch (button) {
            case 0 -> entity.toggleMode();
            case 1 -> entity.cycleCoolant();
            case LEARN_INPUT_A -> {
                return entity.ntmfMode
                        ? FuzzyMenuLearning.ordinary(player, getCarried(), entity.ntmfInputA)
                        : FuzzyIdentifierItem.learnFromMenu(
                                player,
                                getCarried(),
                                entity.ffInputA.contents().isEmpty()
                                        ? entity.inputFilter()
                                        : entity.ffInputA.contents().fluid());
            }
            case LEARN_OUTPUT_A -> {
                return entity.ntmfMode
                        ? FuzzyMenuLearning.ordinary(player, getCarried(), entity.ntmfOutputA)
                        : FuzzyIdentifierItem.learnFromMenu(
                                player,
                                getCarried(),
                                entity.ffOutputA.contents().isEmpty()
                                        ? entity.outputFilter()
                                        : entity.ffOutputA.contents().fluid());
            }
            case LEARN_INPUT_B -> {
                return FuzzyMenuLearning.ordinary(player, getCarried(), entity.ntmfInputB);
            }
            case LEARN_OUTPUT_B -> {
                return FuzzyMenuLearning.ordinary(player, getCarried(), entity.ntmfOutputB);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
