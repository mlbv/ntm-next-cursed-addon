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
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.items.machine.FuzzyMenuLearning;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class APRMainMenu extends BlockEntityMenu<APRCoreBlockEntity> {
    public static final int PREVIOUS = 0, NEXT = 1, EXPORT = 2;

    public APRMainMenu(int id, Inventory inventory, APRCoreBlockEntity core) {
        super(CursedMenus.APR_MAIN.get(), id, core, core);
        addSlot(SlotFiltered.gated(core, 0, 117, 96));
        addSlot(new SlotFiltered(core, 1, 135, 96, SlotFiltered.NONE));
        addSlot(SlotFiltered.gated(core, 2, 84, 25));
        addSlot(new SlotFiltered(core, 3, 84, 61, SlotFiltered.NONE));
        addSlot(SlotFiltered.gated(core, 4, 8, 25));
        addSlot(new SlotFiltered(core, 5, 8, 61, SlotFiltered.NONE));
        addStandardInventorySlots(inventory, 25, 138);
    }

    @Override
    public boolean stillValid(Player player) {
        var core = blockEntity();
        return !core.isRemoved()
                && core.getLevel() == player.level()
                && ChunkUtil.blockEntityIfLoaded(player.level(), core.getBlockPos()) == core
                && player.distanceToSqr(Vec3.atCenterOf(core.getBlockPos())) <= 64;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveFilteredUnsorted(player, index, 6);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (player.isSpectator() || !stillValid(player)) return false;
        var core = blockEntity();
        return switch (button) {
            case PREVIOUS -> {
                if (core.page() <= 0) yield false;
                core.page(core.page() - 1);
                yield true;
            }
            case NEXT -> {
                if (core.page() >= core.chamberCount() - 1) yield false;
                core.page(core.page() + 1);
                yield true;
            }
            case EXPORT -> core.exportParticles(player) > 0;
            case 3 -> FuzzyMenuLearning.ordinary(player, getCarried(), core.coolant);
            case 4 -> FuzzyMenuLearning.ordinary(player, getCarried(), core.coldCoolant);
            case 5 ->
                    core.chamberCount() > 0
                            && FuzzyMenuLearning.ordinary(
                                    player, getCarried(), core.chamberInput(core.page()));
            case 6 ->
                    core.chamberCount() > 0
                            && FuzzyMenuLearning.ordinary(
                                    player, getCarried(), core.chamberOutput(core.page()));
            default -> false;
        };
    }
}
