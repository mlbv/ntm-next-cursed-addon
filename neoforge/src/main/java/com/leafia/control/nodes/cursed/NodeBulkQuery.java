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

package com.leafia.control.nodes.cursed;

import com.leafia.control.Control;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlProblem;
import com.leafia.control.ControlProvider;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeOptions;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public class NodeBulkQuery extends Node {
    public enum CombineMethod {
        ADD,
        MULTIPLY,
        AVERAGE,
        HIGHEST,
        LOWEST
    }

    public final OutputPort<DataValueFloat> result;
    private final Control ctrl;
    private CombineMethod combineMethod = CombineMethod.ADD;
    private String dataName = "";

    public NodeBulkQuery(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        result = output("Output", ValueType.NUMBER, new DataValueFloat(0));
        editorElements = 2;
        recalcSize();
    }

    public String dataName() {
        return dataName;
    }

    public CombineMethod combineMethod() {
        return combineMethod;
    }

    public NodeBulkQuery setData(String dataName, CombineMethod method) {
        requireDetachedDefinition();
        Objects.requireNonNull(dataName);
        Objects.requireNonNull(method);
        if (!this.dataName.equals(dataName) || combineMethod != method) {
            this.dataName = dataName;
            combineMethod = method;
            resetEvaluation();
            savedStateChanged();
        }
        return this;
    }

    @Override
    public String type() {
        return "bulkQuery";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("combineMethod", combineMethod.name());
        tag.putString("dataName", dataName);
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        combineMethod = NodeOptions.read(tag, "combineMethod", CombineMethod.class);
        dataName = PanelTagRead.text(tag, "dataName", PanelLimits.MAX_KEY_LENGTH);
        super.readFromNBT(tag, system);
    }

    @Override
    protected boolean cacheResult() {
        return false;
    }

    @Override
    protected void compute() {
        if (dataName.isEmpty()) {
            result.publish(new DataValueFloat(0));
            return;
        }
        double aggregate = combineMethod == CombineMethod.MULTIPLY ? 1 : 0;
        int count = 0;
        ControlEventSystem events = ControlEventSystem.get(ctrl.panel.parent.getControlWorld());
        for (BlockPos position : ctrl.taggedLinks.values()) {
            ControlProvider target = events.getControllable(position);
            if (target == null) continue;
            DataValue data = target.getQueryData().get(dataName);
            if (!(data instanceof DataValueFloat number)) continue;
            float current = number.value();
            aggregate =
                    switch (combineMethod) {
                        case ADD, AVERAGE -> aggregate + current;
                        case MULTIPLY -> aggregate * current;
                        case HIGHEST -> count == 0 ? current : Math.max(current, aggregate);
                        case LOWEST -> count == 0 ? current : Math.min(current, aggregate);
                    };
            count++;
        }
        if (combineMethod == CombineMethod.AVERAGE && count > 0) aggregate /= count;
        float value = (float) aggregate;
        if (!Float.isFinite(value))
            throw fault(ControlProblem.MATH_DOMAIN, Double.toString(aggregate));
        result.publish(new DataValueFloat(value));
    }
}
