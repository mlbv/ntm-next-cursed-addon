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
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlPanel;
import com.leafia.control.InstrumentRuntimeSnapshot;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelReadBudget;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.NodeConditional;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeInput;
import com.leafia.control.nodes.NodeMath.Operation;
import com.leafia.control.nodes.NodeMath;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.types.DataValueFloat;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

public abstract class LeverBase extends Control {

    @Override
    public void receiveEvent(ControlEvent event) {
        if (event.name.equals("tick")) {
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

    public LeverBase(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.POSITION, new DataValueFloat(50f));
    }

    @Override
    public List<String> getOutEvents() {
        return Collections.singletonList("ctrl_press");
    }

    public static final float increment = 200 / 7f;

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
        NodeSystem ctrl_press = new NodeSystem(this, NodeSystem.GraphMode.RECEIVE, "ctrl_press");
        {
            NodeInput node0 =
                    new NodeInput(170, 100, "Event Data").setSchema(ctrl_press.eventFields());
            ctrl_press.addNode(node0);
            NodeGetVar node1 = new NodeGetVar(170, 150, this);
            var node1Value = node1.bindVariable(InstrumentValues.POSITION, false);
            ctrl_press.addNode(node1);
            NodeConditional node2 = new NodeConditional(230, 110);
            var node2Value = node2.bindValue(ValueType.NUMBER, new DataValueFloat(0));
            node2Value.enable().connect(node0.output(ControlEvents.IS_SNEAKING));
            node2Value.input().setDefault(new DataValueFloat(-10f));
            node2Value.otherwise().setDefault(new DataValueFloat(10f));
            ctrl_press.addNode(node2);
            NodeMath node3 = new NodeMath(290, 130).setData(NodeMath.Operation.ADD);
            node3.operand(0).connect(node2Value.output());
            node3.operand(1).connect(node1Value);
            ctrl_press.addNode(node3);
            NodeSetVar node5 = new NodeSetVar(350, 130, this);
            var node5Value = node5.bindVariable(InstrumentValues.POSITION, false);
            node5Value.connect(node3.result());
            ctrl_press.addNode(node5);
        }
        setGraph(NodeSystem.GraphMode.RECEIVE, "ctrl_press", ctrl_press);
    }
}
