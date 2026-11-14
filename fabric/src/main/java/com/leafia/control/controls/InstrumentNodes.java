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
import com.leafia.control.EditError;
import com.leafia.control.EditPath;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelFormatException;
import com.leafia.control.ValueKey;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;

final class InstrumentNodes {
    private InstrumentNodes() {}

    static void reset(NodeSystem graph, ValueKey<DataValueBoolean> variable, float x, float y) {
        var setter = new NodeSetVar(x, y, graph.parent);
        setter.bindVariable(variable, false).setDefault(new DataValueBoolean(false));
        graph.addNode(setter);
    }

    static float approach(float current, float target, float increment) {
        float delta = target - current;
        float distance = Math.abs(delta);
        if (distance <= increment) return target;
        return distance > 0 ? current + Math.signum(delta) * increment : current;
    }

    static void integerConfig(Control control, ValueKey<DataValueFloat> key, int min, int max) {
        float value = control.getConfig(key).value();
        if (value != Math.rint(value) || value < min || value > max)
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.CONFIGURATION).entry(key.name()),
                    "Invalid instrument " + key.name() + ": " + value);
    }

    static void numberConfig(Control control, ValueKey<DataValueFloat> key, float min, float max) {
        float value = control.getConfig(key).value();
        if (value < min || value > max)
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.CONFIGURATION).entry(key.name()),
                    "Invalid instrument " + key.name() + ": " + value);
    }

    static float finiteState(float value, String name) {
        if (!Float.isFinite(value))
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.ROOT.entry(name),
                    "Non-finite instrument state: " + name);
        return value;
    }
}
