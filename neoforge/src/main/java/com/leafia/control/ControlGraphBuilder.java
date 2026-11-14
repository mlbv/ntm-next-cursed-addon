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
import com.leafia.control.nodes.NodeBoolean;
import com.leafia.control.nodes.NodeBuffer;
import com.leafia.control.nodes.NodeConditional;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeInput;
import com.leafia.control.nodes.NodeMath;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ControlGraphBuilder {
    private static final float GAP = 16;

    private final Control control;
    private final NodeSystem graph;
    private final Map<Node, Integer> layers = new IdentityHashMap<>();
    private final Map<String, OutputPort<DataValueBoolean>> booleanVariables =
            new LinkedHashMap<>();
    private final Map<String, OutputPort<DataValueFloat>> numberVariables = new LinkedHashMap<>();
    private NodeInput eventInput;
    private boolean built;

    public ControlGraphBuilder(Control control, String event) {
        this.control = control;
        graph = new NodeSystem(control, NodeSystem.GraphMode.RECEIVE, event);
    }

    public OutputPort<DataValueBoolean> variable(ValueKey<DataValueBoolean> key) {
        requireOpen();
        var previous = booleanVariables.get(key.name());
        if (previous != null) return previous;
        var node = new NodeGetVar(0, 0, control);
        var value = node.bindVariable(key, false);
        add(node, 0);
        booleanVariables.put(key.name(), value);
        return value;
    }

    public OutputPort<DataValueFloat> number(ValueKey<DataValueFloat> key) {
        requireOpen();
        var previous = numberVariables.get(key.name());
        if (previous != null) return previous;
        var node = new NodeGetVar(0, 0, control);
        var value = node.bindVariable(key, false);
        add(node, 0);
        numberVariables.put(key.name(), value);
        return value;
    }

    public OutputPort<DataValueFloat> chooseNumber(
            OutputPort<DataValueBoolean> condition, float whenTrue, float whenFalse) {
        var node = new NodeConditional(0, 0);
        var ports = node.bindValue(ValueType.NUMBER, new DataValueFloat(0));
        add(node, layer(condition) + 1);
        ports.enable().connect(condition);
        ports.input().setDefault(new DataValueFloat(whenTrue));
        ports.otherwise().setDefault(new DataValueFloat(whenFalse));
        return ports.output();
    }

    public OutputPort<DataValueFloat> addClamp(
            OutputPort<DataValueFloat> value,
            OutputPort<DataValueFloat> delta,
            float minimum,
            float maximum) {
        var node = new NodeMath(0, 0).setData(NodeMath.Operation.ADD_CLAMP);
        add(node, Math.max(layer(value), layer(delta)) + 1);
        node.operand(0).connect(value);
        node.operand(1).connect(delta);
        node.operand(2).setDefault(new DataValueFloat(minimum));
        node.operand(3).setDefault(new DataValueFloat(maximum));
        return node.result();
    }

    public OutputPort<DataValueBoolean> event(ValueKey<DataValueBoolean> key) {
        requireOpen();
        if (eventInput == null) {
            eventInput = new NodeInput(0, 0, "Event Data").setSchema(graph.eventFields());
            add(eventInput, 0);
        }
        return eventInput.output(key);
    }

    public OutputPort<DataValueBoolean> not(OutputPort<DataValueBoolean> value) {
        var node = new NodeBoolean(0, 0).setData(NodeBoolean.BoolOperation.NOT);
        add(node, layer(value) + 1);
        node.operand(0).connect(value);
        return node.result();
    }

    public OutputPort<DataValueBoolean> and(
            OutputPort<DataValueBoolean> first, OutputPort<DataValueBoolean> second) {
        return binary(NodeBoolean.BoolOperation.AND, first, second);
    }

    public OutputPort<DataValueBoolean> or(
            OutputPort<DataValueBoolean> first, OutputPort<DataValueBoolean> second) {
        return binary(NodeBoolean.BoolOperation.OR, first, second);
    }

    public OutputPort<DataValueBoolean> xor(
            OutputPort<DataValueBoolean> first, OutputPort<DataValueBoolean> second) {
        return binary(NodeBoolean.BoolOperation.XOR, first, second);
    }

    private OutputPort<DataValueBoolean> binary(
            NodeBoolean.BoolOperation operation,
            OutputPort<DataValueBoolean> first,
            OutputPort<DataValueBoolean> second) {
        var node = new NodeBoolean(0, 0).setData(operation);
        add(node, Math.max(layer(first), layer(second)) + 1);
        node.operand(0).connect(first);
        node.operand(1).connect(second);
        return node.result();
    }

    public OutputPort<DataValueBoolean> buffer(OutputPort<DataValueBoolean> value, int delay) {
        if (delay < 0) throw new IllegalArgumentException("Negative buffer delay");
        var node = new NodeBuffer(0, 0);
        add(node, layer(value) + 1);
        node.booleanInput().connect(value);
        node.delay().setDefault(new DataValueFloat(delay));
        return node.booleanOutput();
    }

    public <T extends DataValue> void assign(ValueKey<T> key, OutputPort<T> value) {
        var node = assignment(layer(value) + 1);
        node.bindVariable(key, false).connect(value);
    }

    public <T extends DataValue> void assignWhen(
            ValueKey<T> key, OutputPort<DataValueBoolean> guard, T literal) {
        var node = assignment(layer(guard) + 1);
        node.bindVariable(key, false).setDefault(literal);
        node.setGuarded(true);
        node.when().connect(guard);
    }

    private NodeSetVar assignment(int layer) {
        var node = new NodeSetVar(0, 0, control);
        add(node, layer);
        return node;
    }

    public NodeSystem build() {
        requireOpen();
        float columnWidth = 0;
        for (var node : graph.nodes) {
            var bounds = node.getExtendedBoundingBox();
            columnWidth = Math.max(columnWidth, bounds[2] - bounds[0]);
        }
        var nextRow = new HashMap<Integer, Float>();
        for (var node : graph.nodes) {
            int layer = layers.get(node);
            float y = nextRow.getOrDefault(layer, GAP);
            var bounds = node.getBoundingBox();
            node.setPosition(GAP + layer * (columnWidth + GAP), y);
            nextRow.put(layer, y + bounds[3] - bounds[1] + GAP);
        }
        graph.compileEvaluationPlan();
        built = true;
        return graph;
    }

    private int layer(OutputPort<?> value) {
        return layers.get(value.parent);
    }

    private void add(Node node, int layer) {
        requireOpen();
        graph.addNode(node);
        layers.put(node, layer);
    }

    private void requireOpen() {
        if (built) throw new IllegalStateException("Default graph has already been built");
    }
}
