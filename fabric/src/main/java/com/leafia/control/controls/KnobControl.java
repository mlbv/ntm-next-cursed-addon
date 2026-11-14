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
import java.util.Collections;
import java.util.List;

public class KnobControl extends Control {

    public int positions = 2;

    public KnobControl(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.NUMBER_VALUE, new DataValueFloat(0));
        declareConfig(InstrumentValues.POSITIONS, new DataValueFloat(positions));
    }

    @Override
    public float[] getSize() {
        return new float[] {2, 2, .4F};
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.POSITIONS, 1, 11);
        positions = (int) getConfig(InstrumentValues.POSITIONS).value();
    }

    @Override
    public List<String> getOutEvents() {
        return Collections.singletonList("ctrl_press");
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
        InstrumentDefaults.boundedAdjuster(this, 10);
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new KnobControl(name(), registryName, panel);
    }

    @Override
    public void receiveEvent(ControlEvent event) {
        super.receiveEvent(event);
        if (event.name.equals("ctrl_press")) {
            setVar(
                    InstrumentValues.NUMBER_VALUE,
                    new DataValueFloat(
                            Math.min(
                                    Math.max(getVar(InstrumentValues.NUMBER_VALUE).value(), 0),
                                    positions - 1)));
        }
    }
}
