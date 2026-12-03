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

import com.hbm.blockentity.machine.dfc.DfcEmitterBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.inventory.container.DfcCreativeEmitterMenu;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class CreativeEmitterBlockEntity extends DfcEmitterBlockEntity {
    public final long[] pulses = {100_000L, 20_000_000L, 100_000_000L, 1_000_000_000L};
    public int selected;
    public long accepted, dissipated;

    public CreativeEmitterBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.DFC_CEMITTER.get(), position, state);
    }

    @Override
    public void tickServer() {
        if (!DfcRuntimeData.enabled()) return;
        long oldPrev = prev, oldAccepted = accepted, oldDissipated = dissipated;
        int oldWatts = watts;
        DfcEmitter emitter =
                ((com.leafia.blockentity.machine.dfc.DfcEmitter) (java.lang.Object) (this));
        long pulse = isOn ? pulses[selected] : 0;
        hbm$syncSet$DfcEmitterBlockEntity$prev(pulse);
        hbm$syncSet$DfcEmitterBlockEntity$watts((int) Math.min(Integer.MAX_VALUE, pulse / 1000));
        accepted = 0;
        dissipated = pulse;
        if (pulse > 0) {
            var result = DfcLaser.fire(level, worldPosition, emitter.dfc$target(), pulse);
            emitter.dfc$ray(result.hit());
            accepted = result.accepted();
            dissipated = result.dissipated();
        }
        if (oldPrev != prev || oldWatts != watts) markChanged();
        long units = 0;
        if (oldPrev != prev) units |= 1L << 2;
        if (oldWatts != watts) units |= 1L << 1;
        if (oldAccepted != accepted || oldDissipated != dissipated) units |= 1L << 19;
        if (units != 0) syncUnitsChanged(1, units);
        networkPackNT(250);
    }

    @Override
    public void appendReadout(Consumer<Component> lines) {}

    public void select(int index) {
        if (index < 0 || index >= pulses.length)
            throw new IllegalArgumentException("DFC preset outside 0..3");
        if (selected != index) {
            selected = index;
            markChanged();
            syncUnitsChanged(1, 1L << 19);
        }
    }

    public void pulse(int index, long pulse) {
        if (index < 0 || index >= pulses.length || pulse < 0)
            throw new IllegalArgumentException("Invalid DFC preset");
        if (pulses[index] != pulse) {
            pulses[index] = pulse;
            markChanged();
            syncUnitsChanged(1, 1L << 19);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (int i = 0; i < 4; i++) output.putLong("leafia_pulse_" + i, pulses[i]);
        output.putInt("leafia_selected", selected);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < 4; i++) {
            pulses[i] = input.getLongOr("leafia_pulse_" + i, pulses[i]);
            if (pulses[i] < 0) throw new IllegalArgumentException("Negative saved DFC pulse");
        }
        selected = input.getIntOr("leafia_selected", 0);
        if (selected < 0 || selected >= 4)
            throw new IllegalArgumentException("Invalid saved DFC preset");
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L << 19;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 19) {
            out.writeInt(selected);
            for (long pulse : pulses) out.writeLong(pulse);
            out.writeLong(accepted);
            out.writeLong(dissipated);
        } else super.writeSyncUnit(unit, out);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit == 19) {
            selected = in.readInt();
            for (int i = 0; i < 4; i++) pulses[i] = in.readLong();
            accepted = in.readLong();
            dissipated = in.readLong();
        } else super.readSyncUnit(unit, in);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new DfcCreativeEmitterMenu(id, inventory, this);
    }
}
