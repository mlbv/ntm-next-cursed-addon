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
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.List;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;

public class DisplayText extends Control {

    public int scale = 25;

    private float width = 2;

    private float height = .8F;

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    public DisplayText(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.IS_LIT, new DataValueBoolean(false));
        declareVariable(InstrumentValues.TEXT, new DataValueString("text"));
        declareVariable(InstrumentValues.COLOR, new DataValueEnum<>(DyeColor.WHITE));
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
        return new DisplayText(name(), registryName, panel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {}
}
