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
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.UUID;

public final class EvaluationContext {
    public static final class EventFrame {
        private final Node.EvaluationState[] nodes;
        private final boolean[] scheduled;
        private final int[] pending;
        private final int pendingHead;
        private final int pendingTail;
        private final int requests;
        private final int depth;
        private final boolean draining;
        private final long queryRevision;

        private EventFrame(EvaluationContext context) {
            nodes = new Node.EvaluationState[context.planNodes.length];
            for (int index = 0; index < nodes.length; index++)
                nodes[index] = context.planNodes[index].captureEvaluation();
            scheduled = context.scheduled.clone();
            pending = context.pending.clone();
            pendingHead = context.pendingHead;
            pendingTail = context.pendingTail;
            requests = context.requests;
            depth = context.depth;
            draining = context.draining;
            queryRevision = context.queryRevision;
        }
    }

    private final Control owner;
    private final List<Node> graph;
    private final IdentityHashMap<Node, Integer> indices = new IdentityHashMap<>();
    private Node[] planNodes = new Node[0];
    private boolean[] scheduled = new boolean[0];
    private int[] pending = new int[0];
    private int pendingHead;
    private int pendingTail;
    private int requests;
    private int depth;
    private int activeEvents;
    private boolean draining;
    private boolean dirty = true;
    private boolean eventReady;
    private long queryRevision;

    public EvaluationContext(Control owner, List<Node> graph) {
        this.owner = owner;
        this.graph = graph;
    }

    public void requireDetachedDefinition() {
        owner.requireDetachedDefinition();
    }

    public long localRevision() {
        return owner.variableRevision();
    }

    public long globalRevision() {
        return owner.panel.variableRevision();
    }

    public long queryRevision() {
        return queryRevision;
    }

    public void beginQuery() {
        queryRevision++;
    }

    public void markGraphDirty() {
        dirty = true;
    }

    public void compilePlan() {
        compileIfDirty();
    }

    public void beginEvent() {
        compileIfDirty();
        startEvent();
    }

    public EventFrame pushEvent() {
        compileIfDirty();
        EventFrame frame = activeEvents == 0 ? null : new EventFrame(this);
        activeEvents++;
        startEvent();
        return frame;
    }

    public void popEvent(EventFrame frame) {
        activeEvents--;
        if (frame == null) return;
        for (Node.EvaluationState state : frame.nodes) state.restore();
        scheduled = frame.scheduled;
        pending = frame.pending;
        pendingHead = frame.pendingHead;
        pendingTail = frame.pendingTail;
        requests = frame.requests;
        depth = frame.depth;
        draining = frame.draining;
        queryRevision = frame.queryRevision;
        eventReady = true;
    }

    private void startEvent() {
        pendingHead = 0;
        pendingTail = 0;
        requests = 0;
        depth = 0;
        draining = false;
        Arrays.fill(scheduled, false);
        for (Node node : planNodes) node.resetEvaluation();
        for (Node node : planNodes)
            for (var output : node.outputs) ((OutputPort<?>) output).beginEvent();
        eventReady = true;
    }

    public void beginRequest() {
        if (dirty) {
            compileIfDirty();
            startEvent();
        } else if (!eventReady) startEvent();
        requests++;
    }

    public void endRequest(boolean completed, GraphEvaluationException primary) {
        requests--;
        if (requests != 0 || draining) return;
        if (!completed && primary == null) return;
        GraphEvaluationException deferred = drainUpdates();
        if (deferred == null) return;
        if (primary != null) {
            if (primary != deferred) primary.addSuppressed(deferred);
        } else throw deferred;
    }

    public void demand(Node node) {
        int index = indices.get(node);
        if (scheduled[index]) return;
        scheduled[index] = true;
        pending[pendingTail++] = index;
    }

    private GraphEvaluationException drainUpdates() {
        GraphEvaluationException first = null;
        draining = true;
        try {
            while (pendingHead < pendingTail) {
                Node node = planNodes[pending[pendingHead++]];
                try {
                    node.advanceFeedbackState(this);
                } catch (GraphEvaluationException problem) {
                    if (first == null) first = problem;
                    else if (first != problem) first.addSuppressed(problem);
                } catch (EndpointRefusalException refusal) {
                    var problem =
                            new GraphEvaluationException(
                                    refusal.nodeId() == null ? node.id() : refusal.nodeId(),
                                    refusal.code(),
                                    refusal.detail());
                    if (first == null) first = problem;
                    else first.addSuppressed(problem);
                }
            }
        } finally {
            draining = false;
        }
        return first;
    }

