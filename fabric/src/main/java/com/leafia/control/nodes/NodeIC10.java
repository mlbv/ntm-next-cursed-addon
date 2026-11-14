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
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelIC10Host;
import com.leafia.control.ValueType;
import com.leafia.control.ic10.IC10Program;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class NodeIC10 extends Node {
    public final OutputPort<DataValueComposite> outOutput;
    public final OutputPort<DataValueString> outError;
    public final OutputPort<DataValueFloat> outLine;
    public final InputPort<DataValueComposite> inInput;

    public final Control ctrl;
    public final IC10Program program;

    public NodeIC10(float x, float y, Control control) {
        super(x, y);
        ctrl = control;
        program = new IC10Program(new PanelIC10Host(control));
        editorElements = 2;
        outOutput = output("Output", ValueType.COMPOSITE, new DataValueComposite());
        outError = output("Error", ValueType.STRING, new DataValueString(""));
        outLine = output("Line", ValueType.NUMBER, new DataValueFloat(0));
        inInput = input("Input", ValueType.COMPOSITE, new DataValueComposite());
        recalcSize();
    }

    @Override
    public String type() {
        return "leafia_ic10";
    }

    @Override
    protected void onOwnerBound(BlockEntity owner) {
        program.bindOwner(owner);
    }

    @Override
    protected boolean tracksDependencyChanges() {
        return false;
    }

    @Override
    protected void compute() {
        program.update(inInput);
        var state = program.state();
        outOutput.publish(state.output());
        String error = state.error();
        outError.publish(new DataValueString(error == null ? "" : error));
        outLine.publish(new DataValueFloat(state.line() - 1));
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        program.writeToNBT(tag);
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        super.readFromNBT(tag, system);
        program.readFromNBT(tag);
    }
}
