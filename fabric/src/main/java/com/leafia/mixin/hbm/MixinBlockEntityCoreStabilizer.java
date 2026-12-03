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

package com.leafia.mixin.hbm;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcStabilizerBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.dfc.DfcStabilizer;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.DfcStabilizerMenu;
import com.leafia.items.machine.DfcFocusLenses;
import com.leafia.items.machine.DfcLens;
import com.leafia.items.machine.DfcLensTooltip;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value = DfcStabilizerBlockEntity.class, remap = false)
abstract class MixinBlockEntityCoreStabilizer extends MachineBlockEntity
        implements DfcStabilizer, BlockEntityControllable {
    @Shadow public long power;
    @Shadow public int watts, beam;
    @Unique private boolean leafia$active;
    @Unique private int leafia$lens = -1;

    protected MixinBlockEntityCoreStabilizer(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true)
    private void leafia$tick(CallbackInfo callback) {
        if (!DfcRuntimeData.enabled()) return;
        callback.cancel();
        networkPackNT(250);
        int oldWatts = watts, oldLens = leafia$lens, oldBeam = beam;
        long oldPower = power;
        boolean oldActive = leafia$active;
        watts = Math.clamp(watts, 1, 100);
        leafia$active = false;
        leafia$lens = -1;
        beam = 0;
        ItemStack stack = inventory.get(0);
        if (stack.getItem() instanceof DfcLens lens
                && DfcLensTooltip.wear(stack) < lens.dfc$maximumWear()) {
            leafia$lens = DfcFocusLenses.index(stack.getItem());
            long demand = (long) Math.pow(watts, 5);
            double cost = demand * lens.dfc$drainModifier();
            if (power >= cost) {
                dfc$lastCore(
                        DfcAiming.core(
                                level,
                                worldPosition,
                                dfc$target(),
                                DfcRuntimeData.COMPONENT_RANGE.get()));
                if (dfc$lastCore() != null) {
                    DfcCore core = ((com.leafia.blockentity.machine.dfc.DfcCore) (dfc$lastCore()));
                    core.dfc$stabilize(
                            lens.dfc$fieldModifier() * (watts / 100D), lens.dfc$energyModifier());
                    core.dfc$component(worldPosition.asLong());
                    power -= (long) cost;
                    leafia$active = true;
                    beam =
                            (int)
                                    Math.round(
                                            Math.sqrt(
                                                    worldPosition.distSqr(
                                                            dfc$lastCore().getBlockPos())));
                    long wear = DfcLensTooltip.wear(stack) + watts;
                    if (wear >= lens.dfc$maximumWear()) inventory.set(0, ItemStack.EMPTY);
                    else DfcLensTooltip.wear(stack, wear);
                    setChanged();
                }
            }
        }
        if (oldActive != leafia$active || oldLens != leafia$lens) syncUnitsChanged(1, 1L << 18);
        if (oldWatts != watts) {
            markChanged();
            syncUnitsChanged(1, 1L << 1);
        }
        if (oldPower != power) {
            markChanged();
            syncUnitsChanged(1, 1L);
        }
        if (oldBeam != beam) syncUnitsChanged(1, 1L << 2);
    }

    @Override
    public boolean dfc$active() {
        return leafia$active;
    }

    @Override
    public int dfc$lensIndex() {
        return leafia$lens;
    }

    @Inject(method = "appendReadout", at = @At("HEAD"), cancellable = true)
    private void leafia$readout(CallbackInfo callback) {
        if (DfcRuntimeData.enabled()) callback.cancel();
    }

    @Inject(method = "getMaxPower", at = @At("HEAD"), cancellable = true)
    private void leafia$capacity(CallbackInfoReturnable<Long> callback) {
        if (DfcRuntimeData.enabled()) callback.setReturnValue(10_000_000_000_000L);
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void leafia$lensSlot(
            int slot, ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
        if (DfcRuntimeData.enabled())
            callback.setReturnValue(slot == 0 && stack.getItem() instanceof DfcLens);
    }

    @Inject(method = "usableLens", at = @At("HEAD"), cancellable = true)
    private static void leafia$usable(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
        if (DfcRuntimeData.enabled())
            callback.setReturnValue(
                    stack.getItem() instanceof DfcLens lens
                            && DfcLensTooltip.wear(stack) < lens.dfc$maximumWear());
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long leafia$mask(long original) {
        return original | 1L << 18;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$write(int unit, ByteBuf out, CallbackInfo callback) {
        if (unit != 18) return;
        out.writeBoolean(leafia$active);
        out.writeInt(leafia$lens);
        callback.cancel();
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$read(int unit, ByteBuf in, CallbackInfo callback) {
        if (unit != 18) return;
        leafia$active = in.readBoolean();
        leafia$lens = in.readInt();
        callback.cancel();
    }

    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true)
    private void leafia$menu(
            int id,
            Inventory inventory,
            Player player,
            CallbackInfoReturnable<AbstractContainerMenu> callback) {
        if (DfcRuntimeData.enabled())
            callback.setReturnValue(
                    new DfcStabilizerMenu(id, inventory, (DfcStabilizerBlockEntity) (Object) this));
    }

    @Override
    public List<String> getInEvents() {
        return DfcRuntimeData.enabled() ? List.of("set_stabilizer_level") : List.of();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!DfcRuntimeData.enabled() || !event.name.equals("set_stabilizer_level")) return;
        int value = Math.round(CEControlQueries.number(event, ControlEvents.LEVEL));
        if (value != watts) {
            watts = value;
            markChanged();
            syncUnitsChanged(1, 1L << 1);
        }
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        if (!DfcRuntimeData.enabled()) return Map.of();
        var map = new LinkedHashMap<String, DataValue>();
        map.put("active", new DataValueBoolean(leafia$active));
        map.put("level", new DataValueFloat(watts));
        ItemStack stack = inventory.get(0);
        float health =
                stack.getItem() instanceof DfcLens lens
                        ? 100 - DfcLensTooltip.wear(stack) * 100 / (float) lens.dfc$maximumWear()
                        : 0;
        map.put("lens_health", new DataValueFloat(health));
        var core = dfc$lastCore();
        DfcCore producer = core == null ? null : (DfcCore) ((java.lang.Object) (core));
        boolean live = leafia$active && producer != null;
        map.put("core_temp", new DataValueFloat(live ? (float) producer.dfc$temperature() : 0));
        map.put(
                "core_stabilization",
                new DataValueFloat(live ? (float) producer.dfc$stabilization() : 0));
        map.put(
                "core_energy",
                new DataValueFloat(live ? (float) producer.dfc$containedEnergy() * 1000000 : 0));
        map.put(
                "core_expel",
                new DataValueFloat(live ? (float) producer.dfc$expellingEnergy() * 1000000 : 0));
        map.put(
                "core_potent",
                new DataValueFloat(live ? (float) producer.dfc$potentialGain() * 100 : 0));
        map.put(
                "core_collapse",
                new DataValueFloat(
                        live ? (float) Math.pow(producer.dfc$collapsing(), 4) * 100 : 0));
        return map;
    }
}
