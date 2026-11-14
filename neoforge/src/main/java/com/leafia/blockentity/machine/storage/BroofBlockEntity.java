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

package com.leafia.blockentity.machine.storage;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.CursedBlocks;
import com.leafia.inventory.container.BroofMenu;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;

public final class BroofBlockEntity extends MachineBlockEntity implements MenuProvider {
    private static final int[] SLOTS = IntStream.range(0, 54).toArray();

    public BroofBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.BROOF.get(), position, state, 54);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 54 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 0 && slot < 54;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !Platform.canFitInsideContainerItems(stack))
            throw new IllegalArgumentException("Nested container in Broof storage");
        stack.limitSize(getMaxStackSize(stack));
        var previous = getItem(slot);
        if (previous == stack || !ItemStack.matches(previous, stack)) super.setItem(slot, stack);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int slot = 0; slot < 54; slot++)
            if (!getItem(slot).isEmpty() && !Platform.canFitInsideContainerItems(getItem(slot)))
                throw new IllegalArgumentException(
                        "Nested container in saved Broof storage slot " + slot);
    }

    @Override
    public Component getDisplayName() {
        return CursedBlocks.BROOF.get().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new BroofMenu(id, inventory, this);
    }
}
