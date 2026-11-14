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
import com.leafia.control.types.DataValueFloat;
import java.util.List;
import net.minecraft.world.phys.AABB;

public class DisplaySevenSeg extends Control {

    public float[] color = new float[] {1, 1, 1};

    private int digitCount = 1;

    public boolean isDecimal = false;

    public int digitCount() {
        return digitCount;
    }

    public DisplaySevenSeg(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.NUMBER_VALUE, new DataValueFloat(0));
        declareConfig(InstrumentValues.COLOR_R, new DataValueFloat(color[0]));
        declareConfig(InstrumentValues.COLOR_G, new DataValueFloat(color[1]));
        declareConfig(InstrumentValues.COLOR_B, new DataValueFloat(color[2]));
        declareConfig(InstrumentValues.DIGIT_COUNT, new DataValueFloat(digitCount));
        declareConfig(InstrumentValues.IS_DECIMAL, new DataValueBoolean(false));
    }

    @Override
    public float[] getSize() {
        return new float[] {.75F, 1.125F, .06F};
    }

    @Override
    public void fillBox(float[] box) {
        float width = getSize()[0];
        float length = getSize()[1];
        box[0] = posX() - (width * digitCount - ((digitCount - 1) * .125F)) + width;
        box[1] = posY();
        box[2] = posX() + width;
        box[3] = posY() + length;
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.DIGIT_COUNT, 0, 8);
        for (var key :
                List.of(
                        InstrumentValues.COLOR_R,
                        InstrumentValues.COLOR_G,
                        InstrumentValues.COLOR_B)) InstrumentNodes.numberConfig(this, key, 0, 1);
        color[0] = getConfig(InstrumentValues.COLOR_R).value();
        color[1] = getConfig(InstrumentValues.COLOR_G).value();
        color[2] = getConfig(InstrumentValues.COLOR_B).value();
        digitCount = (int) getConfig(InstrumentValues.DIGIT_COUNT).value();
        isDecimal = getConfig(InstrumentValues.IS_DECIMAL).value();
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {}

    @Override
    public Control newControl(ControlPanel panel) {
        return new DisplaySevenSeg(name(), registryName, panel);
    }
}
