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

import com.leafia.control.Control;
import com.leafia.control.ControlProblem;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.ValueKey;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import net.minecraft.nbt.CompoundTag;

public class NodeGetVar extends Node {
    private OutputPort<?> variableOutput;
    private final Control ctrl;
    private boolean global;
    private String varName = "";

    public NodeGetVar(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        variableOutput = output("Output", ValueType.ANY, new DataValueFloat(0));
        editorElements = 2;
        recalcSize();
    }

    @Override
    public String type() {
        return "getVar";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putBoolean("global", global);
        tag.putString("varName", varName);
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        global = PanelTagRead.bool(tag, "global");
        varName = PanelTagRead.text(tag, "varName", PanelLimits.MAX_KEY_LENGTH);
        refreshVariableReference();
        super.readFromNBT(tag, system);
    }

    @Override
    protected boolean cacheResult() {
        return false;
    }

    @Override
    protected void compute() {
        if (varName.isEmpty()) throw fault(ControlProblem.UNCONFIGURED, "varName");
        DataValue value = global ? ctrl.panel.globalVars.get(varName) : ctrl.vars.get(varName);
        if (value == null) throw fault(ControlProblem.MISSING_VARIABLE, varName);
        ValuePrototype.publishDynamic(variableOutput, value);
    }

    public String variableName() {
        return varName;
    }

    public boolean global() {
        return global;
    }

    public <T extends DataValue> OutputPort<T> bindVariable(ValueKey<T> key, boolean global) {
        requireDetachedDefinition();
        DataValue current =
                global ? ctrl.panel.globalVars.get(key.name()) : ctrl.vars.get(key.name());
        key.type().check(current);
        this.varName = key.name();
        this.global = global;
        resetOutputs();
        T initial = key.type().check(ValuePrototype.typeDefault(key.initial()));
        OutputPort<T> bound = output("Output", key.type(), initial);
        variableOutput = bound;
        resetEvaluation();
        savedStateChanged();
        return bound;
    }

    public NodeGetVar setData(String varName, boolean global) {
        requireDetachedDefinition();
        DataValue selected =
                varName.isEmpty()
                        ? null
                        : global ? ctrl.panel.globalVars.get(varName) : ctrl.vars.get(varName);
        if (!varName.isEmpty() && selected == null)
            throw new PanelFormatException("Unknown variable: " + varName);
        boolean changed = !this.varName.equals(varName) || this.global != global;
        this.varName = varName;
        this.global = global;
        changed |= refreshVariableReference();
        if (changed) savedStateChanged();
        return this;
    }

    private boolean refreshVariableReference() {
        if (varName.isEmpty()) {
            if (variableOutput.valueType == ValueType.ANY) return false;
            resetOutputs();
            variableOutput = output("Output", ValueType.ANY, new DataValueFloat(0));
            return true;
        }
        DataValue value = global ? ctrl.panel.globalVars.get(varName) : ctrl.vars.get(varName);
        if (value == null) throw new PanelFormatException("Unknown variable: " + varName);
        boolean changed =
                !variableOutput.valueType.accepts(ValueType.of(value))
                        || !ValueType.of(value).accepts(variableOutput.valueType);
        if (changed) {
            resetOutputs();
            variableOutput = outputDynamic("Output", ValuePrototype.typeDefault(value));
        }
        return changed;
    }
}
