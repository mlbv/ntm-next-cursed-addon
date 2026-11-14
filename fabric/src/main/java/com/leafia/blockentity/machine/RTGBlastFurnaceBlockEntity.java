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

package com.leafia.blockentity.machine;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.items.machine.RtgFuelHandler;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.hbm.util.TickPhase;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.RTGBlastFurnaceBlock;
import com.leafia.inventory.container.RTGBlastFurnaceMenu;
import com.leafia.inventory.recipes.RTGBlastFurnaceRecipes;
import com.leafia.items.machine.LeafiaFuelItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class RTGBlastFurnaceBlockEntity extends MachineBlockEntity
        implements MenuProvider, SyncUnitSchema {
    public static final int WORK = 2400, MAX_RTG_POWER = 6000;
    private static final int[] INPUT = {0, 1}, OUTPUT = {2}, PELLETS = {3, 4, 5, 6, 7, 8};
    public int progress, rtgPower;

    public RTGBlastFurnaceBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.MACHINE_DIFURNACE_RTG.get(), position, state, 10);
    }

    @Override
    public void tickServer() {
        int oldProgress = progress, oldPower = rtgPower;
        hbm$syncSet$RTGBlastFurnaceBlockEntity$rtgPower(
                Math.min(RtgFuelHandler.current().tickPellets(this, PELLETS), MAX_RTG_POWER));
        var stack = getItem(9);
        if (stack.getItem() instanceof LeafiaFuelItem rod) {
            var data = LeafiaFuelItem.data(stack);
            if (data.nuclear()) {
                RTGHeaterFailures.removeAndDetonate(this, rod.definition, true);
                return;
            }
            if (data.spillage() > 100) {
                RTGHeaterFailures.removeAndDetonate(this, RTGHeaterFailures.select(this), false);
                return;
            }
            var before = stack.copy();
            if (canProcess()) {
                hbm$syncSet$RTGBlastFurnaceBlockEntity$rtgPower(
                        (int)
                                (rtgPower
                                        + ((int)
                                                Math.floor(
                                                        Math.pow(data.heat() / 250, .54) * 15))));
                rod.heat(stack, rod.flux(stack) * 2, 0, 0, 0, 0, 1);
                var replacement = rod.decayProduct(stack);
                if (!replacement.isEmpty()) setItem(9, replacement);
                else if (!ItemStack.matches(before, stack)) setItem(9, stack);
            } else {
                rod.heat(stack, 0, 0, 0, 0, 0, 1);
                if (!ItemStack.matches(before, stack)) setItem(9, stack);
            }
        }
        if (rtgPower > 0 && canProcess()) {
            hbm$syncSet$RTGBlastFurnaceBlockEntity$progress((int) (progress + (rtgPower)));
            if (progress >= WORK) {
                process();
                hbm$syncSet$RTGBlastFurnaceBlockEntity$progress(0);
            }
        } else hbm$syncSet$RTGBlastFurnaceBlockEntity$progress(0);
        boolean lit = progress > 0 || canProcess() && rtgPower > 0;
        if (getBlockState().getValue(RTGBlastFurnaceBlock.LIT) != lit)
            level.setBlock(
                    worldPosition,
                    getBlockState().setValue(RTGBlastFurnaceBlock.LIT, lit),
                    Block.UPDATE_CLIENTS);
        if (progress != oldProgress || rtgPower != oldPower) markChanged();
        if (TickPhase.every(this, 10)) networkPackNTTracking();
    }

    public boolean canProcess() {
        if (getItem(0).isEmpty() || getItem(1).isEmpty()) return false;
        if (!(getItem(9).getItem() instanceof LeafiaFuelItem) && rtgPower <= 0) return false;
        var recipe = RTGBlastFurnaceRecipes.INSTANCE.find(getItem(0), getItem(1));
        if (recipe == null || !recipe.hasAmounts(getItem(0), getItem(1))) return false;
        var result = recipe.result();
        var output = getItem(2);
        return (output.isEmpty() || ItemStack.isSameItemSameComponents(output, result))
                && output.getCount() + result.getCount() <= getMaxStackSize(result);
    }

    private void process() {
        var recipe = RTGBlastFurnaceRecipes.INSTANCE.find(getItem(0), getItem(1));
        int first = recipe.cost0(getItem(0), getItem(1)),
                second = recipe.cost1(getItem(0), getItem(1));
        var result = recipe.result().copy();
        result.grow(getItem(2).getCount());
        setItem(2, result);
        removeItem(0, first);
        removeItem(1, second);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? OUTPUT : side == Direction.UP ? INPUT : PELLETS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 10 && slot != 2 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return canPlaceItem(slot, stack) && (slot > 1 || !getItem(1 - slot).is(stack.getItem()));
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == 2;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !Platform.canFitInsideContainerItems(stack))
            throw new IllegalArgumentException("Nested container in RTG blast furnace");
        stack.limitSize(getMaxStackSize(stack));
        var previous = getItem(slot);
        if (previous == stack || !ItemStack.matches(previous, stack)) super.setItem(slot, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.diFurnaceRTG");
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new RTGBlastFurnaceMenu(id, inventory, this);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 0) {
            output.writeInt(progress);
            output.writeInt(rtgPower);
        } else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 0) {
            hbm$syncSet$RTGBlastFurnaceBlockEntity$progress(input.readInt());
            hbm$syncSet$RTGBlastFurnaceBlockEntity$rtgPower(input.readInt());
        } else super.readSyncUnit(unit, input);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        hbm$syncSet$RTGBlastFurnaceBlockEntity$progress(input.getIntOr("progress", 0));
        hbm$syncSet$RTGBlastFurnaceBlockEntity$rtgPower(input.getIntOr("rtgPower", 0));
        for (int slot = 0; slot < getContainerSize(); slot++)
            if (!getItem(slot).isEmpty() && !Platform.canFitInsideContainerItems(getItem(slot)))
                throw new IllegalArgumentException("Nested container in saved RTG blast furnace");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        output.putInt("rtgPower", rtgPower);
    }

    public final void hbm$syncSet$RTGBlastFurnaceBlockEntity$progress(int next) {
        if (this.progress != next) {
            this.progress = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }

    public final void hbm$syncSet$RTGBlastFurnaceBlockEntity$rtgPower(int next) {
        if (this.rtgPower != next) {
            this.rtgPower = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }
}
