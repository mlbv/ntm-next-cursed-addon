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

package com.leafia.client.gui;

import com.leafia.control.*;
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditPath;
import com.leafia.control.InputPort;
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem.GraphMode;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PortEdits;
import com.leafia.control.ValueKey;
import com.leafia.control.editor.NodeCatalog;
import com.leafia.control.nodes.*;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeEventBroadcast;
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeInput;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFormatException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

final class NodeClipboard {
    record PasteResult(List<Node> nodes, EditOutcome outcome) {
        PasteResult {
            nodes = List.copyOf(nodes);
        }
    }

    private record Origin(UUID session, UUID control, String graph) {}

    private record ExternalEdge(
            UUID target,
            int input,
            String inputName,
            DataValue defaultValue,
            UUID source,
            int output,
            String outputName,
            boolean line) {}

    private record Move(
            UUID session,
            UUID control,
            String graph,
            List<UUID> order,
            Set<UUID> ids,
            List<ExternalEdge> edges) {
        Move {
            order = List.copyOf(order);
            ids = Set.copyOf(ids);
            edges = List.copyOf(edges);
        }
    }

    private record Selection(
            PanelEditTransaction.Graph definition,
            float anchorX,
            float anchorY,
            @Nullable Move move) {}

    private record Connection(NodeConnection<?> target, Node source, int output, boolean line) {}

    private static @Nullable Selection clipboard;

    private NodeClipboard() {}

    static EditOutcome copy(NodeSystem system, Set<Node> selected) {
        return capture(system, selected, null, null);
    }

    static EditOutcome copy(NodeCatalog.Context context, Set<Node> selected) {
        return capture(context.system(), selected, null, context);
    }

    static EditOutcome cut(
            NodeCatalog.Context context, Set<Node> selected, UUID session, String graph) {
        return capture(
                context.system(),
                selected,
                new Origin(session, context.system().parent.id(), graph),
                context);
    }

    private static EditOutcome capture(
            NodeSystem system,
            Set<Node> selected,
            @Nullable Origin origin,
            NodeCatalog.@Nullable Context context) {
        try {
            var indices = new HashMap<Integer, Integer>();
            float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
            for (int index = 0; index < system.nodes.size(); index++) {
                var node = system.nodes.get(index);
                if (selected.contains(node)) {
                    indices.put(index, indices.size());
                    minX = Math.min(minX, node.posX());
                    minY = Math.min(minY, node.posY());
                }
            }
            if (indices.isEmpty()) return EditOutcome.SUCCESS;
            var all = PanelEditTransaction.captureGraphDefinition(system);
            var nodes = new ArrayList<PanelEditTransaction.NodeSpec>();
            for (int index = 0; index < all.nodes().size(); index++) {
                if (!indices.containsKey(index)) continue;
                var node = all.nodes().get(index);
                var inputs = new ArrayList<PanelEditTransaction.PortSpec>();
                for (var input : node.inputs()) inputs.add(remap(input, indices));
                nodes.add(
                        new PanelEditTransaction.NodeSpec(
                                node.id(),
                                node.kind(),
                                node.x(),
                                node.y(),
                                node.configuration(),
                                inputs,
                                node.outputs(),
                                node.nested()));
            }
            var definition = new PanelEditTransaction.Graph(nodes);
            Move move = null;
            if (origin != null) {
                var ids = new HashSet<UUID>();
                collectDefinitionIds(definition, ids);
                move =
                        new Move(
                                origin.session,
                                origin.control,
                                origin.graph,
                                system.nodes.stream().map(node -> node.id()).toList(),
                                ids,
                                externalEdges(system, selected));
            }
            var selection = new Selection(definition, minX, minY, move);
            if (context != null && decode(context, selection) == null)
                return new EditOutcome.Failure(
                        EditError.INCOMPATIBLE_PORT, EditPath.of(EditPath.Field.NODES));
            clipboard = selection;
            return EditOutcome.SUCCESS;
        } catch (PanelFormatException invalid) {
            clipboard = null;
            return invalid.outcome();
        } catch (DataValueFormatException invalid) {
            clipboard = null;
            return new EditOutcome.Failure(
                    EditError.INVALID_VALUE, EditPath.of(EditPath.Field.NODES));
        }
    }

