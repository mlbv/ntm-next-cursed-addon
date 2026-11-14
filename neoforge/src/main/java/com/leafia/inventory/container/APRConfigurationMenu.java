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
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class APRConfigurationMenu extends BlockEntityMenu<APRCoreBlockEntity> {
    private final ContainerData data;

    public APRConfigurationMenu(int id, Inventory inventory, APRCoreBlockEntity core) {
        super(CursedMenus.APR_CONFIGURATION.get(), id, core, null);
        if (inventory.player.level().isClientSide()) data = new SimpleContainerData(9);
        else {
            int[] snapshot = new int[9];
            snapshot[0] = core.chamberCount();
            for (int index = 0; index < core.chamberCount(); index++)
                snapshot[index + 1] = core.radius(index);
            snapshot[8] = 1;
            data =
                    new ContainerData() {
                        @Override
                        public int get(int index) {
                            return snapshot[index];
                        }

                        @Override
                        public void set(int index, int value) {
                            throw new UnsupportedOperationException();
                        }

                        @Override
                        public int getCount() {
                            return 9;
                        }
                    };
        }
        addDataSlots(data);
    }

    public boolean ready() {
        return data.get(8) == 1;
    }

    public int count() {
        return data.get(0);
    }

    public int radius(int index) {
        return data.get(index + 1);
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
        return ItemStack.EMPTY;
    }
}
