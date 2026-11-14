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

public class RBMKDisplay extends Control {

    private int width = 1;

    private int height = 1;

    public int offsetU = 0;

    public int offsetV = 0;

    public static final float sc = 1;

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public RBMKDisplay(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareConfig(InstrumentValues.WIDTH, new DataValueFloat(width));
        declareConfig(InstrumentValues.HEIGHT, new DataValueFloat(height));
        declareConfig(InstrumentValues.OFFSET_U, new DataValueBoolean(offsetU != 0));
        declareConfig(InstrumentValues.OFFSET_V, new DataValueBoolean(offsetV != 0));
    }

    @Override
    protected void onConfigMapChanged() {
        InstrumentNodes.integerConfig(this, InstrumentValues.WIDTH, 1, 27);
        InstrumentNodes.integerConfig(this, InstrumentValues.HEIGHT, 1, 27);
        width = (int) getConfig(InstrumentValues.WIDTH).value();
        height = (int) getConfig(InstrumentValues.HEIGHT).value();
        offsetU = getConfig(InstrumentValues.OFFSET_U).value() ? 1 : 0;
        offsetV = getConfig(InstrumentValues.OFFSET_V).value() ? 1 : 0;
    }

    @Override
    public AABB getBoundingBox() {
        return null;
    }

    @Override
    public float[] getSize() {
        return new float[] {width * sc, height * sc, 0.1f};
    }

    @Override
    public Control newControl(ControlPanel controlPanel) {
        return new RBMKDisplay(name(), registryName, controlPanel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> list) {}
}
