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
import java.util.List;
import net.minecraft.world.phys.AABB;

public class MeterHorizontal extends Control {

    private int length = 5;

    public int r = 255;

    public int g = 153;

    public int b = 0;

    public float min = 0;

    public float max = 5;

    public int divisions = 6;

    public int subdivisions = 5;

    public int decimals = 0;

    public int length() {
        return length;
    }

    public MeterHorizontal(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.NUMBER_VALUE, new DataValueFloat(0));
        declareConfig(InstrumentValues.LENGTH, new DataValueFloat(length));
        declareConfig(InstrumentValues.R, new DataValueFloat(r));
        declareConfig(InstrumentValues.G, new DataValueFloat(g));
        declareConfig(InstrumentValues.B, new DataValueFloat(b));
        declareConfig(InstrumentValues.MIN_VALUE, new DataValueFloat(min));
        declareConfig(InstrumentValues.MAX_VALUE, new DataValueFloat(max));
        declareConfig(InstrumentValues.DIVISIONS, new DataValueFloat(divisions));
        declareConfig(InstrumentValues.SUBDIVISIONS, new DataValueFloat(subdivisions));
        declareConfig(InstrumentValues.DECIMALS, new DataValueFloat(decimals));
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.LENGTH, 3, 10);
        InstrumentNodes.integerConfig(this, InstrumentValues.R, 0, 255);
        InstrumentNodes.integerConfig(this, InstrumentValues.G, 0, 255);
        InstrumentNodes.integerConfig(this, InstrumentValues.B, 0, 255);
        InstrumentNodes.integerConfig(this, InstrumentValues.DECIMALS, 0, 3);
        InstrumentNodes.integerConfig(this, InstrumentValues.DIVISIONS, 2, 20);
        InstrumentNodes.integerConfig(this, InstrumentValues.SUBDIVISIONS, 0, 10);
        length = (int) getConfig(InstrumentValues.LENGTH).value();
        r = (int) getConfig(InstrumentValues.R).value();
        g = (int) getConfig(InstrumentValues.G).value();
        b = (int) getConfig(InstrumentValues.B).value();
        min = getConfig(InstrumentValues.MIN_VALUE).value();
        max = getConfig(InstrumentValues.MAX_VALUE).value();
        decimals = (int) getConfig(InstrumentValues.DECIMALS).value();
        divisions = (int) getConfig(InstrumentValues.DIVISIONS).value();
        subdivisions = (int) getConfig(InstrumentValues.SUBDIVISIONS).value();
    }

    @Override
    public float[] getSize() {
        return new float[] {5, 1, 0.01f};
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public void fillBox(float[] box) {
        float height = getSize()[1];
        box[0] = posX();
        box[1] = posY();
        box[2] = posX() + length;
        box[3] = posY() + height;
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static float ratio(float a, float b, float t) {
        float delta = b - a;
        if (delta == 0) return a;
        return (t - a) / delta;
    }

    @Override
    public Control newControl(ControlPanel controlPanel) {
        return new MeterHorizontal(name(), registryName, controlPanel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> list) {}
}
