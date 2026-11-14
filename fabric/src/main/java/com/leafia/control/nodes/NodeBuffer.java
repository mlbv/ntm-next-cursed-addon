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
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelTagRead;
import com.leafia.control.PortEdits;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.ValueWireCost;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;

public class NodeBuffer extends BudgetedNode {
    public enum SignalKind {
        NUMBER,
        BOOLEAN
    }

    private static final ValueWireCost COUNTER_COST =
            fixedStateCost(tag -> tag.putLong("internalCount", 0));
    private static final ValueWireCost OUTPUT_HEADER_COST = stateEntryHeaderCost("previousOutput");
    private static final ValueWireCost NUMBER_STATE_COST =
            COUNTER_COST.plus(OUTPUT_HEADER_COST).plus(new DataValueFloat(0).wireCost());
    private static final ValueWireCost BOOLEAN_STATE_COST =
            COUNTER_COST.plus(OUTPUT_HEADER_COST).plus(new DataValueBoolean(false).wireCost());

    private static final class Signal<T extends DataValue> {
        final InputPort<T> input;
        final OutputPort<T> output;
        final T idle;
        final Predicate<T> active;
        T previous;

        Signal(InputPort<T> input, OutputPort<T> output, T idle, Predicate<T> active) {
            this.input = input;
            this.output = output;
            this.idle = idle;
            this.active = active;
            previous = idle;
            output.withFeedback(() -> previous);
        }
    }

    private SignalKind valueKind = SignalKind.BOOLEAN;
    private Signal<?> signal;
    private Signal<DataValueFloat> numberSignal;
    private Signal<DataValueBoolean> booleanSignal;
    private TruthInputPort booleanInput;
    private InputPort<DataValueFloat> delay;
    private long internalCount;

    public NodeBuffer(float x, float y) {
        super(x, y);
        editorElements = 1;
        setValueKind(SignalKind.BOOLEAN);
    }

    @Override
    public String type() {
        return "buffer";
    }

    public SignalKind valueKind() {
        return valueKind;
    }

    public TruthInputPort booleanInput() {
        requireKind(SignalKind.BOOLEAN);
        return booleanInput;
    }

    public OutputPort<DataValueBoolean> booleanOutput() {
        requireKind(SignalKind.BOOLEAN);
        return booleanSignal.output;
    }

    public InputPort<DataValueFloat> numberInput() {
        requireKind(SignalKind.NUMBER);
        return numberSignal.input;
    }

    public OutputPort<DataValueFloat> numberOutput() {
        requireKind(SignalKind.NUMBER);
        return numberSignal.output;
    }

    public InputPort<DataValueFloat> delay() {
        return delay;
    }

    private void requireKind(SignalKind kind) {
        if (valueKind != kind)
            throw new PanelFormatException("Buffer signal is " + valueKind + ", expected " + kind);
    }

    public NodeBuffer setValueKind(SignalKind kind) {
        requireDetachedDefinition();
        Objects.requireNonNull(kind);
        if (signal != null && valueKind == kind) return this;
        replaceRuntimeStateCost(kind == SignalKind.NUMBER ? NUMBER_STATE_COST : BOOLEAN_STATE_COST);
        for (NodeConnection<?> port : inputs) PortEdits.disconnect(port);
        resetInputs();
        resetOutputs();
        valueKind = kind;
        signal =
                switch (kind) {
                    case NUMBER ->
                            numberSignal =
                                    createSignal(
                                            input("Input", ValueType.NUMBER, new DataValueFloat(0)),
                                            ValueType.NUMBER,
                                            new DataValueFloat(0),
                                            value -> value.value() != 0);
                    case BOOLEAN ->
                            booleanSignal =
                                    createSignal(
                                            booleanInput = inputTruth("Input", false),
                                            ValueType.BOOLEAN,
                                            new DataValueBoolean(false),
                                            DataValueBoolean::value);
                };
        delay = input("Delay", ValueType.NUMBER, new DataValueFloat(0));
        internalCount = 0;
        recalcSize();
        resetEvaluation();
        savedStateChanged();
        return this;
    }

    private <T extends DataValue> Signal<T> createSignal(
            InputPort<T> input, ValueType<T> type, T idle, Predicate<T> active) {
        return new Signal<>(input, output("Output", type, idle), idle, active);
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        advance(signal);
    }

    private <T extends DataValue> void advance(Signal<T> state) {
        T value = state.input.read();
        float duration = delay.read().value();
        long delayTicks = Math.abs((long) Math.round(duration));
        long nextCount = internalCount;
        T nextOutput = state.idle;
        if (state.active.test(value) || nextCount != 0) {
            if (nextCount >= delayTicks) {
                nextCount = 0;
                nextOutput = value;
            } else nextCount++;
        }
        if (nextCount != internalCount || !state.previous.equals(nextOutput)) {
            internalCount = nextCount;
            state.previous = nextOutput;
            savedStateChanged();
        }
        state.output.publish(nextOutput);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("valueKind", valueKind.name());
        tag.putLong("internalCount", internalCount);
        tag.put("previousOutput", signal.previous.writeToNBT());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        restoreStateField(
                "valueKind",
                () -> setValueKind(NodeOptions.read(tag, "valueKind", SignalKind.class)));
        internalCount = PanelTagRead.longValue(tag, "internalCount");
        if (internalCount < 0 || internalCount > 1L + Integer.MAX_VALUE)
            throw new PanelFormatException("Invalid buffer counter: " + internalCount);
        restorePrevious(signal, DataValue.newFromNBT(PanelTagRead.compound(tag, "previousOutput")));
        super.readFromNBT(tag, system);
    }

    private static <T extends DataValue> void restorePrevious(Signal<T> signal, DataValue saved) {
        signal.previous = signal.output.valueType.check(saved);
    }
}
