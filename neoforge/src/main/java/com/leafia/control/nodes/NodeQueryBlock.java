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
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlProblem;
import com.leafia.control.ControlProvider;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public class NodeQueryBlock extends Node {
    private OutputPort<?> queryOutput;
    private final Control ctrl;
    private String tag = "";
    private String dataName = "";

    public NodeQueryBlock(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        queryOutput = output("Output", ValueType.ANY, new DataValueFloat(0));
        editorElements = 2;
        recalcSize();
    }

    @Override
    public String type() {
        return "queryBlock";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("blockPos", this.tag);
        tag.putString("dataName", dataName);
        tag.put("queryType", queryOutput.defaultValue().writeToNBT());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        setQuery(
                PanelTagRead.text(tag, "blockPos", PanelLimits.MAX_KEY_LENGTH),
                PanelTagRead.text(tag, "dataName", PanelLimits.MAX_KEY_LENGTH),
                DataValue.newFromNBT(PanelTagRead.compound(tag, "queryType")));
        super.readFromNBT(tag, system);
    }

    @Override
    protected boolean cacheResult() {
        return false;
    }

    @Override
    protected void compute() {
        if (dataName.isEmpty() || tag.isEmpty())
            throw fault(ControlProblem.UNCONFIGURED, tag + "," + dataName);
        if (!ctrl.taggedLinks.containsKey(tag)) throw fault(ControlProblem.MISSING_ENDPOINT, tag);
        BlockPos position = ctrl.taggedLinks.get(tag);
        ControlProvider target =
                ControlEventSystem.get(ctrl.panel.parent.getControlWorld())
                        .getControllable(position);
        if (target == null) throw fault(ControlProblem.MISSING_ENDPOINT, tag);
        DataValue value = target.getQueryData().get(dataName);
        if (value == null) throw fault(ControlProblem.MISSING_QUERY, dataName);
        ValuePrototype.publishDynamic(queryOutput, value);
    }

    public String queryLink() {
        return tag;
    }

    public String dataName() {
        return dataName;
    }

    public DataValue queryPrototype() {
        return queryOutput.defaultValue();
    }

    public NodeQueryBlock setQuery(String tag, String dataName, DataValue prototype) {
        requireDetachedDefinition();
        Objects.requireNonNull(tag);
        Objects.requireNonNull(dataName);
        Objects.requireNonNull(prototype);
        prototype =
                dataName.isEmpty() ? new DataValueFloat(0) : ValuePrototype.typeDefault(prototype);
        boolean changed =
                !this.tag.equals(tag)
                        || !this.dataName.equals(dataName)
                        || queryOutput.type != prototype.getType()
                        || !queryOutput.defaultValue().equals(prototype);
        if (!changed) return this;
        this.tag = tag;
        this.dataName = dataName;
        resetOutputs();
        queryOutput =
                dataName.isEmpty()
                        ? output("Output", ValueType.ANY, new DataValueFloat(0))
                        : outputDynamic("Output", prototype);
        resetEvaluation();
        if (changed) savedStateChanged();
        return this;
    }

    public NodeQueryBlock setData(String tag) {
        return setQuery(tag, "", new DataValueFloat(0));
    }
}
