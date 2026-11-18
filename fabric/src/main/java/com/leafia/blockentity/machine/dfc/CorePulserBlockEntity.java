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

package com.leafia.blockentity.machine.dfc;

import com.hbm.api.energymk2.EnergyHandler;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.DfcPulserMenu;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class CorePulserBlockEntity extends DfcTargetMachine implements EnergyHandler {
    public static final long CONSUMPTION = 5_000_000_000_000L;
    public long power;
    public boolean isOn = true, codeSet;
    private String code = "";

    public CorePulserBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.DFC_PULSER.get(), position, state, 0);
    }

    public boolean authorize(String supplied, boolean initialize) {
        if (supplied.isEmpty()) return false;
        if (initialize && code.isEmpty()) {
            code = supplied;
            codeSet = !code.isEmpty();
            markChanged();
            syncUnitsChanged(1, 1L << 18);
            return true;
        }
        return code.equals(supplied);
    }

    public void active(boolean active) {
        if (isOn != active) {
            isOn = active;
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    public void toggleDetonation() {
        var core = resolveCore();
        if (core != null) {
            var producer = (DfcCore) ((java.lang.Object) (core));
            boolean next = !producer.dfc$detonation();
            if (!next || power >= CONSUMPTION) producer.dfc$detonation(next);
        }
    }

    @Override
    public void tickServer() {
        if (!DfcRuntimeData.enabled()) return;
        networkPackNT(250);
        var core = resolveCore();
        if (isOn && core != null) {
            DfcCore producer = ((com.leafia.blockentity.machine.dfc.DfcCore) (core));
            producer.dfc$pulser(this);
            if (producer.dfc$detonation()) {
                if (power < CONSUMPTION) producer.dfc$detonation(false);
                else setPower(power - CONSUMPTION);
            }
        }
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long value) {
        if (power != value) {
            power = value;
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    @Override
    public long getMaxPower() {
        return CONSUMPTION * 5;
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putLong("power", power);
        out.putBoolean("active", isOn);
        out.putString("code", code);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        power = in.getLongOr("power", 0);
        isOn = in.getBooleanOr("active", true);
        code = in.getStringOr("code", "");
        codeSet = !code.isEmpty();
        if (power < 0 || power > getMaxPower())
            throw new IllegalArgumentException("Invalid saved DFC pulser power");
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L << 18;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 18) {
            out.writeLong(power);
            out.writeBoolean(isOn);
            out.writeBoolean(codeSet);
        } else super.writeSyncUnit(unit, out);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit == 18) {
            power = in.readLong();
            isOn = in.readBoolean();
            codeSet = in.readBoolean();
        } else super.readSyncUnit(unit, in);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new DfcPulserMenu(id, inventory, this);
    }

    @Override
    public List<String> getInEvents() {
        return DfcRuntimeData.enabled()
                ? List.of("set_pulser_active", "set_pulser_detonation")
                : List.of();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!DfcRuntimeData.enabled() || !authorize(event.get(ControlEvents.CODE).value(), false))
            return;
        if (event.name.equals("set_pulser_active"))
            active(event.get(ControlEvents.PULSER_ACTIVE).value() >= 1F);
        else if (event.name.equals("set_pulser_detonation")) {
            boolean charge = event.get(ControlEvents.PULSER_CHARGE).value() >= 1F;
            var core = resolveCore();
            if (core != null && (!charge || power >= CONSUMPTION))
                ((com.leafia.blockentity.machine.dfc.DfcCore) (core)).dfc$detonation(charge);
        }
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        if (!DfcRuntimeData.enabled()) return Map.of();
        var core = resolveCore();
        DfcCore producer = core == null ? null : (DfcCore) ((java.lang.Object) (core));
        return Map.of(
                "active",
                new DataValueBoolean(isOn),
                "charging",
                new DataValueBoolean(producer != null && producer.dfc$detonation()),
                "timeRemaining",
                new DataValueFloat(
                        producer == null ? 30 : 30 - producer.dfc$detonationTicks() / 20F));
    }
}
