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

package com.leafia.control.nodes;

import com.leafia.control.ControlProblem;
import com.leafia.control.InputPort;
import com.leafia.control.OutputPort;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueString;

public class NodeCompositeRead extends TypedValueNode {
    private record Ports<T extends DataValue>(
            InputPort<DataValueComposite> signal,
            InputPort<DataValueString> key,
            OutputPort<T> output) {}

    private Ports<?> ports;

    public NodeCompositeRead(float x, float y) {
        super(x, y, new DataValueString(""));
        editorElements = 1;
        initializeValuePorts();
    }

    @Override
    protected <T extends DataValue> void rebuildValuePorts(ValuePrototype<T> selected) {
        ports =
                new Ports<>(
                        input("Signal", ValueType.COMPOSITE, new DataValueComposite()),
                        input("Key", ValueType.STRING, new DataValueString("")),
                        selected.output(this, "Value"));
    }

    @Override
    public String type() {
        return "composite_read";
    }

    @Override
    protected void compute() {
        read(ports);
    }

    private <T extends DataValue> void read(Ports<T> state) {
        DataValueComposite signal = state.signal().read();
        String key = state.key().read().value();
        DataValue value =
                signal.find(key).orElseThrow(() -> fault(ControlProblem.MISSING_KEY, key));
        if (!state.output().valueType.accepts(value))
            throw fault(ControlProblem.TYPE_MISMATCH, key);
        state.output().publish(state.output().valueType.check(value));
    }
}
