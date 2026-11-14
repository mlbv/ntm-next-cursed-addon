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
import com.leafia.control.types.DataValueString;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class Drawing extends Control {

    public int r = 100;

    public int g = 100;

    public int b = 100;

    private float width = 0.2F;

    private float height = 0.2F;

    public int scale = 25;

    public String text = "";

    public boolean white = false;

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    public Drawing(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareConfig(InstrumentValues.RED, new DataValueFloat(r));
        declareConfig(InstrumentValues.GREEN, new DataValueFloat(g));
        declareConfig(InstrumentValues.BLUE, new DataValueFloat(b));
        declareConfig(InstrumentValues.WIDTH, new DataValueFloat(0.2f));
        declareConfig(InstrumentValues.HEIGHT, new DataValueFloat(0.2f));
        declareConfig(InstrumentValues.SCALE, new DataValueFloat(scale));
        declareConfig(InstrumentValues.TEXT, new DataValueString(text));
        declareConfig(InstrumentValues.WHITE, new DataValueBoolean(false));
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.SCALE, 10, 100);
        InstrumentNodes.numberConfig(this, InstrumentValues.WIDTH, .1F, 10);
        InstrumentNodes.numberConfig(this, InstrumentValues.HEIGHT, .1F, 10);
        for (var key : List.of(InstrumentValues.RED, InstrumentValues.GREEN, InstrumentValues.BLUE))
            InstrumentNodes.numberConfig(this, key, 0, 100);
        r = (int) Mth.clamp(getConfig(InstrumentValues.RED).value(), 0, 100);
        g = (int) Mth.clamp(getConfig(InstrumentValues.GREEN).value(), 0, 100);
        b = (int) Mth.clamp(getConfig(InstrumentValues.BLUE).value(), 0, 100);
        width = getConfig(InstrumentValues.WIDTH).value();
        height = getConfig(InstrumentValues.HEIGHT).value();
        scale = (int) getConfig(InstrumentValues.SCALE).value();
        text = getConfig(InstrumentValues.TEXT).value();
        white = getConfig(InstrumentValues.WHITE).value();
    }

    @Override
    public float[] getSize() {
        return new float[] {1, 1, 0.01f};
    }

    @Override
    public void fillBox(float[] box) {
        box[0] = posX();
        box[1] = posY();
        box[2] = posX() + width;
        box[3] = posY() + height;
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public Control newControl(ControlPanel controlPanel) {
        return new Drawing(name(), registryName, controlPanel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> list) {}
}