    private static void collectDefinitionIds(PanelEditTransaction.Graph definition, Set<UUID> ids) {
        for (var node : definition.nodes()) {
            ids.add(node.id());
            if (node.nested() != null) collectDefinitionIds(node.nested(), ids);
        }
    }

    private static List<ExternalEdge> externalEdges(NodeSystem system, Set<Node> selected) {
        var result = new ArrayList<ExternalEdge>();
        for (var target : system.nodes)
            for (var input : target.inputs) {
                var source = input.sourceNode();
                if (source == null || selected.contains(target) == selected.contains(source))
                    continue;
                var output = source.outputs.get(input.sourceIndex());
                result.add(
                        new ExternalEdge(
                                target.id(),
                                input.index,
                                input.name,
                                input.defaultValue(),
                                source.id(),
                                output.index,
                                output.name,
                                input.drawsLine()));
            }
        return result;
    }

    private static PanelEditTransaction.PortSpec remap(
            PanelEditTransaction.PortSpec port, Map<Integer, Integer> indices) {
        var source = indices.get(port.source());
        return new PanelEditTransaction.PortSpec(
                port.name(),
                port.index(),
                port.input(),
                port.type(),
                port.value(),
                source == null ? -1 : source,
                source == null ? -1 : port.output(),
                source != null && port.line());
    }

    private static @Nullable NodeSystem decode(NodeCatalog.Context context, Selection selection) {
        var copied =
                new NodeSystem(
                        context.system().parent,
                        context.sendGraph() ? GraphMode.SEND : GraphMode.RECEIVE,
                        context.event().name);
        try {
            PanelEditTransaction.materializeGraphDefinition(copied, selection.definition);
            return compatible(copied, context) ? copied : null;
        } catch (PanelFormatException | DataValueFormatException invalid) {
            return null;
        }
    }

    static boolean available(NodeCatalog.Context context) {
        var selection = clipboard;
        return selection != null && decode(context, selection) != null;
    }

    private static boolean compatible(NodeSystem system, NodeCatalog.Context context) {
        var eventFields = new LinkedHashMap<String, ValueKey<?>>();
        for (var field : context.system().eventFields()) eventFields.put(field.name(), field);
        for (var node : system.nodes) {
            if (!NodeCatalog.get(node.type()).available(context)) return false;
            if (node instanceof NodeInput input && input.name().equals("Event Data")) {
                for (NodeConnection<?> output : input.outputs) {
                    var field = eventFields.get(output.name);
                    if (field == null
                            || !field.type().accepts(output.valueType)
                            || !output.valueType.accepts(field.type())) return false;
                }
            }
            if (node instanceof NodeGetVar variable
                    && !variableCompatible(
                            context, variable.global(), variable.variableName(), variable.outputs))
                return false;
            if (node instanceof NodeSetVar variable
                    && !variableCompatible(
                            context, variable.global(), variable.variableName(), variable.inputs))
                return false;
            if (node instanceof NodeEventBroadcast broadcast
                    && context.broadcastableEvents().stream()
                            .noneMatch(event -> event.name.equals(broadcast.eventName())))
                return false;
            if (node instanceof NodeFunction && !compatible(system.subSystems.get(node), context))
                return false;
        }
        return true;
    }

    private static boolean variableCompatible(
            NodeCatalog.Context context,
            boolean global,
            String name,
            List<? extends NodeConnection<?>> ports) {
        if (name.isEmpty()) return true;
        var value =
                (global ? context.system().parent.panel.globalVars : context.system().parent.vars)
                        .get(name);
        return value != null && !ports.isEmpty() && ports.getFirst().valueType.accepts(value);
    }

    static List<Node> paste(NodeCatalog.Context context, float x, float y) {
        return pasteScoped(context, "", _ -> false, x, y).nodes();
    }

