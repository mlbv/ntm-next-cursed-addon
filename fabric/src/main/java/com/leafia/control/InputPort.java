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

public non-sealed class InputPort<T extends DataValue> extends NodeConnection<T> {
    private OutputPort<?> source;
    private boolean line;

    public InputPort(String name, Node parent, int index, ValueType<T> type, T initial) {
        super(name, parent, index, true, type, initial);
    }

    public boolean accepts(ValueType<?> source) {
        return valueType.accepts(source);
    }

    public final void setDefault(T value) {
        updateDefault(valueType.check(value));
    }

    public final InputPort<T> connect(OutputPort<? extends T> source) {
        connectChecked(source, true);
        return this;
    }

    final void connectChecked(OutputPort<?> source, boolean line) {
        parent.requireDetachedDefinition();
        if (!accepts(source.valueType))
            throw new PanelFormatException(
                    "Incompatible wire "
                            + source.valueType
                            + " -> "
                            + valueType
                            + " at "
                            + parent.id()
                            + "/"
                            + name);
        boolean changed = this.source != source || this.line != line;
        this.source = source;
        this.line = line;
        if (changed) parent.connectionChanged();
    }

    public final OutputPort<?> disconnect() {
        parent.requireDetachedDefinition();
        var previous = source;
        if (previous != null) {
            source = null;
            line = false;
            parent.connectionChanged();
        }
        return previous;
    }

    public final OutputPort<?> sourcePort() {
        return source;
    }

    @Override
    public final Node sourceNode() {
        return source == null ? null : source.parent;
    }

    @Override
    public final int sourceIndex() {
        return source == null ? -1 : source.index;
    }

    @Override
    public final boolean drawsLine() {
        return line;
    }

    protected T adapt(DataValue value) {
        if (!valueType.accepts(value))
            throw new GraphEvaluationException(
                    parent.id(),
                    ControlProblem.TYPE_MISMATCH,
                    name + " [" + valueType + ", " + value.getType().id() + "]");
        return valueType.check(value);
    }

    public final T read() {
        return source == null ? defaultValue() : adapt(source.parent.evaluate(source.index));
    }

    public final T readFresh() {
        parent.beginQuery();
        return read();
    }
}
