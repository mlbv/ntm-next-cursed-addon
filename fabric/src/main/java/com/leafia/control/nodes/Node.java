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

import com.leafia.control.*;
import com.leafia.control.ControlProblem;
import com.leafia.control.EvaluationContext;
import com.leafia.control.GraphEvaluationException;
import com.leafia.control.InputPort;
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeRegistry;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelTagRead;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.types.*;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFormatException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class Node {
    private UUID id = UUID.randomUUID();
    private float posX;
    private float posY;
    private float size;
    private final List<NodeConnection<?>> declaredInputs = new ArrayList<>();
    private final List<NodeConnection<?>> declaredOutputs = new ArrayList<>();
    public final List<NodeConnection<?>> inputs = Collections.unmodifiableList(declaredInputs);
    public final List<NodeConnection<?>> outputs = Collections.unmodifiableList(declaredOutputs);
    private boolean cacheValid;
    protected int editorElements;
    private boolean evaluating;
    private GraphEvaluationException failure;
    private BlockEntity savedOwner;
    private EvaluationContext evaluation;
    private long cachedLocalRevision = -1;
    private long cachedGlobalRevision = -1;
    private long cachedQueryRevision = -1;

    protected Node(float x, float y) {
        posX = x;
        posY = y;
    }

    public final UUID id() {
        return id;
    }

    public final float posX() {
        return posX;
    }

    public final float posY() {
        return posY;
    }

    public final float size() {
        return size;
    }

    public final void requireDetachedDefinition() {
        if (evaluation != null) evaluation.requireDetachedDefinition();
    }

    public final void setId(UUID id) {
        requireDetachedDefinition();
        this.id = Objects.requireNonNull(id);
    }

    public abstract String type();

    protected abstract void compute();

    protected boolean cacheResult() {
        return true;
    }

    protected boolean tracksDependencyChanges() {
        return true;
    }

    protected Runnable preserveEventBinding() {
        return () -> {};
    }

    private record PortState<T extends DataValue>(
            OutputPort<T> port, OutputPort.Publication<T> publication) {
        void restore() {
            port.restorePublication(publication);
        }
    }

    public static final class EvaluationState {
        private final Node node;
        private final boolean cacheValid;
        private final boolean evaluating;
        private final GraphEvaluationException failure;
        private final long localRevision;
        private final long globalRevision;
        private final long queryRevision;
        private final List<PortState<?>> outputs;
        private final Runnable restoreBinding;

        private EvaluationState(Node node) {
            this.node = node;
            cacheValid = node.cacheValid;
            evaluating = node.evaluating;
            failure = node.failure;
            localRevision = node.cachedLocalRevision;
            globalRevision = node.cachedGlobalRevision;
            queryRevision = node.cachedQueryRevision;
            restoreBinding = node.preserveEventBinding();
            outputs = new ArrayList<>(node.outputs.size());
            for (var output : node.outputs) outputs.add(capturePort((OutputPort<?>) output));
        }

        private static <T extends DataValue> PortState<T> capturePort(OutputPort<T> output) {
            return new PortState<>(output, output.capturePublication());
        }

        public void restore() {
            node.cacheValid = cacheValid;
            node.evaluating = evaluating;
            node.failure = failure;
            node.cachedLocalRevision = localRevision;
            node.cachedGlobalRevision = globalRevision;
            node.cachedQueryRevision = queryRevision;
            for (PortState<?> output : outputs) output.restore();
            restoreBinding.run();
        }
    }

    public final EvaluationState captureEvaluation() {
        return new EvaluationState(this);
    }

    public final DataValue evaluate(int index) {
        if (index < 0 || index >= outputs.size())
            throw fault(ControlProblem.MISSING_OUTPUT, Integer.toString(index));
        evaluation.beginRequest();
        GraphEvaluationException primary = null;
        boolean completed = false;
        try {
            var output = (OutputPort<?>) outputs.get(index);
            if (output.isSnapshotFrozen()) {
                evaluation.demand(this);
                completed = true;
                return output.published();
            }
            computeCurrentState();
            completed = true;
            return output.published();
        } catch (GraphEvaluationException problem) {
            primary = problem;
            throw problem;
        } finally {
            evaluation.endRequest(completed, primary);
        }
    }

    protected final void evaluateState() {
        evaluation.beginRequest();
        GraphEvaluationException primary = null;
        boolean completed = false;
        try {
            computeCurrentState();
            completed = true;
        } catch (GraphEvaluationException problem) {
            primary = problem;
            throw problem;
        } finally {
            evaluation.endRequest(completed, primary);
        }
    }

    public final void advanceFeedbackState(EvaluationContext context) {
        if (evaluation != context)
            throw new IllegalStateException("State update belongs to another graph");
        evaluateState();
    }

    private void computeCurrentState() {
        if (evaluating) throw fault(ControlProblem.CYCLE, id.toString());
        if (tracksDependencyChanges()
                && (cachedLocalRevision != evaluation.localRevision()
                        || cachedGlobalRevision != evaluation.globalRevision()
                        || cachedQueryRevision != evaluation.queryRevision())) {
            cacheValid = false;
            failure = null;
        }
        if (failure != null) throw failure;
        if (cacheValid) return;
        cachedLocalRevision = evaluation.localRevision();
        cachedGlobalRevision = evaluation.globalRevision();
        cachedQueryRevision = evaluation.queryRevision();
        evaluation.enter(id);
        evaluating = true;
        try {
            for (var output : outputs) ((OutputPort<?>) output).clearPublication();
            compute();
            for (var output : outputs) ((OutputPort<?>) output).verifyPublication();
            cacheValid = cacheResult();
        } catch (GraphEvaluationException invalid) {
            if (cacheResult()) failure = invalid;
            throw invalid;
        } catch (DataValueFormatException invalid) {
            var problem = fault(ControlProblem.INVALID_VALUE, type());
            if (cacheResult()) failure = problem;
            throw problem;
        } finally {
            evaluating = false;
            evaluation.leave();
        }
    }

    public final void attachEvaluationContext(EvaluationContext context) {
        if (evaluation != context) requireDetachedDefinition();
        if (evaluation != null) evaluation.markGraphDirty();
        evaluation = context;
        if (context != null) context.markGraphDirty();
    }

    public final void beginQuery() {
        evaluation.beginQuery();
    }

    public final void resetEvaluation() {
        cacheValid = false;
        failure = null;
        evaluating = false;
        for (var output : outputs) ((OutputPort<?>) output).clearPublication();
    }

    private void declarationChanged() {
        resetEvaluation();
        if (evaluation != null) evaluation.markGraphDirty();
    }

    protected final void resetInputs() {
        declaredInputs.clear();
        declarationChanged();
    }

    protected final void resetOutputs() {
        declaredOutputs.clear();
        declarationChanged();
    }

    protected final GraphEvaluationException fault(ControlProblem code, String detail) {
        return new GraphEvaluationException(id, code, detail);
    }

    protected final <T extends DataValue> InputPort<T> input(
            String name, ValueType<T> type, T initial) {
        var port = new InputPort<>(name, this, inputs.size(), type, initial);
        declaredInputs.add(port);
        declarationChanged();
        return port;
    }

    protected final TruthInputPort inputTruth(String name, boolean initial) {
        var port = new TruthInputPort(name, this, inputs.size(), initial);
        declaredInputs.add(port);
        declarationChanged();
        return port;
    }

    protected final <T extends DataValue> OutputPort<T> output(
            String name, ValueType<T> type, T initial) {
        var port = new OutputPort<>(name, this, outputs.size(), type, initial);
        declaredOutputs.add(port);
        declarationChanged();
        return port;
    }

    protected final InputPort<?> inputDynamic(String name, DataValue initial) {
        return inputCaptured(name, ValueType.of(initial), initial);
    }

    protected final OutputPort<?> outputDynamic(String name, DataValue initial) {
        return outputCaptured(name, ValueType.of(initial), initial);
    }

    private <T extends DataValue> InputPort<T> inputCaptured(
            String name, ValueType<T> type, DataValue initial) {
        return input(name, type, type.check(initial));
    }

    private <T extends DataValue> OutputPort<T> outputCaptured(
            String name, ValueType<T> type, DataValue initial) {
        return output(name, type, type.check(initial));
    }

    public final void bindOwner(BlockEntity owner) {
        savedOwner = owner;
        onOwnerBound(owner);
    }

    protected void onOwnerBound(BlockEntity owner) {}

    protected final void savedStateChanged() {
        if (savedOwner != null) savedOwner.getLevel().blockEntityChanged(savedOwner.getBlockPos());
    }

    public final void connectionChanged() {
        declarationChanged();
        savedStateChanged();
    }

    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("id", id.toString());
        tag.putString("nodeType", type());
        var input = new CompoundTag();
        for (int index = 0; index < inputs.size(); index++)
            input.put("con" + index, inputs.get(index).writeToNBT(new CompoundTag(), system));
        var output = new CompoundTag();
        for (int index = 0; index < outputs.size(); index++)
            output.put("con" + index, outputs.get(index).writeToNBT(new CompoundTag(), system));
        tag.put("in", input);
        tag.put("out", output);
        tag.putFloat("X", posX);
        tag.putFloat("Y", posY);
        tag.putFloat("S", size);
        return tag;
    }

    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        id = PanelTagRead.uuid(tag, "id");
        if (this instanceof NodeInput input) input.setSchema(system.eventFields());
        readPorts(PanelTagRead.compound(tag, "in"), inputs, system);
        readPorts(PanelTagRead.compound(tag, "out"), outputs, system);
        posX = PanelTagRead.number(tag, "X");
        posY = PanelTagRead.number(tag, "Y");
        recalcSize();
        resetEvaluation();
    }

    private void readPorts(
            CompoundTag encoded, List<NodeConnection<?>> declared, NodeSystem system) {
        if (encoded.size() != declared.size())
            throw new PanelFormatException("Wrong port count for " + type() + "/" + id);
        for (int index = 0; index < declared.size(); index++) {
            declared.get(index).readFromNBT(PanelTagRead.compound(encoded, "con" + index), system);
        }
    }

    public static Node nodeFromNBT(CompoundTag tag, NodeSystem system) {
        return NodeRegistry.create(tag, system);
    }

    public void setPosition(float x, float y) {
        requireDetachedDefinition();
        if (!Float.isFinite(x) || !Float.isFinite(y))
            throw new PanelFormatException("Non-finite node position");
        boolean changed = Float.compare(posX, x) != 0 || Float.compare(posY, y) != 0;
        posX = x;
        posY = y;
        if (changed) savedStateChanged();
    }

    public void recalcSize() {
        size = (editorElements + inputs.size() + outputs.size()) * 8 + 2;
    }

    public float[] getBoundingBox() {
        return new float[] {posX, posY, posX + 40, posY + 6 + size};
    }

    public float[] getExtendedBoundingBox() {
        return new float[] {posX - 2, posY, posX + 42, posY + 6 + size};
    }
}