    static PasteResult pasteScoped(
            NodeCatalog.Context context,
            String graph,
            Predicate<UUID> ownsPendingMove,
            float x,
            float y) {
        var selection = clipboard;
        if (selection == null) return new PasteResult(List.of(), EditOutcome.SUCCESS);
        var copied = decode(context, selection);
        if (copied == null) return failed(EditError.INCOMPATIBLE_PORT);
        try {
            var draft = new DraftNodes();
            for (var owner : context.system().parent.panel.controls) {
                for (var system : owner.sendNodeMap.values()) draft.visit(system, 0);
                for (var system : owner.receiveNodeMap.values()) draft.visit(system, 0);
            }
            if (!draft.graphs.contains(context.system())) draft.visit(context.system(), 0);
            var fragmentIds = new HashSet<UUID>();
            collectDefinitionIds(selection.definition, fragmentIds);
            if (draft.count + fragmentIds.size() > PanelLimits.MAX_NODES
                    || draft.depths.get(context.system()) + definitionDepth(selection.definition)
                            > PanelLimits.MAX_GRAPH_DEPTH) return failed(EditError.LIMIT_EXCEEDED);
            Move pending = selection.move;
            boolean move =
                    pending != null
                            && ownsPendingMove.test(pending.session)
                            && pending.control.equals(context.system().parent.id())
                            && pending.graph.equals(graph)
                            && ownsGraph(context, context.system().parent.id(), graph)
                            && Collections.disjoint(draft.ids, pending.ids);
            if (!move) copied.regenerateIds();
            float dx = x - selection.anchorX, dy = y - selection.anchorY;
            var result = new ArrayList<>(copied.nodes);
            for (var node : result) node.setPosition(node.posX() + dx, node.posY() + dy);
            var before = List.copyOf(context.system().nodes);
            var connections =
                    move
                            ? moveConnections(context.system(), result, pending)
                            : List.<Connection>of();
            var restoredOrder = move ? moveOrder(before, result, pending.order) : List.<Node>of();
            for (var node : result) {
                context.system().addNode(node);
                if (node instanceof NodeFunction function)
                    context.system().replaceFunctionBody(function, copied.subSystems.get(node));
            }
            for (var connection : connections)
                PortEdits.connect(
                        connection.target, connection.source, connection.output, connection.line);
            if (move) context.system().reorderNodes(restoredOrder);
            context.system().compileEvaluationPlan();
            if (move)
                clipboard =
                        new Selection(
                                selection.definition, selection.anchorX, selection.anchorY, null);
            return new PasteResult(result, EditOutcome.SUCCESS);
        } catch (PanelFormatException invalid) {
            return new PasteResult(List.of(), invalid.outcome());
        } catch (DataValueFormatException invalid) {
            return failed(EditError.INVALID_VALUE);
        }
    }

    private static PasteResult failed(EditError error) {
        return new PasteResult(
                List.of(), new EditOutcome.Failure(error, EditPath.of(EditPath.Field.NODES)));
    }

    private static final class DraftNodes {
        final Set<NodeSystem> graphs = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<UUID> ids = new HashSet<>();
        final Map<NodeSystem, Integer> depths = new IdentityHashMap<>();
        int count;

        void visit(NodeSystem graph, int depth) {
            if (depth > PanelLimits.MAX_GRAPH_DEPTH || !graphs.add(graph))
                throw new PanelFormatException(
                        EditError.INVALID_GRAPH, EditPath.of(EditPath.Field.NODES), "graph");
            depths.put(graph, depth);
            for (var node : graph.nodes) {
                if (!ids.add(node.id()))
                    throw new PanelFormatException(
                            EditError.INVALID_IDENTITY,
                            EditPath.of(EditPath.Field.NODES),
                            node.id().toString());
                if (++count > PanelLimits.MAX_NODES)
                    throw new PanelFormatException(
                            EditError.LIMIT_EXCEEDED,
                            EditPath.of(EditPath.Field.NODES),
                            Integer.toString(count));
                if (node instanceof NodeFunction) visit(graph.subSystems.get(node), depth + 1);
            }
        }
    }

    private static int definitionDepth(PanelEditTransaction.Graph definition) {
        int depth = 0;
        for (var node : definition.nodes())
            if (node.nested() != null) depth = Math.max(depth, 1 + definitionDepth(node.nested()));
        return depth;
    }

