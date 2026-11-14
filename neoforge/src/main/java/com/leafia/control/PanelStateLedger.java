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

import com.leafia.control.nodes.NodeIC10;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public final class PanelStateLedger {
    private long heapBytes;
    private long wireBytes;
    private long fixedHeapBytes;
    private long fixedWireBytes;
    private boolean itemEnvelopeBound;
    private final @Nullable ControlPanel owner;

    public PanelStateLedger() {
        this(null);
    }

    private PanelStateLedger(@Nullable ControlPanel owner) {
        this.owner = owner;
    }

    public long wireBytes() {
        return wireBytes;
    }

    public long heapBytes() {
        return heapBytes;
    }

    public ValueWireCost runtimeCost() {
        return new ValueWireCost(heapBytes, wireBytes);
    }

    public ValueWireCost itemCost() {
        return new ValueWireCost(fixedHeapBytes + heapBytes, fixedWireBytes + wireBytes);
    }

    public boolean itemEnvelopeBound() {
        return itemEnvelopeBound;
    }

    public void addCost(ValueWireCost cost) {
        replaceCost(ValueWireCost.ZERO, cost);
    }

    public void releaseCost(ValueWireCost cost) {
        replaceCost(cost, ValueWireCost.ZERO);
    }

    public void replaceCost(ValueWireCost previous, ValueWireCost replacement) {
        replaceCostAndEnvelope(previous, replacement, ValueWireCost.ZERO, ValueWireCost.ZERO);
    }

    public void replaceCostAndEnvelope(
            ValueWireCost previous,
            ValueWireCost replacement,
            ValueWireCost previousFixed,
            ValueWireCost replacementFixed) {
        if (previous.heapBytes() > heapBytes || previous.wireBytes() > wireBytes)
            throw new IllegalStateException("Invalid runtime state ledger replacement");
        long nextFixedHeap = fixedHeapBytes, nextFixedWire = fixedWireBytes;
        if (itemEnvelopeBound) {
            if (previousFixed.heapBytes() > fixedHeapBytes
                    || previousFixed.wireBytes() > fixedWireBytes)
                throw new IllegalStateException("Invalid fixed item-envelope replacement");
            nextFixedHeap =
                    Math.addExact(
                            fixedHeapBytes - previousFixed.heapBytes(),
                            replacementFixed.heapBytes());
            nextFixedWire =
                    Math.addExact(
                            fixedWireBytes - previousFixed.wireBytes(),
                            replacementFixed.wireBytes());
        }
        long retainedHeap = heapBytes - previous.heapBytes(),
                retainedWire = wireBytes - previous.wireBytes();
        if (!fits(retainedHeap, retainedWire, replacement, nextFixedHeap, nextFixedWire))
            throw refusal(retainedHeap, retainedWire, replacement);
        heapBytes = retainedHeap + replacement.heapBytes();
        wireBytes = retainedWire + replacement.wireBytes();
        fixedHeapBytes = nextFixedHeap;
        fixedWireBytes = nextFixedWire;
    }

    private static boolean fits(
            long retainedHeap,
            long retainedWire,
            ValueWireCost replacement,
            long fixedHeap,
            long fixedWire) {
        long heapLimit = PanelWireBudget.NETWORK_LIMIT.heapBytes();
        long wireLimit = PanelWireBudget.NETWORK_LIMIT.wireBytes();
        return fixedHeap <= heapLimit
                && fixedWire <= wireLimit
                && retainedHeap <= heapLimit - fixedHeap
                && retainedWire <= wireLimit - fixedWire
                && replacement.heapBytes() <= heapLimit - fixedHeap - retainedHeap
                && replacement.wireBytes() <= wireLimit - fixedWire - retainedWire
                && retainedWire <= PanelLimits.MAX_PERSISTED_STATE_BYTES
                && replacement.wireBytes() <= PanelLimits.MAX_PERSISTED_STATE_BYTES - retainedWire;
    }

    private static EndpointRefusalException refusal(
            long heap, long wire, ValueWireCost replacement) {
        return new EndpointRefusalException(
                ControlProblem.VM_STATE_BUDGET,
                "heap="
                        + heap
                        + "+"
                        + replacement.heapBytes()
                        + ", wire="
                        + wire
                        + "+"
                        + replacement.wireBytes());
    }

    public static void requireIndividual(ValueWireCost cost) {
        if (!fits(0, 0, cost, 0, 0)) throw refusal(0, 0, cost);
    }

    public void bindItemEnvelope(ValueWireCost completeItemCost) {
        if (!completeItemCost.fits(PanelWireBudget.NETWORK_LIMIT))
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.DOCUMENT),
                    "Item-carried panel exceeds its normal component decoder limits");
        if (completeItemCost.heapBytes() < heapBytes || completeItemCost.wireBytes() < wireBytes)
            throw new IllegalStateException("Owned mutable costs exceed the actual item component");
        fixedHeapBytes = completeItemCost.heapBytes() - heapBytes;
        fixedWireBytes = completeItemCost.wireBytes() - wireBytes;
        itemEnvelopeBound = true;
    }

    public static PanelStateLedger validateAndAttach(ControlPanel panel) {
        var owners = owners(panel);
        var previous = panel.stateLedger();
        long fixedHeap = previous != null && previous.owner == panel ? previous.fixedHeapBytes : 0;
        long fixedWire = previous != null && previous.owner == panel ? previous.fixedWireBytes : 0;
        long heap = 0, wire = 0;
        for (var owner : owners) {
            var cost = owner.runtimeStateCost();
            if (!fits(heap, wire, cost, fixedHeap, fixedWire))
                throw new PanelFormatException(
                        EditError.LIMIT_EXCEEDED,
                        EditPath.of(EditPath.Field.DOCUMENT),
                        "Persisted panel runtime state exceeds its component allocation or byte limit");
            heap += cost.heapBytes();
            wire += cost.wireBytes();
        }
        var ledger = new PanelStateLedger(panel);
        ledger.fixedHeapBytes = fixedHeap;
        ledger.fixedWireBytes = fixedWire;
        ledger.itemEnvelopeBound =
                previous != null && previous.owner == panel && previous.itemEnvelopeBound;
        for (var owner : owners) owner.bindStateLedger(ledger);
        if (ledger.heapBytes != heap || ledger.wireBytes != wire)
            throw new IllegalStateException(
                    "Runtime state attachment did not charge every carrier");
        return ledger;
    }

    public static void detach(ControlPanel panel) {
        for (var owner : owners(panel)) owner.bindStateLedger(null);
    }

    private static List<BudgetedState> owners(ControlPanel panel) {
        var owners = new ArrayList<BudgetedState>();
        Set<BudgetedState> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<NodeSystem> graphs = Collections.newSetFromMap(new IdentityHashMap<>());
        add(panel, owners, seen);
        for (var control : panel.controls) {
            add(control, owners, seen);
            for (var graph : control.sendNodeMap.values()) collect(graph, 0, owners, seen, graphs);
            for (var graph : control.receiveNodeMap.values())
                collect(graph, 0, owners, seen, graphs);
        }
        return owners;
    }

    private static void collect(
            NodeSystem graph,
            int depth,
            List<BudgetedState> owners,
            Set<BudgetedState> seen,
            Set<NodeSystem> graphs) {
        if (depth > PanelLimits.MAX_GRAPH_DEPTH || !graphs.add(graph))
            throw new PanelFormatException(
                    EditError.INVALID_GRAPH,
                    EditPath.of(EditPath.Field.NODES),
                    "Runtime state budget requires a uniquely owned graph tree");
        add(graph, owners, seen);
        for (var node : graph.nodes) {
            if (node instanceof NodeIC10 program) add(program.program, owners, seen);
            else if (node instanceof BudgetedState state) add(state, owners, seen);
        }
        for (var body : graph.subSystems.values()) collect(body, depth + 1, owners, seen, graphs);
    }

    private static void add(
            BudgetedState state, List<BudgetedState> owners, Set<BudgetedState> seen) {
        if (seen.add(state)) owners.add(state);
    }
}
