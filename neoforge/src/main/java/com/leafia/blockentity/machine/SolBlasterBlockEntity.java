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

import com.hbm.blockentity.ChunkPublication;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.items.ModItems;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.SolBlasterBlock;
import com.leafia.inventory.container.SolBlasterMenu;
import com.leafia.inventory.recipes.SolBlasterRecipes;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class SolBlasterBlockEntity extends MachineBlockEntity
        implements MenuProvider, SyncUnitSchema {
    public static final int DOOR_DURATION = 50;
    private static final int[] SLOTS = {
        0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19
    };
    private int door, previousDoor, nextDoor, cooldown, viewers, poweredCells;
    private volatile int chargeMask;
    private volatile long doorFrames;

    public SolBlasterBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.SOL_BLASTER.get(), pos, state, 20);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    public static boolean lens(ItemStack stack) {
        return stack.is(ModItems.EARLY_EXPLOSIVE_LENSES.get())
                || stack.is(ModItems.EXPLOSIVE_LENSES.get());
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (!Platform.canFitInsideContainerItems(stack)) return false;
        return slot == 0 ? stack.is(ModItems.SOLINIUM_CORE.get()) : slot < 5 ? lens(stack) : true;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return canPlaceItem(slot, stack)
                && (slot < 5 || SolBlasterRecipes.INSTANCE.validAutomaticInput(stack));
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 5 && !SolBlasterRecipes.INSTANCE.validAutomaticInput(stack);
    }

    public boolean armed() {
        if (!getItem(0).is(ModItems.SOLINIUM_CORE.get())) return false;
        for (int slot = 1; slot <= 4; slot++) if (!lens(getItem(slot))) return false;
        return true;
    }

    @Override
    public int getComparatorPower() {
        int result = 0;
        for (int slot = 5; slot < 20; slot++)
            if (SolBlasterRecipes.INSTANCE.validAutomaticInput(getItem(slot))) result++;
        return result;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level instanceof ServerLevel server) {
            int mask = 0;
            for (int slot = 1; slot <= 4; slot++)
                if (lens(inventory.get(slot))) mask |= 1 << (slot - 1);
            chargeMask = mask;
            ((SolBlasterBlock) getBlockState().getBlock())
                    .updateComparatorOutput(server, worldPosition);
        }
    }

    public void startOpen(Player player) {
        if (!player.isSpectator() && !level.isClientSide()) viewers++;
    }

    public void stopOpen(Player player) {
        if (!player.isSpectator() && !level.isClientSide()) {
            if (viewers == 0) throw new IllegalStateException("Unbalanced Sol Blaster menu close");
            viewers--;
        }
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SolBlasterMenu(id, inventory, this);
    }

    private static int cellIndex(int x, int y, int z) {
        if (y >= 0 && y <= 2 && Math.abs(x) <= 1 && Math.abs(z) <= 1)
            return y * 9 + (x + 1) * 3 + z + 1;
        return x == 0 && z == 0 && (y == 3 || y == 4) ? y + 24 : -1;
    }

    public void refreshRedstone(BlockPos cell) {
        int index =
                cellIndex(
                        cell.getX() - worldPosition.getX(),
                        cell.getY() - worldPosition.getY(),
                        cell.getZ() - worldPosition.getZ());
        if (index < 0) return;
        boolean powered =
                ChunkPublication.signals((ServerLevel) level, worldPosition)
                        .hasNeighborSignal(cell);
        poweredCells = powered ? poweredCells | 1 << index : poweredCells & ~(1 << index);
    }

    public void refreshRedstone() {
        poweredCells = 0;
        for (int y = 0; y <= 2; y++)
            for (int x = -1; x <= 1; x++)
                for (int z = -1; z <= 1; z++) refreshRedstone(worldPosition.offset(x, y, z));
        refreshRedstone(worldPosition.above(3));
        refreshRedstone(worldPosition.above(4));
    }

    @Override
    public void tickServer() {
        ServerLevel server = (ServerLevel) level;
        int oldDoor = door, oldCooldown = cooldown;
        if (viewers == 0) {
            if (door > 0) {
                if (door == 20) SolBlasterEffects.close(server, worldPosition);
                if (--door == 0) SolBlasterEffects.closed(server, worldPosition);
            }
        } else {
            if (door == 0) SolBlasterEffects.open(server, worldPosition);
            door = Math.min(DOOR_DURATION, door + 1);
        }
        if (door > 0) cooldown = 15;
        else {
            if (cooldown == 0 && poweredCells != 0 && armed()) fire(server);
            cooldown = Math.max(0, cooldown - 1);
        }
        if (door != oldDoor) {
            markChanged();
            syncUnitsChanged(-1, 1L);
        }
        if (cooldown != oldCooldown) markChanged();
        networkPackNTTracking();
    }

    private void fire(ServerLevel server) {
        for (int slot = 0; slot < 5; slot++) setItem(slot, ItemStack.EMPTY);
        SolBlasterEffects.blast(server, worldPosition);
        for (int slot = 5; slot < 20; slot++)
            setItem(slot, SolBlasterProcesses.process(getItem(slot)));
    }

    @Override
    public void tickClient() {
        previousDoor = door;
        door = nextDoor;
        doorFrames = (previousDoor & 0xffffffffL) | ((long) door << 32);
    }

    public long doorFrames() {
        return doorFrames;
    }

    public int chargeMask() {
        return chargeMask;
    }

    public int door() {
        return door;
    }

    public int cooldown() {
        return cooldown;
    }

    public boolean powered() {
        return poweredCells != 0;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        door = input.getIntOr("door", 0);
        cooldown = input.getIntOr("cooldown", 0);
        if (door < 0 || door > DOOR_DURATION || cooldown < 0 || cooldown > 15)
            throw new IllegalStateException("Invalid saved Sol Blaster timeline");
        previousDoor = nextDoor = door;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("door", door);
        output.putInt("cooldown", cooldown);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 3L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 0) output.writeByte(door);
        else if (unit == 1)
            output.writeByte(
                    (lens(inventory.get(1)) ? 1 : 0)
                            | (lens(inventory.get(2)) ? 2 : 0)
                            | (lens(inventory.get(3)) ? 4 : 0)
                            | (lens(inventory.get(4)) ? 8 : 0));
        else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 0) nextDoor = input.readUnsignedByte();
        else if (unit == 1) chargeMask = input.readUnsignedByte();
        else super.readSyncUnit(unit, input);
    }

    static {
        com.hbm.packet.SyncInventory.slots(
                SolBlasterBlockEntity.class, new int[] {1, 2, 3, 4}, 2L, false, false);
    }
}