    private static boolean ownsGraph(NodeCatalog.Context context, UUID control, String graphPath) {
        var owner = context.system().parent;
        if (!owner.id().equals(control)
                || owner.panel.controls.stream().noneMatch(present -> present == owner))
            return false;
        String prefix = (context.sendGraph() ? "send/" : "receive/") + context.event().name;
        var graph =
                (context.sendGraph() ? owner.sendNodeMap : owner.receiveNodeMap)
                        .get(context.event().name);
        if (graphPath.equals(prefix)) return graph == context.system();
        if (!graphPath.startsWith(prefix + "/")) return false;
        for (String segment : graphPath.substring(prefix.length() + 1).split("/")) {
            if (graph == null) return false;
            Node function = null;
            for (var node : graph.nodes)
                if (node instanceof NodeFunction && node.id().toString().equals(segment)) {
                    function = node;
                    break;
                }
            if (function == null) return false;
            graph = graph.subSystems.get(function);
        }
        return graph == context.system();
    }

    private static List<Connection> moveConnections(
            NodeSystem destination, List<Node> moved, Move move) {
        var selected = new HashMap<UUID, Node>();
        for (var node : moved) selected.put(node.id(), node);
        var all = new HashMap<UUID, Node>();
        for (var node : destination.nodes) all.put(node.id(), node);
        all.putAll(selected);
        var result = new ArrayList<Connection>();
        for (var edge : move.edges) {
            var target = all.get(edge.target);
            var source = all.get(edge.source);
            if (target == null || source == null) continue;
            boolean incoming = selected.containsKey(edge.target);
            if (edge.input < 0 || edge.input >= target.inputs.size()) continue;
            var declared = target.inputs.get(edge.input);
            var input = (InputPort<?>) declared;
            if (!input.name.equals(edge.inputName)) continue;
            if (!incoming
                    && (input.sourceNode() != null
                            || !input.defaultValue().equals(edge.defaultValue))) continue;
            if (edge.output < 0
                    || edge.output >= source.outputs.size()
                    || !source.outputs.get(edge.output).name.equals(edge.outputName)
                    || !input.accepts(source.outputs.get(edge.output).valueType)) {
                if (incoming)
                    throw new PanelFormatException(
                            EditError.INCOMPATIBLE_PORT,
                            EditPath.of(EditPath.Field.NODES)
                                    .entry(target.id().toString())
                                    .member(EditPath.Field.INPUTS)
                                    .element(input.index),
                            input.name);
                continue;
            }
            result.add(new Connection(input, source, edge.output, edge.line));
        }
        return result;
    }

    private static List<Node> moveOrder(
            List<Node> existing, List<Node> moved, List<UUID> originalOrder) {
        var survivors = new HashMap<UUID, Node>();
        for (var node : existing) survivors.put(node.id(), node);
        var selected = new HashMap<UUID, Node>();
        for (var node : moved) selected.put(node.id(), node);
        var successor = new HashMap<UUID, Node>();
        Node next = null;
        for (int index = originalOrder.size() - 1; index >= 0; index--) {
            UUID id = originalOrder.get(index);
            if (survivors.containsKey(id)) next = survivors.get(id);
            else if (selected.containsKey(id) && next != null) successor.put(id, next);
        }
        var before = new IdentityHashMap<Node, List<Node>>();
        var after = new IdentityHashMap<Node, List<Node>>();
        var leading = new ArrayList<Node>();
        Node previous = null;
        for (UUID id : originalOrder) {
            if (survivors.containsKey(id)) previous = survivors.get(id);
            var node = selected.get(id);
            if (node == null) continue;
            var anchor = successor.get(id);
            if (anchor != null)
                before.computeIfAbsent(anchor, _ -> new ArrayList<>())
                        .add(node);
            else if (previous != null)
                after.computeIfAbsent(previous, _ -> new ArrayList<>())
                        .add(node);
            else leading.add(node);
        }
        var result = new ArrayList<Node>(existing.size() + moved.size());
        result.addAll(leading);
        for (var node : existing) {
            result.addAll(before.getOrDefault(node, List.of()));
            result.add(node);
            result.addAll(after.getOrDefault(node, List.of()));
        }
        return result;
    }
}
