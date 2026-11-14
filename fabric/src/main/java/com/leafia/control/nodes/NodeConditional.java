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

import com.leafia.control.InputPort;
import com.leafia.control.OutputPort;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;

public class NodeConditional extends TypedValueNode {
    public record Binding<T extends DataValue>(
            TruthInputPort enable,
            InputPort<T> input,
            InputPort<T> otherwise,
            OutputPort<T> output) {
        T selected() {
            return enable.read().value() ? input.read() : otherwise.read();
        }
    }

    private Binding<?> ports;

    public NodeConditional(float x, float y) {
        super(x, y, new DataValueFloat(0));
        editorElements = 1;
        initializeValuePorts();
    }

    @Override
    protected <T extends DataValue> void rebuildValuePorts(ValuePrototype<T> selected) {
        ports =
                new Binding<>(
                        inputTruth("Enable", false),
                        selected.input(this, "Input"),
                        selected.input(this, "Default"),
                        selected.output(this, "Output"));
    }

    public <T extends DataValue> Binding<T> bindValue(ValueType<T> type, T initial) {
        return bindValuePrototype(
                new ValuePrototype<>(type, initial),
                selected -> {
                    Binding<T> binding =
                            new Binding<>(
                                    inputTruth("Enable", false),
                                    selected.input(this, "Input"),
                                    selected.input(this, "Default"),
                                    selected.output(this, "Output"));
                    ports = binding;
                    return binding;
                });
    }

    @Override
    public String type() {
        return "conditional";
    }

    @Override
    protected void compute() {
        publishSelected(ports);
    }

    private static <T extends DataValue> void publishSelected(Binding<T> state) {
        state.output().publish(state.selected());
    }
}
