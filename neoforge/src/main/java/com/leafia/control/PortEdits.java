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

package com.leafia.control;

import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValue;
import org.jspecify.annotations.Nullable;

public final class PortEdits {
    private PortEdits() {}

    public static void setDefault(NodeConnection<?> port, DataValue value) {
        if (!(port instanceof InputPort<?> input))
            throw new PanelFormatException("Only inputs have editable defaults");
        setCaptured(input, value);
    }

    private static <T extends DataValue> void setCaptured(InputPort<T> port, DataValue value) {
        port.setDefault(port.valueType.check(value));
    }

    public static void connect(NodeConnection<?> target, Node source, int output, boolean line) {
        if (!(target instanceof InputPort<?> input))
            throw new PanelFormatException("Only inputs can connect to an output");
        if (output < 0 || output >= source.outputs.size())
            throw new PanelFormatException("Missing source output " + output);
        input.connectChecked((OutputPort<?>) source.outputs.get(output), line);
    }

    public static @Nullable NodeConnection<?> currentPort(NodeConnection<?> previous) {
        var declarations = previous.isInput ? previous.parent.inputs : previous.parent.outputs;
        if (previous.index >= 0
                && previous.index < declarations.size()
                && declarations.get(previous.index) == previous) return previous;
        NodeConnection<?> named = null;
        for (var port : declarations)
            if (port.name.equals(previous.name)) {
                if (named != null)
                    throw new PanelFormatException("Ambiguous semantic port: " + previous.name);
                named = port;
            }
        return named;
    }

    public static void reconcileOutputs(NodeSystem system, Node producer) {
        for (var node : system.nodes)
            for (var declared : node.inputs) {
                var input = (InputPort<?>) declared;
                var previous = input.sourcePort();
                if (previous == null || previous.parent != producer) continue;
                var replacement = (OutputPort<?>) currentPort(previous);
                if (replacement != null
                        && replacement != previous
                        && input.accepts(replacement.valueType))
                    input.connectChecked(replacement, input.drawsLine());
            }
    }

    public static NodeConnection<?> disconnect(NodeConnection<?> target) {
        return target instanceof InputPort<?> input ? input.disconnect() : null;
    }
}
