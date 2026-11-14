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

import com.hbm.blockentity.machine.thermal.ElectricHeatBlockEntity;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ElectricHeatBlockEntity.class)
public abstract class MixinBlockEntityHeaterElectric implements BlockEntityControllable {
    @Override
    public List<String> getInEvents() {
        return List.of("heater_set");
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!event.name.equals("heater_set")) return;
        int next =
                Math.clamp(
                        (int)
                                Math.ceil(
                                        CEControlQueries.number(event, ControlEvents.HEAT_PER_TICK)
                                                / 100F),
                        0,
                        10);
        ((ElectricHeatBlockEntity) (Object) this).setSetting(next);
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        return Map.of(
                "heat",
                new DataValueFloat(((ElectricHeatBlockEntity) (Object) this).heatEnergy),
                "maxHeat",
                new DataValueFloat(Integer.MAX_VALUE));
    }
}
