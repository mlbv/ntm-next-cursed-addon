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

import com.leafia.control.ControlProblem;
import com.leafia.control.InputPort;
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PortEdits;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

public class NodeMath extends Node {
    private OutputPort<DataValueFloat> numericOutput;
    private OutputPort<DataValueBoolean> comparisonOutput;
    private Operation op = Operation.ADD;
    private final List<InputPort<DataValueFloat>> operands = new ArrayList<>();

    public NodeMath(float x, float y) {
        super(x, y);
        editorElements = 1;
        setOperation(Operation.ADD);
    }

    @Override
    public String type() {
        return "math";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("op", op.name());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        setOperation(NodeOptions.read(tag, "op", Operation.class));
        super.readFromNBT(tag, system);
    }

    @Override
    protected void compute() {
        float first = operands.getFirst().read().value();
        float second = inputs.size() > 1 ? operands.get(1).read().value() : 0;
        if (op.isComparison()) {
            comparisonOutput.publish(
                    new DataValueBoolean(
                            switch (op) {
                                case EQUAL -> first == second;
                                case GREATER -> first > second;
                                case LESS -> first < second;
                                case GEQUAL -> first >= second;
                                case LEQUAL -> first <= second;
                                default ->
                                        throw new IllegalStateException("Not a comparison: " + op);
                            }));
            return;
        }
        if ((op == Operation.DIV || op == Operation.MOD) && second == 0)
            throw fault(ControlProblem.MATH_DOMAIN, op.name() + "=" + first + "," + second);
        if (op == Operation.LOG && (first <= 0 || second <= 0 || second == 1))
            throw fault(ControlProblem.MATH_DOMAIN, "LOG=" + first + "," + second);
        if (op == Operation.SQRT && first < 0)
            throw fault(ControlProblem.MATH_DOMAIN, "SQRT=" + first);
        float third = op == Operation.CLAMP ? operands.get(2).read().value() : 0;
        float result =
                switch (op) {
                    case ADD -> first + second;
                    case SUB -> first - second;
                    case MULT -> first * second;
                    case DIV -> first / second;
                    case MOD -> first % second;
                    case POW -> (float) Math.pow(first, second);
                    case LOG -> (float) (Math.log(first) / Math.log(second));
                    case EXP -> (float) Math.exp(first);
                    case SQRT -> (float) Math.sqrt(first);
                    case ABS -> Math.abs(first);
                    case CLAMP -> Mth.clamp(first, second, third);
                    case MAX -> Math.max(first, second);
                    case MIN -> Math.min(first, second);
                    case FLOOR -> (float) Math.floor(first);
                    case CEIL -> (float) Math.ceil(first);
                    case ROUND -> Math.round(first);
                    case ADD_CLAMP -> {
                        float sum = first + second;
                        if (!Float.isFinite(sum))
                            throw fault(ControlProblem.MATH_DOMAIN, "ADD=" + sum);
                        yield Mth.clamp(
                                sum,
                                operands.get(2).read().value(),
                                operands.get(3).read().value());
                    }
                    default -> throw new IllegalStateException("Not numeric: " + op);
                };
        if (!Float.isFinite(result))
            throw fault(ControlProblem.MATH_DOMAIN, op.name() + "=" + result);
        numericOutput.publish(new DataValueFloat(result));
    }

    public Operation operation() {
        return op;
    }

    public InputPort<DataValueFloat> operand(int index) {
        return operands.get(index);
    }

    public OutputPort<DataValueFloat> result() {
        if (op.isComparison()) throw new PanelFormatException("Comparison has a boolean result");
        return numericOutput;
    }

    public OutputPort<DataValueBoolean> logicalResult() {
        if (!op.isComparison()) throw new PanelFormatException("Arithmetic has a numeric result");
        return comparisonOutput;
    }

    public NodeMath setData(Operation operation) {
        setOperation(operation);
        return this;
    }

    public void setOperation(Operation operation) {
        requireDetachedDefinition();
        op = Objects.requireNonNull(operation);
        resetOutputs();
        if (op.isComparison())
            comparisonOutput = output("Output", ValueType.BOOLEAN, new DataValueBoolean(false));
        else numericOutput = output("Output", ValueType.NUMBER, new DataValueFloat(0));
        for (NodeConnection<?> connection : inputs) PortEdits.disconnect(connection);
        resetInputs();
        operands.clear();
        switch (operation) {
            case EXP, SQRT, ABS, FLOOR, CEIL, ROUND -> addInput("Input");
            case CLAMP -> {
                addInput("Value");
                addInput("Min");
                addInput("Max");
            }
            case ADD_CLAMP -> {
                addInput("Value");
                addInput("Add");
                addInput("Min");
                addInput("Max");
            }
            case POW -> {
                addInput("Base");
                addInput("Exponent");
            }
            case LOG -> {
                addInput("Value");
                addInput("Base");
            }
            default -> {
                addInput("Input 1");
                addInput("Input 2");
            }
        }
        recalcSize();
        resetEvaluation();
        savedStateChanged();
    }

    private void addInput(String name) {
        operands.add(input(name, ValueType.NUMBER, new DataValueFloat(0)));
    }

    public enum Operation {
        ADD("Add"),
        SUB("Subtract"),
        MULT("Multiply"),
        DIV("Divide"),
        MOD("Modulo"),
        POW("Power"),
        LOG("Logarithm"),
        EXP("Exponent"),
        SQRT("Square root"),
        ABS("Absolute"),
        EQUAL("Equal"),
        GREATER("Greater"),
        LESS("Less"),
        GEQUAL("Greater/equal"),
        LEQUAL("Less/equal"),
        CLAMP("Clamp"),
        MAX("Max"),
        MIN("Min"),
        FLOOR("Floor"),
        CEIL("Ceil"),
        ROUND("Round"),
        ADD_CLAMP("Add and clamp");

        public final String name;

        Operation(String name) {
            this.name = name;
        }

        public boolean isComparison() {
            return this == EQUAL
                    || this == GREATER
                    || this == LESS
                    || this == GEQUAL
                    || this == LEQUAL;
        }

        public static Operation getByName(String name) {
            for (Operation operation : values()) {
                if (operation.name.equals(name)) return operation;
            }
            return null;
        }
    }
}
