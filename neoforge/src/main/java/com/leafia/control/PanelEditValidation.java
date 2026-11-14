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
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.types.DataValue;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public final class PanelEditValidation {
    private PanelEditValidation() {}

    public static void validateGeometryAndLayout(ControlPanel panel) {
        if (!Float.isFinite(panel.height())
                || !Float.isFinite(panel.angle())
                || !offset(panel.aOffset())
                || !offset(panel.bOffset())
                || !offset(panel.cOffset())
                || !offset(panel.dOffset())
                || panel.height() < 0
                || panel.height() > 1
                || Math.abs(panel.angle()) > (float) Math.toRadians(45)
                || panel.aOffset() + panel.cOffset() >= 1
                || panel.bOffset() + panel.dOffset() >= 1) {
            throw new PanelFormatException(
                    EditError.INVALID_GEOMETRY,
                    EditPath.of(EditPath.Field.GEOMETRY),
                    "Invalid control panel geometry");
        }
        var h0 = ControlPanel.getSlopeHeightFromZ(panel.aOffset(), panel.height(), -panel.angle());
        var h1 =
                ControlPanel.getSlopeHeightFromZ(
                        1 - panel.cOffset(), panel.height(), -panel.angle());
        if (Math.min(h0, h1) < -0.01 || Math.max(h0, h1) > 1)
            throw new PanelFormatException(
                    EditError.INVALID_GEOMETRY,
                    EditPath.of(EditPath.Field.GEOMETRY),
                    "Panel slope leaves its block");
        if (panel.controls.size() > PanelLimits.MAX_CONTROLS) throw limit(EditPath.Field.CONTROLS);
        PanelLayout.validate(panel);
    }

    public static void validate(ControlPanel panel) {
        validateGeometryAndLayout(panel);
        if (panel.globalVars.size() > PanelLimits.MAX_VARIABLES)
            throw limit(EditPath.Field.VARIABLES);
        var state = new State();
        for (var control : panel.controls) {
            if (!state.ids.add(control.id())
                    || !Float.isFinite(control.posX())
                    || !Float.isFinite(control.posY())) {
                throw invalid("Invalid or duplicate panel control " + control.id());
            }
            if (control.taggedLinks.size() > PanelLimits.MAX_LINKS
                    || control.vars.size() > PanelLimits.MAX_VARIABLES) {
                throw limit(
                        control.taggedLinks.size() > PanelLimits.MAX_LINKS
                                ? EditPath.Field.LINKS
                                : EditPath.Field.VARIABLES);
            }
            if (!control.vars.keySet().containsAll(control.customVarNames))
                throw invalid("Custom variable has no value");
            for (var event : control.sendNodeMap.entrySet()) {
                registeredEvent(event.getKey());
                graph(event.getValue(), 0, state);
            }
            for (var event : control.receiveNodeMap.entrySet()) {
                registeredEvent(event.getKey());
                graph(event.getValue(), 0, state);
            }
        }
        panel.validateRuntimeBudget();
    }

    private static void graph(NodeSystem graph, int depth, State state) {
        if (depth > PanelLimits.MAX_GRAPH_DEPTH) throw limit(EditPath.Field.NODES);
        state.nodes += graph.nodes.size();
        if (state.nodes > PanelLimits.MAX_NODES) throw limit(EditPath.Field.NODES);
        var members = new HashSet<>(graph.nodes);
        for (var node : graph.nodes) {
            if (!state.ids.add(node.id())
                    || !Float.isFinite(node.posX())
                    || !Float.isFinite(node.posY())
                    || node.inputs.size() > PanelLimits.MAX_PORTS
                    || node.outputs.size() > PanelLimits.MAX_PORTS) {
                throw invalid("Invalid or duplicate panel node " + node.id());
            }
            validateEditorBounds(node);
            validateVariableReference(node, graph.parent);
            for (var declared : node.inputs) validateConnection((InputPort<?>) declared, members);
            if (node instanceof NodeFunction) {
                if (!graph.subSystems.containsKey(node)) throw invalid("Function has no body");
                graph(graph.subSystems.get(node), depth + 1, state);
            } else if (graph.subSystems.containsKey(node))
                throw invalid("Only functions own graph bodies");
        }
        if (!members.containsAll(graph.subSystems.keySet())) throw invalid("Orphan function graph");
    }

    static void requireVariableChanges(
            ControlPanel panel,
            @Nullable Control local,
            Map<String, DataValue> previous,
            Map<String, DataValue> replacement) {
        if (!panel.definitionBound()) return;
        for (var entry : previous.entrySet()) {
            var value = replacement.get(entry.getKey());
            if (value == null || !ValueType.of(entry.getValue()).accepts(value))
                requireVariableChange(panel, local, entry.getKey(), value);
        }
    }

    static void requireVariableChange(
            ControlPanel panel,
            @Nullable Control local,
            String name,
            @Nullable DataValue replacement) {
        if (!panel.definitionBound()) return;
        if (local != null) {
            if (panel.controls.contains(local))
                requireVariableChange(local, false, name, replacement);
        } else
            for (var owner : panel.controls) requireVariableChange(owner, true, name, replacement);
    }

    private static void requireVariableChange(
            Control owner, boolean global, String name, @Nullable DataValue replacement) {
        for (var graph : owner.sendNodeMap.values())
            requireVariableChange(graph, global, name, replacement);
        for (var graph : owner.receiveNodeMap.values())
            requireVariableChange(graph, global, name, replacement);
    }

    private static void requireVariableChange(
            NodeSystem graph, boolean global, String name, @Nullable DataValue replacement) {
        for (var node : graph.nodes) {
            if (node instanceof NodeGetVar getter
                    && getter.global() == global
                    && getter.variableName().equals(name))
                requireReferenceValue(node, name, getter.outputs.getFirst().valueType, replacement);
            else if (node instanceof NodeSetVar setter
                    && setter.global() == global
                    && setter.variableName().equals(name))
                requireReferenceValue(node, name, setter.inputs.getFirst().valueType, replacement);
        }
        for (var nested : graph.subSystems.values())
            requireVariableChange(nested, global, name, replacement);
    }

    private static void validateVariableReference(Node node, Control owner) {
        if (node instanceof NodeGetVar getter && !getter.variableName().isEmpty())
            requireReferenceValue(
                    node,
                    getter.variableName(),
                    getter.outputs.getFirst().valueType,
                    (getter.global() ? owner.panel.globalVars : owner.vars)
                            .get(getter.variableName()));
        else if (node instanceof NodeSetVar setter && !setter.variableName().isEmpty())
            requireReferenceValue(
                    node,
                    setter.variableName(),
                    setter.inputs.getFirst().valueType,
                    (setter.global() ? owner.panel.globalVars : owner.vars)
                            .get(setter.variableName()));
    }

    private static void requireReferenceValue(
            Node node, String name, ValueType<?> expected, @Nullable DataValue value) {
        if (value == null
                || !expected.accepts(ValueType.of(value))
                || !ValueType.of(value).accepts(expected))
            throw new PanelFormatException(
                    EditError.INVALID_GRAPH,
                    EditPath.of(EditPath.Field.NODES)
                            .entry(node.id().toString())
                            .member(EditPath.Field.VARIABLES)
                            .entry(name),
                    "A typed graph requires this variable declaration: " + name);
    }

    static void validateEditorBounds(Node node) {
        var bounds = node.getBoundingBox();
        if (!Float.isFinite(bounds[0])
                || !Float.isFinite(bounds[1])
                || !Float.isFinite(bounds[2])
                || !Float.isFinite(bounds[3])
                || bounds[0] >= bounds[2]
                || bounds[1] >= bounds[3]) {
            throw new PanelFormatException(
                    EditError.INVALID_GRAPH,
                    EditPath.of(EditPath.Field.NODES).entry(node.id().toString()),
                    "Node editor rectangle has no finite positive area");
        }
    }

    static void validateConnection(InputPort<?> input, Set<Node> members) {
        var source = input.sourcePort();
        if (source == null) return;
        var path =
                EditPath.of(EditPath.Field.NODES)
                        .entry(input.parent.id().toString())
                        .member(EditPath.Field.INPUTS)
                        .element(input.index);
        if (!members.contains(source.parent)
                || source.index < 0
                || source.index >= source.parent.outputs.size()
                || source.parent.outputs.get(source.index) != source) {
            throw new PanelFormatException(
                    EditError.INVALID_GRAPH,
                    path,
                    "Connection leaves its graph or refers to a retired output");
        }
        if (!input.accepts(source.valueType))
            throw new PanelFormatException(
                    EditError.INCOMPATIBLE_PORT, path, "Input does not accept source port type");
    }

    private static boolean offset(float value) {
        return Float.isFinite(value) && value >= 0 && value <= 1;
    }

    private static void registeredEvent(String event) {
        try {
            ControlEvent.getRegisteredEvent(event);
        } catch (IllegalArgumentException invalid) {
            throw new PanelFormatException("Unknown panel event " + event, invalid);
        }
    }

    private static PanelFormatException invalid(String message) {
        return new PanelFormatException(
                EditError.INVALID_GRAPH, EditPath.of(EditPath.Field.NODES), message);
    }

    private static PanelFormatException limit(EditPath.Field field) {
        return new PanelFormatException(
                EditError.LIMIT_EXCEEDED, EditPath.of(field), "Panel resource limit exceeded");
    }

    private static final class State {
        private final Set<UUID> ids = new HashSet<>();
        private int nodes;
    }
}
