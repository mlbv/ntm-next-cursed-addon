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

import com.hbm.blockentity.machine.FireboxBaseBlockEntity;
import com.hbm.blockentity.machine.HeaterFireboxBlockEntity;
import com.hbm.blockentity.machine.HeaterOvenBlockEntity;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({HeaterFireboxBlockEntity.class, HeaterOvenBlockEntity.class})
public abstract class MixinHeaterTargets implements BlockEntityControllable {
    @Override
    public Map<String, DataValue> getQueryData() {
        FireboxBaseBlockEntity heater = (FireboxBaseBlockEntity) (Object) this;
        return Map.of(
                "heat",
                new DataValueFloat(heater.heatEnergy),
                "maxHeat",
                new DataValueFloat(heater.getMaxHeat()));
    }
}
