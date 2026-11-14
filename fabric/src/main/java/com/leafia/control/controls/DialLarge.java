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
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.List;
import net.minecraft.world.phys.AABB;

public class DialLarge extends Control {

    public String label = "    POWER            (RS)";

    public DialLarge(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.NUMBER_VALUE, new DataValueFloat(0));
        declareConfig(InstrumentValues.LABEL, new DataValueString(label));
    }

    @Override
    public float[] getSize() {
        return new float[] {4.5F, 2.25F, .4F};
    }

    @Override
    protected void onConfigMapChanged() {
        label = getConfig(InstrumentValues.LABEL).value();
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new DialLarge(name(), registryName, panel);
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {}
}
