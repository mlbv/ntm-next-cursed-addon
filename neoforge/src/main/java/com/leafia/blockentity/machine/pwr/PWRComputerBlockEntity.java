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

package com.leafia.blockentity.machine.pwr;

import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlProvider;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.items.machine.LeafiaFuelItem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class PWRComputerBlockEntity extends PWRComponentBlockEntity
        implements ControlProvider {
    public record Temperatures(double lowest, double highest, double average) {}

    public PWRComputerBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.LWR_SIGNAL.get(), position, state);
    }

    public boolean setControl(String name, double percent) {
        if (!Double.isFinite(percent))
            throw new IllegalArgumentException("Non-finite PWR control percentage");
        return PWRControls.demand(this, name, Math.clamp(percent / 100, 0, 1));
    }

    public boolean setMasterControl(double percent) {
        if (!Double.isFinite(percent))
            throw new IllegalArgumentException("Non-finite PWR master percentage");
        return PWRControls.master(this, Math.clamp(percent / 100, 0, 1));
    }

    public Temperatures temperatures() {
        double min = 20, max = 20, sum = 0;
        int count = 0;
        if (gathered() != null && topology != null)
            for (long position : topology.fuels()) {
                if (ChunkUtil.blockEntityIfLoaded(level, BlockPos.of(position))
                                instanceof PWRFuelBlockEntity fuel
                        && fuel.getItem(0).getItem() instanceof LeafiaFuelItem) {
                    double heat = LeafiaFuelItem.data(fuel.getItem(0)).heat();
                    min = count == 0 ? heat : Math.min(min, heat);
                    max = count == 0 ? heat : Math.max(max, heat);
                    sum += heat;
                    count++;
                }
            }
        return new Temperatures(min, max, count == 0 ? 0 : sum / count);
    }

    @Override
    public void loaded() {
        super.loaded();
        ControlEventSystem.get(level).addControllable(this);
    }

    @Override
    public void removed() {
        ControlEventSystem.get(level).removeControllable(this);
        super.removed();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (event.name.equals("pwr_computer_set_master"))
            setMasterControl(event.get(ControlEvents.LEVEL).value());
        else if (event.name.equals("pwr_computer_set_level"))
            setControl(
                    event.get(ControlEvents.NAME).value(), event.get(ControlEvents.LEVEL).value());
    }

    @Override
    public List<String> getInEvents() {
        return List.of("pwr_computer_set_master", "pwr_computer_set_level");
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        var payload = gathered();
        var temperatures = temperatures();
        var out = new HashMap<String, DataValue>();
        out.put(
                "master_level",
                new DataValueFloat(payload == null ? 0 : (float) (payload.master() * 100)));
        out.put("temp_lowest", new DataValueFloat((float) temperatures.lowest));
        out.put("temp_highest", new DataValueFloat((float) temperatures.highest));
        out.put("temp_average", new DataValueFloat((float) temperatures.average));
        String[] fill = {"tank_coolant", "tank_hotcoolant", "tank_e_buffer"},
                capacity = {"capacity_coolant", "capacity_hotcoolant", "capacity_e_buffer"};
        for (int i = 0; i < 3; i++) {
            out.put(
                    fill[i],
                    new DataValueFloat(payload == null ? 0 : payload.coolant.tanks[i].getFill()));
            out.put(
                    capacity[i],
                    new DataValueFloat(
                            payload == null ? 0 : payload.coolant.tanks[i].getMaxFill()));
        }
        return out;
    }

    @Override
    public BlockPos getControlPos() {
        return worldPosition;
    }

    @Override
    public Level getControlWorld() {
        return level;
    }
}
