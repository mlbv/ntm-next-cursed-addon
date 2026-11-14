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

import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlProvider;
import com.leafia.control.InputPort;
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.PortEdits;
import com.leafia.control.types.DataValueBoolean;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public class NodeEventBroadcast extends NodeOutput {
    private String eventName;
    private final List<String> broadcastableEvents;
    private List<InputPort<?>> eventInputs = List.of();
    private InputPort<DataValueBoolean> cancel;

    public NodeEventBroadcast(float x, float y, List<ControlEvent> choices) {
        super(x, y);
        if (choices.isEmpty() || choices.size() > PanelLimits.MAX_BROADCAST_EVENTS)
            throw new PanelFormatException("Invalid broadcast event count: " + choices.size());
        broadcastableEvents = choices.stream().map(event -> event.name).toList();
        if (new HashSet<>(broadcastableEvents).size() != broadcastableEvents.size())
            throw new PanelFormatException("Duplicate broadcast event choices");
        editorElements = 1;
        setEvent(broadcastableEvents.getFirst());
    }

    @Override
    public String type() {
        return "eventBroadcast";
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("eventName", eventName);
        CompoundTag choices = new CompoundTag();
        for (int i = 0; i < broadcastableEvents.size(); i++)
            choices.putString("item" + i, broadcastableEvents.get(i));
        tag.put("itemList", choices);
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        setEvent(PanelTagRead.text(tag, "eventName", PanelLimits.MAX_KEY_LENGTH));
        super.readFromNBT(tag, system);
    }

    @Override
    public boolean doOutput(
            ControlProvider from,
            Map<String, NodeSystem> sendNodeMap,
            Map<String, BlockPos> links) {
        ControlEvent event = ControlEvent.newEvent(eventName);
        for (InputPort<?> port : eventInputs) event.setDynamic(port.name, port.read());
        if (cancel.read().value()) return true;
        ControlEventSystem events = ControlEventSystem.get(from.getControlWorld());
        NodeSystem sender = sendNodeMap == null ? null : sendNodeMap.get(eventName);
        if (sender == null) events.broadcastEvent(from.getControlPos(), event, links.values());
        else {
            int receiverIndex = 0;
            for (BlockPos position : links.values()) {
                if (sender.executeSend(from, sendNodeMap, links, event, receiverIndex++))
                    events.broadcastEvent(from.getControlPos(), event, position);
            }
        }
        return true;
    }

    public List<String> broadcastChoices() {
        return broadcastableEvents;
    }

    public String eventName() {
        return eventName;
    }

    public void setEvent(String name) {
        requireDetachedDefinition();
        Objects.requireNonNull(name);
        if (!broadcastableEvents.contains(name))
            throw new PanelFormatException("Event is not in this broadcast palette: " + name);
        ControlEvent event = ControlEvent.getRegisteredEvent(name);
        boolean changed = !name.equals(eventName);
        for (NodeConnection<?> port : inputs) PortEdits.disconnect(port);
        resetInputs();
        eventName = name;
        List<InputPort<?>> declared = new ArrayList<>();
        for (var key : ControlEvents.definition(name).fields())
            declared.add(ValuePrototype.logicalInput(this, key));
        eventInputs = List.copyOf(declared);
        cancel = inputTruth("Cancel", false);
        recalcSize();
        resetEvaluation();
        if (changed) savedStateChanged();
    }
}
