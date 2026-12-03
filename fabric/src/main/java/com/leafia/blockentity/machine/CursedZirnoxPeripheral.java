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

import com.hbm.blockentity.machine.ReactorZirnoxBlockEntity;
import com.hbm.compat.computercraft.SnapshotPeripheral;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;

public final class CursedZirnoxPeripheral extends SnapshotPeripheral<ReactorZirnoxBlockEntity> {
    public CursedZirnoxPeripheral(ReactorZirnoxBlockEntity machine) {
        super(machine, "zirnox_reactor", 6, 0);
    }

    @Override
    protected void capture(ReactorZirnoxBlockEntity machine) {
        var reactor = (CursedZirnox) ((java.lang.Object) (machine));
        put(0, reactor.cursed$hullTemperature());
        put(1, reactor.cursed$pressure());
        put(2, machine.water.getFill());
        put(3, machine.steam.getFill());
        put(4, machine.carbonDioxide.getFill());
        put(5, reactor.cursed$rods());
    }

    @LuaFunction
    public Object[] getTemp() throws LuaException {
        return read(snapshot -> new Object[] {snapshot.doubleAt(0)});
    }

    @LuaFunction
    public Object[] getPressure() throws LuaException {
        return read(snapshot -> new Object[] {snapshot.doubleAt(1)});
    }

    @LuaFunction
    public Object[] getWater() throws LuaException {
        return read(snapshot -> new Object[] {snapshot.intAt(2)});
    }

    @LuaFunction
    public Object[] getSteam() throws LuaException {
        return read(snapshot -> new Object[] {snapshot.intAt(3)});
    }

    @LuaFunction
    public Object[] getCarbonDioxide() throws LuaException {
        return read(snapshot -> new Object[] {snapshot.intAt(4)});
    }

    @LuaFunction
    public Object[] getControl() throws LuaException {
        return read(snapshot -> new Object[] {snapshot.intAt(5)});
    }

    @LuaFunction
    public Object[] getInfo() throws LuaException {
        return read(
                snapshot ->
                        new Object[] {
                            snapshot.doubleAt(0),
                            snapshot.doubleAt(1),
                            snapshot.intAt(2),
                            snapshot.intAt(3),
                            snapshot.intAt(4),
                            snapshot.intAt(5)
                        });
    }

    @LuaFunction(mainThread = true)
    public Object[] setControl(int percent) throws LuaException {
        var reactor = (CursedZirnox) ((java.lang.Object) (machine()));
        reactor.cursed$rodsTarget(Math.clamp(percent, 0, 100));
        return new Object[] {reactor.cursed$rodsTarget()};
    }
}
