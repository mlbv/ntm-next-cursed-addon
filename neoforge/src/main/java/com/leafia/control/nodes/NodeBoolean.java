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

import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PortEdits;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValueBoolean;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;

public class NodeBoolean extends Node {
    public final OutputPort<DataValueBoolean> result;
    private BoolOperation op = BoolOperation.AND;
    private final List<TruthInputPort> operands = new ArrayList<>();

    public NodeBoolean(float x, float y) {
        super(x, y);
        result = output("Output", ValueType.BOOLEAN, new DataValueBoolean(false));
        editorElements = 1;
        setOperation(BoolOperation.AND);
    }

    @Override
    public String type() {
        return "boolean";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("op", op.name());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        setOperation(NodeOptions.read(tag, "op", BoolOperation.class));
        super.readFromNBT(tag, system);
    }

    @Override
    protected void compute() {
        boolean first = operands.getFirst().read().value();
        boolean second = op == BoolOperation.NOT ? false : operands.get(1).read().value();
        result.publish(
                new DataValueBoolean(
                        switch (op) {
                            case AND -> first && second;
                            case OR -> first || second;
                            case NOT -> !first;
                            case XOR -> first ^ second;
                            case NAND -> !(first && second);
                            case NOR -> !(first || second);
                            case XNOR -> first == second;
                        }));
    }

    public void setOperation(BoolOperation operation) {
        requireDetachedDefinition();
        op = Objects.requireNonNull(operation);
        for (NodeConnection<?> connection : inputs) PortEdits.disconnect(connection);
        resetInputs();
        operands.clear();
        if (operation == BoolOperation.NOT) addInput("Input");
        else {
            addInput("Input 1");
            addInput("Input 2");
        }
        recalcSize();
        resetEvaluation();
        savedStateChanged();
    }

    private void addInput(String name) {
        operands.add(inputTruth(name, false));
    }

    public BoolOperation operation() {
        return op;
    }

    public TruthInputPort operand(int index) {
        return operands.get(index);
    }

    public OutputPort<DataValueBoolean> result() {
        return result;
    }

    public NodeBoolean setData(BoolOperation operation) {
        setOperation(operation);
        return this;
    }

    public enum BoolOperation {
        AND,
        OR,
        NOT,
        XOR,
        NAND,
        NOR,
        XNOR;

        public static BoolOperation getByName(String name) {
            for (BoolOperation operation : values()) {
                if (operation.name().equals(name)) return operation;
            }
            return null;
        }
    }
}
