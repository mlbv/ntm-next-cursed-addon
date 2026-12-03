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

import com.hbm.compat.computercraft.SnapshotPeripheral;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import java.util.Map;

public final class PWRComputerPeripheral extends SnapshotPeripheral<PWRComputerBlockEntity> {
    public PWRComputerPeripheral(PWRComputerBlockEntity machine) {
        super(machine, "pwr", 11, 1);
    }

    @Override
    protected void capture(PWRComputerBlockEntity machine) {
        var payload = machine.gathered();
        put(0, payload != null);
        put(1, payload == null ? 0 : payload.master() * 100);
        var temperatures = machine.temperatures();
        put(2, temperatures.lowest());
        put(3, temperatures.highest());
        put(4, temperatures.average());
        for (int i = 0; i < 3; i++) {
            put(5 + i, payload == null ? 0 : payload.coolant.tanks[i].getFill());
            put(8 + i, payload == null ? 0 : payload.coolant.tanks[i].getMaxFill());
        }
        putRef(0, payload == null ? Map.of() : payload.demands());
    }

    @LuaFunction
    @SuppressWarnings("unchecked")
    public Object[] getControl(String name) throws LuaException {
        return read(
                snapshot -> {
                    Double value = ((Map<String, Double>) snapshot.refAt(0)).get(name);
                    return new Object[] {value == null ? null : value * 100};
                });
    }

    @LuaFunction
    public Object[] getMasterControl() throws LuaException {
        return read(snapshot -> new Object[] {snapshot.booleanAt(0) ? snapshot.doubleAt(1) : null});
    }

    @LuaFunction
    public Object[] getFuelTemperatures() throws LuaException {
        return read(
                snapshot ->
                        new Object[] {
                            snapshot.doubleAt(2), snapshot.doubleAt(3), snapshot.doubleAt(4)
                        });
    }

    @LuaFunction
    public Object[] getTankFills() throws LuaException {
        return read(
                snapshot -> new Object[] {snapshot.intAt(5), snapshot.intAt(6), snapshot.intAt(7)});
    }

    @LuaFunction
    public Object[] getTankCapacities() throws LuaException {
        return read(
                snapshot ->
                        new Object[] {snapshot.intAt(8), snapshot.intAt(9), snapshot.intAt(10)});
    }

    @LuaFunction(mainThread = true)
    public Object[] setControl(String name, double percent) throws LuaException {
        machine().setControl(name, percent);
        return new Object[0];
    }

    @LuaFunction(mainThread = true)
    public Object[] setMasterControl(double percent) throws LuaException {
        machine().setMasterControl(percent);
        return new Object[0];
    }
}
