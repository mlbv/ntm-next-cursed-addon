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
import com.leafia.control.NodeSystem;
import com.leafia.control.nodes.NodeBoolean;
import com.leafia.control.nodes.NodeBuffer;
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.nodes.cursed.NodeSounder.NodeSnd;
import com.leafia.control.nodes.cursed.NodeSounder;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import java.util.Collections;
import java.util.List;

public class LargeButton extends Control {

    public LargeButton(String name, String registryName, ControlPanel panel) {
        super(name, registryName, panel);
        declareVariable(InstrumentValues.IS_PUSHED, new DataValueBoolean(false));
        declareVariable(InstrumentValues.IS_LIT, new DataValueBoolean(false));
    }

    @Override
    public float[] getSize() {
        return new float[] {6, 6, 0.5f};
    }

    @Override
    public List<String> getOutEvents() {
        return Collections.singletonList("ctrl_press");
    }

    @Override
    public Control newControl(ControlPanel controlPanel) {
        return new LargeButton(name(), registryName, controlPanel);
    }

    @Override
    public void populateDefaultNodes(List<ControlEvent> receiveEvents) {
        NodeSystem ctrl_press = new NodeSystem(this, NodeSystem.GraphMode.RECEIVE, "ctrl_press");
        {
            NodeSounder node0 = new NodeSounder(230, 90 - (140 - 90));
            node0.setSound(NodeSnd.BUTTON);
            ctrl_press.addNode(node0);

            NodeBoolean nodeBruh = new NodeBoolean(170, 100).setData(NodeBoolean.BoolOperation.NOT);
            ctrl_press.addNode(nodeBruh);

            NodeSetVar node2 = new NodeSetVar(230, 140, this);
            var node2Value = node2.bindVariable(InstrumentValues.IS_LIT, false);
            node2Value.connect(nodeBruh.result());
            ctrl_press.addNode(node2);
            NodeSetVar node3 = new NodeSetVar(230, 90, this);
            var node3Value = node3.bindVariable(InstrumentValues.IS_PUSHED, false);
            node3Value.connect(nodeBruh.result());
            ctrl_press.addNode(node3);
        }
        setGraph(NodeSystem.GraphMode.RECEIVE, "ctrl_press", ctrl_press);
        NodeSystem tick = new NodeSystem(this, NodeSystem.GraphMode.RECEIVE, "tick");
        {
            NodeGetVar node0 = new NodeGetVar(170, 100, this);
            var node0Value = node0.bindVariable(InstrumentValues.IS_PUSHED, false);
            tick.addNode(node0);
            NodeBuffer node1 = new NodeBuffer(230, 120);
            node1.booleanInput().connect(node0Value);
            node1.delay().setDefault(new DataValueFloat(45));
            tick.addNode(node1);
            NodeFunction node2 = new NodeFunction(290, 130);
            NodeSystem node2_subsystem = new NodeSystem(this);
            {
                InstrumentNodes.reset(node2_subsystem, InstrumentValues.IS_PUSHED, 290, 90);
                InstrumentNodes.reset(node2_subsystem, InstrumentValues.IS_LIT, 290, 140);
            }
            node2.enable().connect(node1.booleanOutput());
            tick.addNode(node2);
            tick.replaceFunctionBody(node2, node2_subsystem);
        }
        setGraph(NodeSystem.GraphMode.RECEIVE, "tick", tick);
    }
}
