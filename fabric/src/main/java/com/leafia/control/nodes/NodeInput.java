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
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.ValueKey;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;

public class NodeInput extends Node {
    private String name = "";
    private List<OutputPort<?>> declared = List.of();
    private Map<String, DataValue> currentValues;

    public NodeInput(float x, float y, String name) {
        super(x, y);
        setName(name);
    }

    @Override
    public String type() {
        return "input";
    }

    @Override
    protected Runnable preserveEventBinding() {
        Map<String, DataValue> values = currentValues;
        return () -> currentValues = values;
    }

    @Override
    protected boolean cacheResult() {
        return false;
    }

    @Override
    protected void compute() {
        if (currentValues == null) throw fault(ControlProblem.UNCONFIGURED, "payload");
        for (OutputPort<?> port : declared) {
            DataValue value = currentValues.get(port.name);
            if (value == null) throw fault(ControlProblem.MISSING_EVENT_FIELD, port.name);
            ValuePrototype.publishDynamic(port, value);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("name", name);
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        name = PanelTagRead.text(tag, "name", PanelLimits.MAX_KEY_LENGTH);
        super.readFromNBT(tag, system);
    }

    public String name() {
        return name;
    }

    public NodeInput setName(String name) {
        requireDetachedDefinition();
        if (name.length() > PanelLimits.MAX_KEY_LENGTH)
            throw new PanelFormatException("Event input label exceeds its limit");
        if (!this.name.equals(name)) {
            this.name = name;
            savedStateChanged();
        }
        return this;
    }

    public <T extends DataValue> OutputPort<T> output(ValueKey<T> key) {
        for (OutputPort<?> port : declared)
            if (port.name.equals(key.name())) return ValuePrototype.keyedOutput(port, key);
        throw new PanelFormatException("Event field is not declared: " + key.name());
    }

    public NodeInput setSchema(List<? extends ValueKey<?>> fields) {
        requireDetachedDefinition();
        resetOutputs();
        List<OutputPort<?>> result = new ArrayList<>();
        for (ValueKey<?> key : fields) result.add(ValuePrototype.output(this, key));
        declared = List.copyOf(result);
        currentValues = null;
        recalcSize();
        resetEvaluation();
        return this;
    }

    public NodeInput setVars(Map<String, DataValue> values) {
        requireDetachedDefinition();
        resetOutputs();
        List<OutputPort<?>> result = new ArrayList<>();
        for (var entry : values.entrySet())
            result.add(outputDynamic(entry.getKey(), entry.getValue()));
        declared = List.copyOf(result);
        currentValues = Map.copyOf(values);
        recalcSize();
        resetEvaluation();
        return this;
    }

    public NodeInput setOutputFromVars(Map<String, DataValue> values) {
        for (OutputPort<?> port : declared) {
            DataValue value = values.get(port.name);
            if (value == null) throw fault(ControlProblem.MISSING_EVENT_FIELD, port.name);
            if (!port.valueType.accepts(value))
                throw fault(ControlProblem.TYPE_MISMATCH, port.name);
        }
        currentValues = Map.copyOf(values);
        resetEvaluation();
        return this;
    }

    public void prepareSendValues(Map<String, DataValue> values, int receiverIndex) {
        Map<String, DataValue> payload = new LinkedHashMap<>(values);
        payload.put("to index", new DataValueFloat(receiverIndex));
        setOutputFromVars(payload);
    }
}
