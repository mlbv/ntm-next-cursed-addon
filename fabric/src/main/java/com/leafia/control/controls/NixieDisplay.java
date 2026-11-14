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

public class NixieDisplay extends Control {

    public float[] color = new float[] {1, 1, 1};

    private int length = 1;

    public boolean isDecimal = false;

    public int length() {
        return length;
    }

    public NixieDisplay(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.TEXT_VALUE, new DataValueString(""));
        declareConfig(InstrumentValues.LENGTH, new DataValueFloat(length));
    }

    @Override
    public float[] getSize() {
        return new float[] {1.75F, 2.5F, 0.0625F};
    }

    @Override
    public void fillBox(float[] box) {
        float width = getSize()[0];
        float height = getSize()[1];
        box[0] = posX();
        box[1] = posY();
        box[2] = posX() + width + length - 1;
        box[3] = posY() + height;
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.LENGTH, 0, 8);
        length = (int) getConfig(InstrumentValues.LENGTH).value();
    }

    float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {}

    @Override
    public Control newControl(ControlPanel panel) {
        return new NixieDisplay(name(), registryName, panel);
    }
}
