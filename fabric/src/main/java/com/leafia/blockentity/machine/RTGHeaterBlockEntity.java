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

import com.hbm.api.tile.HeatHandler;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.capability.ContractLink;
import com.hbm.capability.NtmContracts;
import com.hbm.items.machine.RTGPelletItem;
import com.hbm.items.machine.RtgFuelHandler;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.RTGHeaterMenu;
import com.leafia.items.machine.LeafiaFuelItem;
import io.netty.buffer.ByteBuf;
import java.util.Map;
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
import net.minecraft.world.level.storage.ValueOutput;

public final class RTGHeaterBlockEntity extends MachineBlockEntity
        implements HeatHandler, MenuProvider, BlockEntityControllable, SyncUnitSchema {
    public static final int MAX_HEAT = 750000;
    private static final int[] SLOTS = IntStream.range(0, 16).toArray();
    public int heatEnergy, heatGeneration;
    private final ContractLink<HeatHandler> heatBelow =
            new ContractLink<>(NtmContracts.HEAT_SOURCE);

    public RTGHeaterBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.HEATER_RT.get(), position, state, 16);
    }

    @Override
    public void tickServer() {
        int previous = heatEnergy;
        hbm$syncSet$RTGHeaterBlockEntity$heatEnergy((int) (heatEnergy * (.999)));
        var position = worldPosition.below();
        var source = heatBelow.get(level, position);
        if (source != null) {
            int stored = source.getHeatStored();
            hbm$syncSet$RTGHeaterBlockEntity$heatEnergy((int) (heatEnergy + (stored * .85)));
            source.drainHeat(stored);
        }
        int power = 0;
        var policy = RtgFuelHandler.current();
        for (int slot = 0; slot < 15; slot++) {
            var stack = getItem(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof RTGPelletItem pellet)) continue;
            power += pellet.power(stack, policy);
            var before = stack.copy();
            var next = RTGPelletItem.handleDecay(stack, pellet);
            if (!ItemStack.matches(before, next)) setItem(slot, next);
        }
        hbm$syncSet$RTGHeaterBlockEntity$heatGeneration(power * 10);
        var stack = getItem(15);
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
            hbm$syncSet$RTGHeaterBlockEntity$heatGeneration(
                    (int)
                            (heatGeneration
                                    + ((int) Math.floor(Math.pow(data.heat() / 250, .54) * 15)
                                            * 150)));
            var before = stack.copy();
            rod.heat(stack, rod.flux(stack) * 2, 0, 0, 0, 0, 1);
            var replacement = rod.decayProduct(stack);
            if (!replacement.isEmpty()) setItem(15, replacement);
            else if (!ItemStack.matches(before, stack)) setItem(15, stack);
        }
        hbm$syncSet$RTGHeaterBlockEntity$heatEnergy(
                Math.min(heatEnergy + heatGeneration, MAX_HEAT));
        if (heatEnergy != previous) markChanged();
        networkPackNTTracking();
    }

    @Override
    public int getHeatStored() {
        return heatEnergy;
    }

    @Override
    public void setHeatStored(int remaining) {
        hbm$syncSet$RTGHeaterBlockEntity$heatEnergy(remaining);
        markChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 16 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 0 && slot < 16;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !Platform.canFitInsideContainerItems(stack))
            throw new IllegalArgumentException("Nested container in RTG Heater");
        stack.limitSize(getMaxStackSize(stack));
        var previous = getItem(slot);
        if (previous == stack || !ItemStack.matches(previous, stack)) super.setItem(slot, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.heaterRadioThermal");
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new RTGHeaterMenu(id, inventory, this);
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        return Map.of(
                "heat", new DataValueFloat(heatEnergy), "maxHeat", new DataValueFloat(MAX_HEAT));
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 0) {
            output.writeInt(heatGeneration);
            output.writeInt(heatEnergy);
        } else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 0) {
            hbm$syncSet$RTGHeaterBlockEntity$heatGeneration(input.readInt());
            hbm$syncSet$RTGHeaterBlockEntity$heatEnergy(input.readInt());
        } else super.readSyncUnit(unit, input);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        hbm$syncSet$RTGHeaterBlockEntity$heatEnergy(input.getIntOr("heatEnergy", 0));
        for (int slot = 0; slot < 16; slot++)
            if (!getItem(slot).isEmpty() && !Platform.canFitInsideContainerItems(getItem(slot)))
                throw new IllegalArgumentException("Nested container in saved RTG Heater");

        heatBelow.load(input, "heatBelow");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("heatEnergy", heatEnergy);

        heatBelow.save(output, "heatBelow");
    }

    public void refreshHeatBelow() {
        heatBelow.refresh(level, worldPosition.below());
    }

    @java.lang.Override
    public void setRemoved() {
        super.setRemoved();
        heatBelow.release();
    }

    public final void hbm$syncSet$RTGHeaterBlockEntity$heatEnergy(int next) {
        if (this.heatEnergy != next) {
            this.heatEnergy = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }

    public final void hbm$syncSet$RTGHeaterBlockEntity$heatGeneration(int next) {
        if (this.heatGeneration != next) {
            this.heatGeneration = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }
}
