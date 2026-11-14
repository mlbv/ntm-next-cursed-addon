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
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlGraphBuilder;
import com.leafia.control.ControlPanel;
import com.leafia.control.NodeSystem;
import com.leafia.control.types.DataValueBoolean;
import java.util.Collections;
import java.util.List;

public class ButtonEncasedPush extends Control {

    public ButtonEncasedPush(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.IS_PUSHED, new DataValueBoolean(false));
        declareVariable(InstrumentValues.IS_LIT, new DataValueBoolean(false));
        declareVariable(InstrumentValues.IS_COVER_OPEN, new DataValueBoolean(false));
    }

    @Override
    public float[] getSize() {
        return new float[] {1.5F, 1.5F, 1F};
    }

    @Override
    public List<String> getOutEvents() {
        return Collections.singletonList("ctrl_press");
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
        var press = new ControlGraphBuilder(this, "ctrl_press");
        var sneaking = press.event(ControlEvents.IS_SNEAKING);
        var cover = press.variable(InstrumentValues.IS_COVER_OPEN);
        var active = press.and(press.not(sneaking), cover);
        press.assign(InstrumentValues.IS_COVER_OPEN, press.xor(cover, sneaking));
        press.assign(
                InstrumentValues.IS_PUSHED,
                press.xor(press.variable(InstrumentValues.IS_PUSHED), active));
        press.assign(
                InstrumentValues.IS_LIT, press.or(press.variable(InstrumentValues.IS_LIT), active));
        setGraph(NodeSystem.GraphMode.RECEIVE, "ctrl_press", press.build());

        var tick = new ControlGraphBuilder(this, "tick");
        var pushed = tick.variable(InstrumentValues.IS_PUSHED);
        var pending = tick.not(tick.buffer(pushed, 15));
        tick.assign(InstrumentValues.IS_PUSHED, tick.and(pushed, pending));
        tick.assign(
                InstrumentValues.IS_LIT, tick.and(tick.variable(InstrumentValues.IS_LIT), pending));
        setGraph(NodeSystem.GraphMode.RECEIVE, "tick", tick.build());
    }

    @Override
    public Control newControl(ControlPanel panel) {
        return new ButtonEncasedPush(name(), registryName, panel);
    }
}