    public void enter(UUID node) {
        if (depth >= PanelLimits.MAX_EVALUATION_DEPTH)
            throw new GraphEvaluationException(
                    node, ControlProblem.DEPTH, Integer.toString(PanelLimits.MAX_EVALUATION_DEPTH));
        depth++;
    }

    public void leave() {
        depth--;
    }

    private void compileIfDirty() {
        if (!dirty) return;
        planNodes = graph.toArray(Node[]::new);
        int count = planNodes.length;
        indices.clear();
        for (int index = 0; index < count; index++) indices.put(planNodes[index], index);
        int[] outgoing = new int[count];
        int[] incoming = new int[count];
        boolean[] self = new boolean[count];
        for (int index = 0; index < count; index++) {
            for (var input : planNodes[index].inputs) {
                Node source = input.sourceNode();
                if (source == null) continue;
                int target = sourceIndex(planNodes[index], source, input.sourceIndex());
                outgoing[index]++;
                incoming[target]++;
                self[index] |= target == index;
            }
        }
        int[] offsets = offsets(outgoing);
        int[] reverseOffsets = offsets(incoming);
        int[] edges = new int[offsets[count]];
        int[] reverseEdges = new int[edges.length];
        int[] cursor = offsets.clone();
        int[] reverseCursor = reverseOffsets.clone();
        for (int index = 0; index < count; index++) {
            for (var input : planNodes[index].inputs) {
                Node source = input.sourceNode();
                if (source == null) continue;
                int target = indices.get(source);
                edges[cursor[index]++] = target;
                reverseEdges[reverseCursor[target]++] = index;
            }
        }
        int[] order = finishOrder(offsets, edges);
        int[] component = new int[count];
        Arrays.fill(component, -1);
        int[] sizes = new int[count];
        int[] stack = new int[count];
        int components = 0;
        for (int position = count - 1; position >= 0; position--) {
            int root = order[position];
            if (component[root] != -1) continue;
            int top = 0;
            stack[top] = root;
            component[root] = components;
            while (top >= 0) {
                int node = stack[top--];
                sizes[components]++;
                for (int edge = reverseOffsets[node]; edge < reverseOffsets[node + 1]; edge++) {
                    int target = reverseEdges[edge];
                    if (component[target] != -1) continue;
                    component[target] = components;
                    stack[++top] = target;
                }
            }
            components++;
        }
        for (int index = 0; index < count; index++) {
            boolean cyclic = sizes[component[index]] > 1 || self[index];
            for (var declared : planNodes[index].outputs) {
                var output = (OutputPort<?>) declared;
                output.classifyFeedback(cyclic && output.hasFeedback());
            }
        }
        scheduled = new boolean[count];
        pending = new int[count];
        dirty = false;
        eventReady = false;
    }

    private int sourceIndex(Node consumer, Node source, int output) {
        Integer index = indices.get(source);
        if (index == null || output < 0 || output >= source.outputs.size())
            throw new GraphEvaluationException(
                    consumer.id(), ControlProblem.MISSING_OUTPUT, source.id() + "/" + output);
        return index;
    }

    private static int[] offsets(int[] counts) {
        int[] result = new int[counts.length + 1];
        for (int index = 0; index < counts.length; index++)
            result[index + 1] = result[index] + counts[index];
        return result;
    }

    private static int[] finishOrder(int[] offsets, int[] edges) {
        int count = offsets.length - 1;
        int[] order = new int[count];
        int[] stack = new int[count];
        int[] cursors = new int[count];
        boolean[] visited = new boolean[count];
        int finished = 0;
        for (int root = 0; root < count; root++) {
            if (visited[root]) continue;
            int top = 0;
            stack[top] = root;
            cursors[top] = offsets[root];
            visited[root] = true;
            while (top >= 0) {
                int node = stack[top];
                if (cursors[top] == offsets[node + 1]) {
                    order[finished++] = node;
                    top--;
                } else {
                    int target = edges[cursors[top]++];
                    if (visited[target]) continue;
                    visited[target] = true;
                    stack[++top] = target;
                    cursors[top] = offsets[target];
                }
            }
        }
        return order;
    }
}
