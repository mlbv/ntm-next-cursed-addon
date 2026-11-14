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
import java.util.Collections;
import java.util.List;
import net.minecraft.world.item.DyeColor;

public class ButtonPush extends Control {

    public ButtonPush(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.IS_PUSHED, new DataValueBoolean(false));
        declareVariable(InstrumentValues.IS_LIT, new DataValueBoolean(false));
        declareVariable(InstrumentValues.COLOR, new DataValueEnum<>(DyeColor.RED));
    }

    @Override
    public float[] getSize() {
        return new float[] {1, 1, .4F};
    }

    @Override
    public List<String> getOutEvents() {
        return Collections.singletonList("ctrl_press");
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
        InstrumentDefaults.button(this, 10, true);
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new ButtonPush(name(), registryName, panel);
    }
}
