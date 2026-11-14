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

package com.leafia.control.controls;

import com.leafia.control.Control;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlPanel;
import com.leafia.control.InstrumentRuntimeSnapshot;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelReadBudget;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeMath.Operation;
import com.leafia.control.nodes.NodeMath;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.types.DataValueFloat;
import com.leafia.sound.CursedSounds;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;

public class LargeSwitch extends Control {

    @Override
    public void receiveEvent(ControlEvent event) {
        if (event.name.equals("ctrl_press")) {
            panel.parent
                    .getControlWorld()
                    .playSound(
                            null,
                            panel.parent.getControlPos(),
                            CursedSounds.SWITCH.get(),
                            SoundSource.BLOCKS,
                            0.5F,
                            1);
        } else if (event.name.equals("tick")) {
            float target = getVar(InstrumentValues.POSITION).value();
            if (Float.isFinite(target)) {
                setVar(
                        InstrumentValues.POSITION,
                        new DataValueFloat(Math.min(Math.max(target, 0), 100)));
                float previous = curLevel;
                curLevel =
                        InstrumentNodes.approach(
                                curLevel, getVar(InstrumentValues.POSITION).value(), increment);
                if (Float.compare(previous, curLevel) != 0) savedStateChanged();
            }
        }
        super.receiveEvent(event);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putFloat("currentLevel", curLevel);
        return super.writeToNBT(tag);
    }

    @Override
    public void readFromNBT(CompoundTag tag, PanelReadBudget budget) {
        super.readFromNBT(tag, budget);
        curLevel = decodeExtraRuntime(tag).value();
    }

    @Override
    public CompoundTag writeClientState(CompoundTag tag) {
        tag.putFloat("currentLevel", curLevel);
        return super.writeClientState(tag);
    }

    @Override
    protected InstrumentRuntimeSnapshot.CurrentLevel decodeExtraRuntime(CompoundTag tag) {
        return InstrumentRuntimeSnapshot.readLevel(tag);
    }

    @Override
    protected void applyExtraRuntime(InstrumentRuntimeSnapshot state) {
        curLevel = ((InstrumentRuntimeSnapshot.CurrentLevel) state).value();
    }

    public float curLevel = 50;

    public LargeSwitch(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.POSITION, new DataValueFloat(0));
    }

    @Override
    public float[] getSize() {
        return new float[] {6, 6, 0.5f};
    }

    public static final float increment = 200 / 7f;

    @Override
    public List<String> getOutEvents() {
        return Collections.singletonList("ctrl_press");
    }

    @Override
    public Control newControl(ControlPanel controlPanel) {
        return new LargeSwitch(name(), registryName, controlPanel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> list) {
        NodeSystem ctrl_press = new NodeSystem(this, NodeSystem.GraphMode.RECEIVE, "ctrl_press");
        {
            NodeGetVar node0 = new NodeGetVar(170, 100, this);
            var node0Value = node0.bindVariable(InstrumentValues.POSITION, false);
            ctrl_press.addNode(node0);

            NodeMath node1 = new NodeMath(230, 120).setData(Operation.SUB);
            node1.operand(0).setDefault(new DataValueFloat(100));
            node1.operand(1).connect(node0Value);
            ctrl_press.addNode(node1);

            NodeSetVar node2 = new NodeSetVar(290, 130, this);
            var node2Value = node2.bindVariable(InstrumentValues.POSITION, false);
            node2Value.connect(node1.result());
            ctrl_press.addNode(node2);
        }
        setGraph(NodeSystem.GraphMode.RECEIVE, "ctrl_press", ctrl_press);
    }
}
