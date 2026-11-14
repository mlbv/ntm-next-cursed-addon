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
import com.leafia.control.ControlProvider;
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.PortEdits;
import com.leafia.control.TruthInputPort;
import com.leafia.control.ValueKey;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;

public class NodeSetVar extends NodeOutput {
    private InputPort<?> variableInput;
    private @Nullable InputPort<DataValueBoolean> when;
    private final Control ctrl;
    private boolean global;
    private String varName = "";

    public NodeSetVar(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        variableInput = input("Input", ValueType.ANY, new DataValueFloat(0));
        editorElements = 3;
        recalcSize();
    }

    @Override
    public String type() {
        return "setVar";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putBoolean("global", global);
        tag.putString("varName", varName);
        tag.putBoolean("guarded", guarded());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        boolean incomingGlobal = PanelTagRead.bool(tag, "global");
        var incomingName = PanelTagRead.text(tag, "varName", PanelLimits.MAX_KEY_LENGTH);
        boolean incomingGuarded = PanelTagRead.bool(tag, "guarded");
        setGuarded(false);
        PortEdits.disconnect(variableInput);
        global = incomingGlobal;
        varName = incomingName;
        refreshVariableReference(false);
        setGuarded(incomingGuarded);
        super.readFromNBT(tag, system);
    }

    @Override
    public boolean doOutput(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links) {
        if (when != null && !when.read().value()) return true;
        if (varName.isEmpty()) throw fault(ControlProblem.UNCONFIGURED, "varName");
        DataValue value = variableInput.read();
        DataValue previous = global ? ctrl.panel.globalVars.get(varName) : ctrl.vars.get(varName);
        if (previous == null) throw fault(ControlProblem.MISSING_VARIABLE, varName);
        if (previous.getType() != value.getType())
            throw fault(ControlProblem.TYPE_MISMATCH, varName);
        if (global) ctrl.panel.setVar(varName, value);
        else ctrl.setVariableDynamic(varName, value);
        return true;
    }

    public String variableName() {
        return varName;
    }

    public boolean global() {
        return global;
    }

    public boolean guarded() {
        return when != null;
    }

    public InputPort<DataValueBoolean> when() {
        if (when == null) throw new PanelFormatException("Variable assignment is not guarded");
        return when;
    }

    public NodeSetVar setGuarded(boolean guarded) {
        requireDetachedDefinition();
        if (guarded == guarded()) return this;
        if (guarded) when = input("When", ValueType.BOOLEAN, DataValueBoolean.TRUE);
        else removeGuard(variableInput);
        recalcSize();
        resetEvaluation();
        savedStateChanged();
        return this;
    }

    private <T extends DataValue> void removeGuard(InputPort<T> previous) {
        when = null;
        var replacement =
                replaceValue(new ValuePrototype<>(previous.valueType, previous.defaultValue()));
        restoreEdge(replacement, previous);
    }

    public TruthInputPort bindLogicalVariable(ValueKey<DataValueBoolean> key, boolean global) {
        return (TruthInputPort) bindVariable(key, global);
    }

    public <T extends DataValue> InputPort<T> bindVariable(ValueKey<T> key, boolean global) {
        requireDetachedDefinition();
        DataValue current =
                global ? ctrl.panel.globalVars.get(key.name()) : ctrl.vars.get(key.name());
        key.type().check(current);
        this.varName = key.name();
        this.global = global;
        var bound = replaceValue(new ValuePrototype<>(key.type(), key.initial()));
        resetEvaluation();
        savedStateChanged();
        return bound;
    }

    public NodeSetVar setData(String varName, boolean global) {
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
        refreshVariableReference(true);
        if (changed) savedStateChanged();
        return this;
    }

    private void refreshVariableReference(boolean initializeDefault) {
        if (varName.isEmpty()) {
            if (variableInput.valueType != ValueType.ANY) {
                PortEdits.disconnect(variableInput);
                replaceValue(new ValuePrototype<>(ValueType.ANY, new DataValueFloat(0)));
            }
            return;
        }
        DataValue value = global ? ctrl.panel.globalVars.get(varName) : ctrl.vars.get(varName);
        if (value == null) throw new PanelFormatException("Unknown variable: " + varName);
        if (!variableInput.valueType.accepts(ValueType.of(value))
                || !ValueType.of(value).accepts(variableInput.valueType)) {
            PortEdits.disconnect(variableInput);
            replaceValue(ValuePrototype.of(value));
        } else if (initializeDefault) PortEdits.setDefault(variableInput, value);
    }

    private <T extends DataValue> InputPort<T> replaceValue(ValuePrototype<T> selected) {
        var previousWhen = when;
        resetInputs();
        var bound = ValuePrototype.logicalInput(this, "Input", selected.type(), selected.initial());
        variableInput = bound;
        when = null;
        if (previousWhen != null) {
            when = input("When", ValueType.BOOLEAN, previousWhen.defaultValue());
            restoreEdge(when, previousWhen);
        }
        recalcSize();
        return bound;
    }

    private static void restoreEdge(InputPort<?> target, InputPort<?> previous) {
        var source = previous.sourceNode();
        if (source != null)
            PortEdits.connect(target, source, previous.sourceIndex(), previous.drawsLine());
    }
}
