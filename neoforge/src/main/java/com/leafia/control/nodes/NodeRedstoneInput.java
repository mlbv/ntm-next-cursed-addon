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
import com.leafia.control.RedstoneControl;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class NodeRedstoneInput extends Node {
    private OutputPort<DataValueFloat> numericOutput;
    private OutputPort<DataValueBoolean> booleanOutput;
    private final Control ctrl;
    private Direction facing = Direction.NORTH;
    private ReadMode mode = ReadMode.POWER;

    public NodeRedstoneInput(float x, float y, Control ctrl) {
        super(x, y);
        this.ctrl = ctrl;
        numericOutput = output("Output", ValueType.NUMBER, new DataValueFloat(0));
        editorElements = 2;

        recalcSize();
    }

    @Override
    public String type() {
        return "redstoneInput";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("facing", facing.name());
        tag.putString("mode", mode.name());
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        setData(
                NodeOptions.read(tag, "facing", Direction.class),
                NodeOptions.read(tag, "mode", ReadMode.class));
        super.readFromNBT(tag, system);
    }

    @Override
    protected void compute() {
        if (!(ctrl.panel.parent instanceof RedstoneControl panel))
            throw fault(ControlProblem.INVALID_OWNER, "RedstoneControl");
        switch (mode) {
            case POWER ->
                    numericOutput.publish(new DataValueFloat(panel.getRedstoneInputPower(facing)));
            case WEAK ->
                    numericOutput.publish(new DataValueFloat(panel.getRedstoneInputWeak(facing)));
            case STRONG ->
                    numericOutput.publish(new DataValueFloat(panel.getRedstoneInputStrong(facing)));
            case IS_POWERED ->
                    booleanOutput.publish(
                            new DataValueBoolean(panel.getRedstoneInputPower(facing) > 0));
            case IS_WEAKLY_POWERED ->
                    booleanOutput.publish(
                            new DataValueBoolean(panel.getRedstoneInputWeak(facing) > 0));
            case IS_STRONGLY_POWERED ->
                    booleanOutput.publish(
                            new DataValueBoolean(panel.getRedstoneInputStrong(facing) > 0));
        }
    }

    public Direction facing() {
        return facing;
    }

    public ReadMode mode() {
        return mode;
    }

    public NodeRedstoneInput setData(Direction facing, ReadMode mode) {
        requireDetachedDefinition();
        boolean changed = this.facing != facing || this.mode != mode;
        this.facing = Objects.requireNonNull(facing);
        this.mode = Objects.requireNonNull(mode);
        resetOutputs();
        if (mode.isPredicate())
            booleanOutput = output("Output", ValueType.BOOLEAN, new DataValueBoolean(false));
        else numericOutput = output("Output", ValueType.NUMBER, new DataValueFloat(0));
        resetEvaluation();
        if (changed) savedStateChanged();
        return this;
    }

    public enum ReadMode {
        POWER,
        WEAK,
        STRONG,
        IS_POWERED,
        IS_WEAKLY_POWERED,
        IS_STRONGLY_POWERED;

        public boolean isPredicate() {
            return this == IS_POWERED || this == IS_WEAKLY_POWERED || this == IS_STRONGLY_POWERED;
        }
    }
}
