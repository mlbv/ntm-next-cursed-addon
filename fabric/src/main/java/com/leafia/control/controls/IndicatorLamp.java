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

package com.leafia.control.controls;

import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlPanel;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueEnum;
import java.util.List;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;

public class IndicatorLamp extends Control {

    public IndicatorLamp(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.IS_LIT, new DataValueBoolean(false));
        declareVariable(InstrumentValues.COLOR, new DataValueEnum<>(DyeColor.RED));
    }

    @Override
    public float[] getSize() {
        return new float[] {.5F, .5F, .18F};
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {}

    @Override
    public Control newControl(ControlPanel panel) {
        return new IndicatorLamp(name(), registryName, panel);
    }
}
