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
import net.minecraft.world.phys.AABB;

public class Label extends Control {

    public float[] color = new float[] {1, 1, 1};

    public String text = "label";

    public int scale = 25;

    private float width = 3;

    private float height = .8F;

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    public Label(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.IS_LIT, new DataValueBoolean(false));
        declareConfig(InstrumentValues.COLOR_R, new DataValueFloat(color[0]));
        declareConfig(InstrumentValues.COLOR_G, new DataValueFloat(color[1]));
        declareConfig(InstrumentValues.COLOR_B, new DataValueFloat(color[2]));
        declareConfig(InstrumentValues.TEXT, new DataValueString(text));
        declareConfig(InstrumentValues.SCALE, new DataValueFloat(scale));
        declareConfig(InstrumentValues.WIDTH, new DataValueFloat(width));
        declareConfig(InstrumentValues.HEIGHT, new DataValueFloat(height));
    }

    @Override
    public float[] getSize() {
        return new float[] {0, 0, 0};
    }

    @Override
    public void fillBox(float[] box) {
        box[0] = posX();
        box[1] = posY();
        box[2] = posX() + width;
        box[3] = posY() + height;
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.SCALE, 10, 100);
        InstrumentNodes.numberConfig(this, InstrumentValues.WIDTH, .1F, 10);
        InstrumentNodes.numberConfig(this, InstrumentValues.HEIGHT, .1F, 10);
        for (var key :
                List.of(
                        InstrumentValues.COLOR_R,
                        InstrumentValues.COLOR_G,
                        InstrumentValues.COLOR_B)) InstrumentNodes.numberConfig(this, key, 0, 1);
        color[0] = getConfig(InstrumentValues.COLOR_R).value();
        color[1] = getConfig(InstrumentValues.COLOR_G).value();
        color[2] = getConfig(InstrumentValues.COLOR_B).value();
        text = getConfig(InstrumentValues.TEXT).value();
        scale = (int) getConfig(InstrumentValues.SCALE).value();
        width = getConfig(InstrumentValues.WIDTH).value();
        height = getConfig(InstrumentValues.HEIGHT).value();
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new Label(name(), registryName, panel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {}
}
