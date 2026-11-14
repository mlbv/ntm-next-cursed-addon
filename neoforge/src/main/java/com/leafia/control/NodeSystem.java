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

import com.leafia.control.nodes.*;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeCancelEvent;
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeIC10;
import com.leafia.control.nodes.NodeInput;
import com.leafia.control.nodes.NodeOutput;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.control.types.DataValueString;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public final class NodeSystem implements BudgetedState {
    public enum GraphMode {
        RECEIVE,
        SEND
    }

    public final Control parent;
    private final List<Node> graphNodes = new ArrayList<>();
    private final List<NodeOutput> outputOperations = new ArrayList<>();
    private final Map<Node, NodeSystem> functionBodies = new LinkedHashMap<>();
    public final List<Node> nodes = Collections.unmodifiableList(graphNodes);
    public final List<NodeOutput> outputNodes = Collections.unmodifiableList(outputOperations);
    public final Map<Node, NodeSystem> subSystems = Collections.unmodifiableMap(functionBodies);
    private final Map<String, DataValue> vars = new LinkedHashMap<>();
    private static final ValueWireCost VARIABLE_STATE_HEADER =
            ValueWireCost.EMPTY_COMPOUND.namedEntry("V");
    private long variableStateHeapBytes = VARIABLE_STATE_HEADER.heapBytes();
    private long variableStateWireBytes = VARIABLE_STATE_HEADER.wireBytes();
    private @Nullable PanelStateLedger stateLedger;
    private final List<PendingEdge> pendingEdges = new ArrayList<>();
    private final EvaluationContext evaluation;
    private BlockEntity savedOwner;
    private GraphMode mode;
    private String eventName;

    private record PendingEdge(NodeConnection<?> target, int source, int output, boolean line) {}

    private record SendResult(boolean allowed, boolean succeeded) {}

    public NodeSystem(Control parent) {
        this.parent = parent;
        evaluation = new EvaluationContext(parent, nodes);
    }

    public NodeSystem(Control parent, GraphMode mode, String event) {
        this(parent);
        configureContext(mode, event);
    }

    public void configureContext(GraphMode mode, String event) {
        if (this.mode == mode && event.equals(eventName)) return;
        requireDetachedDefinition();
        Objects.requireNonNull(mode);
        ControlEvents.definition(event);
        this.mode = mode;
        eventName = event;
        subSystems.values().forEach(nested -> nested.configureContext(mode, event));
    }

    public Map<String, DataValue> eventValues() {
        if (eventName == null) throw new PanelFormatException("Graph has no owning event schema");
        var values = new LinkedHashMap<>(ControlEvent.newEvent(eventName).vars);
        if (mode == GraphMode.SEND)
            values.put(ControlEvents.TO_INDEX.name(), new DataValueFloat(0));
        else {
            values.put(ControlEvents.TAG.name(), new DataValueString(""));
            values.put(ControlEvents.FROM_INDEX.name(), new DataValueFloat(-1));
        }
        return values;
    }

    public List<ValueKey<?>> eventFields() {
        if (eventName == null) throw new PanelFormatException("Graph has no owning event schema");
        var fields = new ArrayList<ValueKey<?>>(ControlEvents.definition(eventName).fields());
        if (mode == GraphMode.SEND) fields.add(ControlEvents.TO_INDEX);
        else {
            fields.add(ControlEvents.TAG);
            fields.add(ControlEvents.FROM_INDEX);
        }
        return List.copyOf(fields);
    }

    public void setVar(String name, DataValue value) {
        if (name.isBlank() || name.length() > PanelLimits.MAX_KEY_LENGTH)
            throw new DataValueFormatException("Invalid graph variable name");
        var previous = vars.get(name);
        if (previous != null && !ValueType.of(previous).accepts(value))
            throw new DataValueFormatException("Graph variable kind changed: " + name);
        if (value.equals(previous)) return;
        if (previous == null && vars.size() >= PanelLimits.MAX_VARIABLES)
            throw new DataValueFormatException("Graph variable count exceeds its limit");
        var previousCost = runtimeStateCost();
        var proposed =
                previousCost
                        .plus(PanelWireBudget.valueEntry(name, value))
                        .minus(
                                previous == null
                                        ? ValueWireCost.ZERO
                                        : PanelWireBudget.valueEntry(name, previous));
        if (stateLedger == null) PanelStateLedger.requireIndividual(proposed);
        else stateLedger.replaceCost(previousCost, proposed);
        vars.put(name, value);
        variableStateHeapBytes = proposed.heapBytes();
        variableStateWireBytes = proposed.wireBytes();
        savedStateChanged();
    }

    public DataValue getVar(String name) {
        var value = vars.get(name);
        if (value == null) throw new PanelFormatException("Unknown graph variable: " + name);
        return value;
    }

    @Override
    public ValueWireCost runtimeStateCost() {
        return new ValueWireCost(variableStateHeapBytes, variableStateWireBytes);
    }

    @Override
    public void bindStateLedger(@Nullable PanelStateLedger ledger) {
        if (stateLedger == ledger) return;
        var cost = runtimeStateCost();
        if (ledger != null) ledger.addCost(cost);
        if (stateLedger != null) stateLedger.releaseCost(cost);
        stateLedger = ledger;
    }

    public void bindOwner(BlockEntity owner) {
        savedOwner = owner;
        nodes.forEach(node -> node.bindOwner(owner));
        subSystems.values().forEach(system -> system.bindOwner(owner));
    }

    private void savedStateChanged() {
        if (savedOwner != null) savedOwner.getLevel().blockEntityChanged(savedOwner.getBlockPos());
    }

    public void regenerateIds() {
        requireDetachedDefinition();
        for (var node : nodes) node.setId(UUID.randomUUID());
        subSystems.values().forEach(NodeSystem::regenerateIds);
    }

    public void addNode(Node node) {
        requireDetachedDefinition();
        node.requireDetachedDefinition();
        if (nodes.contains(node))
            throw new IllegalArgumentException("Node already belongs to this graph");
        if (graphNodes.size() >= PanelLimits.MAX_NODES)
            throw new PanelFormatException("Graph node limit reached");
        graphNodes.add(node);
        node.attachEvaluationContext(evaluation);
        if (node instanceof NodeFunction) {
            var nested = new NodeSystem(parent);
            if (eventName != null) nested.configureContext(mode, eventName);
            functionBodies.put(node, nested);
            nested.bindOwner(savedOwner);
        }
        if (node instanceof NodeOutput output) outputOperations.add(output);
        node.bindOwner(savedOwner);
        savedStateChanged();
    }

    public void removeNode(Node node) {
        requireDetachedDefinition();
        for (var present : nodes)
            for (var input : present.inputs)
                if (input.sourceNode() == node) PortEdits.disconnect(input);
        if (!graphNodes.remove(node)) return;
        outputOperations.remove(node);
        var nested = functionBodies.remove(node);
        if (nested != null) nested.bindOwner(null);
        node.bindOwner(null);
        node.attachEvaluationContext(null);
        evaluation.markGraphDirty();
        savedStateChanged();
    }

    public void replaceFunctionBody(NodeFunction function, NodeSystem body) {
        requireDetachedDefinition();
        if (!graphNodes.contains(function) || body.parent != parent)
            throw new IllegalArgumentException("Function body belongs to another graph");
        body.requireDetachedDefinition();
        var previous = functionBodies.put(function, body);
        if (previous != null) previous.bindOwner(null);
        if (eventName != null) body.configureContext(mode, eventName);
        body.bindOwner(savedOwner);
        savedStateChanged();
    }

    public void reorderNodes(List<Node> order) {
        requireDetachedDefinition();
        if (order.size() != graphNodes.size())
            throw new PanelFormatException("Node order is not an exact graph permutation");
        var remaining = Collections.newSetFromMap(new IdentityHashMap<Node, Boolean>());
        remaining.addAll(graphNodes);
        for (var node : order)
            if (!remaining.remove(node))
                throw new PanelFormatException(
                        "Node order contains a duplicate or foreign identity");
        if (!remaining.isEmpty())
            throw new PanelFormatException("Node order omits a graph identity");
        if (graphNodes.equals(order)) return;
        var replacement = List.copyOf(order);
        graphNodes.clear();
        graphNodes.addAll(replacement);
        outputOperations.clear();
        for (var node : graphNodes)
            if (node instanceof NodeOutput output) outputOperations.add(output);
        evaluation.markGraphDirty();
        savedStateChanged();
    }

    public void requireDetachedDefinition() {
        if (stateLedger != null)
            throw new IllegalStateException("Attached graph topology is immutable");
        parent.requireDetachedDefinition();
    }

    public void compileEvaluationPlan() {
        evaluation.compilePlan();
    }

    public void resetCachedValues() {
        evaluation.beginEvent();
    }

    public void receiveEvent(ControlPanel panel, Control control, ControlEvent event) {
        configureContext(GraphMode.RECEIVE, event.name);
        receiveEvent(panel, control, event, "receive/" + event.name);
    }

    private boolean receiveEvent(
            ControlPanel panel, Control control, ControlEvent event, String graph) {
        long startedRevision = control.runtimeProblemRevision();
        var frame = evaluation.pushEvent();
        try {
            boolean succeeded = true;
            for (var node : nodes)
                if (node instanceof NodeInput input) input.setOutputFromVars(event.vars);
            for (var node : nodes) {
                if (!(node instanceof NodeFunction function)) continue;
                try {
                    if (function.enabled())
                        succeeded &=
                                subSystems
                                        .get(node)
                                        .receiveEvent(
                                                panel, control, event, graph + "/" + node.id());
                } catch (GraphEvaluationException problem) {
                    control.reportRuntimeProblem(problem.nodeId(), graph, event.name, -1, problem);
                    succeeded = false;
                } catch (EndpointRefusalException refusal) {
                    control.reportRuntimeProblem(
                            refusal.nodeId() == null ? node.id() : refusal.nodeId(),
                            graph,
                            event.name,
                            -1,
                            refusal);
                    succeeded = false;
                }
            }
            for (var output : outputNodes) {
                try {
                    output.doOutput(panel.parent, control.sendNodeMap, control.taggedLinks);
                } catch (GraphEvaluationException problem) {
                    control.reportRuntimeProblem(problem.nodeId(), graph, event.name, -1, problem);
                    succeeded = false;
                } catch (DataValueFormatException invalid) {
                    control.reportRuntimeProblem(
                            output.id(),
                            graph,
                            event.name,
                            -1,
                            new GraphEvaluationException(
                                    output.id(), ControlProblem.INVALID_VALUE, output.type()));
                    succeeded = false;
                } catch (EndpointRefusalException refusal) {
                    control.reportRuntimeProblem(
                            refusal.nodeId() == null ? output.id() : refusal.nodeId(),
                            graph,
                            event.name,
                            -1,
                            refusal);
                    succeeded = false;
                }
            }
            if (succeeded) control.runtimeGraphSucceeded(graph, -1, startedRevision);
            return succeeded;

        } finally {
            evaluation.popEvent(frame);
        }
    }

    public boolean executeSend(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links,
            ControlEvent event,
            int receiverIndex) {
        configureContext(GraphMode.SEND, event.name);
        return executeSend(from, sendNodeMap, links, event, receiverIndex, "send/" + event.name)
                .allowed();
    }

    private SendResult executeSend(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links,
            ControlEvent event,
            int receiverIndex,
            String graph) {
        long startedRevision = parent.runtimeProblemRevision();
        var frame = evaluation.pushEvent();
        try {
            boolean allowed = true, succeeded = true;
            for (var node : nodes)
                if (node instanceof NodeInput input)
                    input.prepareSendValues(event.vars, receiverIndex);
            for (var node : nodes) {
                try {
                    if (node instanceof NodeFunction function) {
                        if (function.enabled()) {
                            var result =
                                    subSystems
                                            .get(node)
                                            .executeSend(
                                                    from,
                                                    sendNodeMap,
                                                    links,
                                                    event,
                                                    receiverIndex,
                                                    graph + "/" + node.id());
                            succeeded &= result.succeeded();
                            if (!result.allowed()) {
                                allowed = false;
                                break;
                            }
                        }
                    } else if (node instanceof NodeOutput output) {
                        boolean result = output.doOutput(from, sendNodeMap, links);
                        if (output instanceof NodeCancelEvent && !result) {
                            allowed = false;
                            break;
                        }
                    }
                } catch (GraphEvaluationException problem) {
                    parent.reportRuntimeProblem(
                            problem.nodeId(), graph, event.name, receiverIndex, problem);
                    succeeded = false;
                    if (node instanceof NodeCancelEvent) {
                        allowed = false;
                        break;
                    }
                } catch (DataValueFormatException invalid) {
                    parent.reportRuntimeProblem(
                            node.id(),
                            graph,
                            event.name,
                            receiverIndex,
                            new GraphEvaluationException(
                                    node.id(), ControlProblem.INVALID_VALUE, node.type()));
                    succeeded = false;
                    if (node instanceof NodeCancelEvent) {
                        allowed = false;
                        break;
                    }
                } catch (EndpointRefusalException refusal) {
                    parent.reportRuntimeProblem(
                            refusal.nodeId() == null ? node.id() : refusal.nodeId(),
                            graph,
                            event.name,
                            receiverIndex,
                            refusal);
                    succeeded = false;
                }
            }
            if (succeeded) parent.runtimeGraphSucceeded(graph, receiverIndex, startedRevision);
            return new SendResult(allowed, succeeded);

        } finally {
            evaluation.popEvent(frame);
        }
    }

    public void connectAfterLoad(NodeConnection<?> port, int source, int output, boolean line) {
        pendingEdges.add(new PendingEdge(port, source, output, line));
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        var serialized = new CompoundTag();
        for (int index = 0; index < nodes.size(); index++) {
            var node = nodes.get(index);
            var data = node.writeToNBT(new CompoundTag(), this);
            if (node instanceof NodeFunction)
                data.put("SS", subSystems.get(node).writeToNBT(new CompoundTag()));
            serialized.put("n" + index, data);
        }
        tag.put("N", serialized);
        var variables = new CompoundTag();
        vars.forEach((name, value) -> variables.put(name, value.writeToNBT()));
        tag.put("V", variables);
        return tag;
    }

    public void readFromNBT(CompoundTag tag) {
        readFromNBT(tag, new PanelReadBudget());
    }

    public void readFromNBT(CompoundTag tag, PanelReadBudget budget) {
        readFromNBT(tag, 0, budget);
    }

    private void readFromNBT(CompoundTag tag, int depth, PanelReadBudget budget) {
        requireDetachedDefinition();
        if (stateLedger != null)
            throw new IllegalStateException("Cannot load persisted data into an attached graph");
        if (depth > PanelLimits.MAX_GRAPH_DEPTH)
            throw new PanelFormatException(
                    "Function nesting exceeds " + PanelLimits.MAX_GRAPH_DEPTH);
        bindOwner(null);
        graphNodes.clear();
        outputOperations.clear();
        functionBodies.clear();
        vars.clear();
        pendingEdges.clear();
        evaluation.markGraphDirty();
        var serialized = PanelTagRead.compound(tag, "N");
        budget.nodes(serialized.size());
        for (int index = 0; index < serialized.size(); index++) {
            var data = PanelTagRead.compound(serialized, "n" + index);
            var node = Node.nodeFromNBT(data, this);
            addNode(node);
            if (node instanceof NodeFunction)
                subSystems
                        .get(node)
                        .readFromNBT(PanelTagRead.compound(data, "SS"), depth + 1, budget);
        }
        for (int index = 0; index < nodes.size(); index++) {
            var node = nodes.get(index);
            node.readFromNBT(serialized.getCompound("n" + index).orElseThrow(), this);
            if (node instanceof NodeIC10 ic10) budget.program(ic10.program.sourceByteLength());
        }
        for (var edge : pendingEdges)
            PortEdits.connect(edge.target(), nodes.get(edge.source()), edge.output(), edge.line());
        pendingEdges.clear();
        compileEvaluationPlan();
        var variables = PanelTagRead.compound(tag, "V");
        var loadedVariables = Control.readDataMap(variables);
        var loadedCost = VARIABLE_STATE_HEADER.plus(PanelWireBudget.valueEntries(loadedVariables));
        try {
            PanelStateLedger.requireIndividual(loadedCost);
        } catch (EndpointRefusalException refused) {
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.VARIABLES),
                    "Saved graph variables exceed the persisted-state budget",
                    refused);
        }
        vars.putAll(loadedVariables);
        variableStateHeapBytes = loadedCost.heapBytes();
        variableStateWireBytes = loadedCost.wireBytes();
    }
}
