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
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlGraphBuilder;
import com.leafia.control.NodeSystem;
import com.leafia.control.ValueKey;
import com.leafia.control.types.DataValueBoolean;

final class InstrumentDefaults {
    private InstrumentDefaults() {}

    static void button(Control control, int delay, boolean lamp) {
        var press = new ControlGraphBuilder(control, "ctrl_press");
        var next = press.not(press.variable(InstrumentValues.IS_PUSHED));
        if (lamp) press.assign(InstrumentValues.IS_LIT, next);
        press.assign(InstrumentValues.IS_PUSHED, next);
        control.setGraph(NodeSystem.GraphMode.RECEIVE, "ctrl_press", press.build());

        var tick = new ControlGraphBuilder(control, "tick");
        var timeout = tick.buffer(tick.variable(InstrumentValues.IS_PUSHED), delay);
        tick.assignWhen(InstrumentValues.IS_PUSHED, timeout, DataValueBoolean.FALSE);
        if (lamp) tick.assignWhen(InstrumentValues.IS_LIT, timeout, DataValueBoolean.FALSE);
        control.setGraph(NodeSystem.GraphMode.RECEIVE, "tick", tick.build());
    }

    static void toggle(Control control, ValueKey<DataValueBoolean> key) {
        var press = new ControlGraphBuilder(control, "ctrl_press");
        press.assign(key, press.not(press.variable(key)));
        control.setGraph(NodeSystem.GraphMode.RECEIVE, "ctrl_press", press.build());
    }

    static void boundedAdjuster(Control control, float maximum) {
        var press = new ControlGraphBuilder(control, "ctrl_press");
        var step = press.chooseNumber(press.event(ControlEvents.IS_SNEAKING), -1, 1);
        var next = press.addClamp(press.number(InstrumentValues.NUMBER_VALUE), step, 0, maximum);
        press.assign(InstrumentValues.NUMBER_VALUE, next);
        control.setGraph(NodeSystem.GraphMode.RECEIVE, "ctrl_press", press.build());
    }
}
