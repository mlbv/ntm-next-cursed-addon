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
import com.leafia.control.ControlProvider;
import com.leafia.control.InputPort;
import com.leafia.control.NodeSystem;
import com.leafia.control.RedstoneControl;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValueFloat;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class NodeRedstoneOutput extends NodeOutput {
    public final InputPort<DataValueFloat> inStrength;
    private Direction facing = Direction.NORTH;
    private OutputMode mode = OutputMode.WEAK;

    public NodeRedstoneOutput(float x, float y) {
        super(x, y);
        inStrength = input("Strength", ValueType.NUMBER, new DataValueFloat(0));
        editorElements = 2;
        recalcSize();
    }

    @Override
    public String type() {
        return "redstoneOutput";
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
        facing = NodeOptions.read(tag, "facing", Direction.class);
        mode = NodeOptions.read(tag, "mode", OutputMode.class);
        super.readFromNBT(tag, system);
    }

    @Override
    public boolean doOutput(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links) {
        if (!(from instanceof RedstoneControl panel))
            throw fault(ControlProblem.INVALID_OWNER, "RedstoneControl");
        int strength = Math.round(inStrength.read().value());
        if (mode == OutputMode.WEAK) panel.setWeakRedstoneOutput(facing, strength);
        else panel.setStrongRedstoneOutput(facing, strength);
        return true;
    }

    public Direction facing() {
        return facing;
    }

    public OutputMode mode() {
        return mode;
    }

    public NodeRedstoneOutput setData(Direction facing, OutputMode mode) {
        requireDetachedDefinition();
        boolean changed = this.facing != facing || this.mode != mode;
        this.facing = Objects.requireNonNull(facing);
        this.mode = Objects.requireNonNull(mode);
        if (changed) savedStateChanged();
        return this;
    }

    public enum OutputMode {
        WEAK,
        STRONG
    }
}
