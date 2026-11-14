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

package com.leafia.control;

import com.leafia.control.nodes.*;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeBoolean;
import com.leafia.control.nodes.NodeBuffer;
import com.leafia.control.nodes.NodeCancelEvent;
import com.leafia.control.nodes.NodeCompositeRead;
import com.leafia.control.nodes.NodeCompositeWrite;
import com.leafia.control.nodes.NodeConditional;
import com.leafia.control.nodes.NodeEventBroadcast;
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeIC10;
import com.leafia.control.nodes.NodeInput;
import com.leafia.control.nodes.NodeMath;
import com.leafia.control.nodes.NodeQueryBlock;
import com.leafia.control.nodes.NodeRedstoneInput;
import com.leafia.control.nodes.NodeRedstoneOutput;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.nodes.TypedValueNode;
import com.leafia.control.nodes.cursed.*;
import com.leafia.control.nodes.cursed.NodeAddString;
import com.leafia.control.nodes.cursed.NodeBulkQuery;
import com.leafia.control.nodes.cursed.NodeCache;
import com.leafia.control.nodes.cursed.NodeClock;
import com.leafia.control.nodes.cursed.NodeFormat;
import com.leafia.control.nodes.cursed.NodeGraphAdd;
import com.leafia.control.nodes.cursed.NodeGraphBounds;
import com.leafia.control.nodes.cursed.NodeParseFloat;
import com.leafia.control.nodes.cursed.NodePulse;
import com.leafia.control.nodes.cursed.NodeRNG;
import com.leafia.control.nodes.cursed.NodeRNGDecimal;
import com.leafia.control.nodes.cursed.NodeRoRReceiver;
import com.leafia.control.nodes.cursed.NodeRoRSender;
import com.leafia.control.nodes.cursed.NodeSIPfx;
import com.leafia.control.nodes.cursed.NodeSRLatch;
import com.leafia.control.nodes.cursed.NodeSounder;
import com.leafia.control.nodes.cursed.NodeSubString;
import com.leafia.control.nodes.cursed.NodeSummarizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;

public final class NodeRegistry {
    private NodeRegistry() {}

    public enum Kind {
        INPUT("input"),
        MATH("math"),
        BOOLEAN("boolean"),
        BUFFER("buffer"),
        CONDITIONAL("conditional"),
        FUNCTION("function"),
        COMPOSITE_READ("composite_read"),
        COMPOSITE_WRITE("composite_write"),
        GET_VAR("getVar"),
        SET_VAR("setVar"),
        QUERY_BLOCK("queryBlock"),
        CANCEL_EVENT("cancelEvent"),
        EVENT_BROADCAST("eventBroadcast"),
        REDSTONE_INPUT("redstoneInput"),
        REDSTONE_OUTPUT("redstoneOutput"),
        LEAFIA_IC10("leafia_ic10"),
        LEAFIA_CACHE("leafia_cache"),
        LEAFIA_CLOCK("leafia_clock"),
        LEAFIA_PARSE_FLOAT("leafia_parse_float"),
        LEAFIA_RNG("leafia_rng"),
        LEAFIA_RNG_D("leafia_rng_d"),
        LEAFIA_SUMMARIZER("leafia_summarizer"),
        ADD_STRING("addString"),
        FORMAT("format"),
        SIPFX("sipfx"),
        SUB_STRING("subString"),
        LEAFIA_PULSE("leafia_pulse"),
        LEAFIA_SR_LATCH("leafia_sr_latch"),
        BULK_QUERY("bulkQuery"),
        LEAFIA_GRAPH("leafia_graph"),
        LEAFIA_GRAPH_BOUNDS("leafia_graph_bounds"),
        SOUNDER("sounder"),
        LEAFIA_ROR_RECEIVER("leafia_ror_receiver"),
        LEAFIA_ROR_SENDER("leafia_ror_sender");

        public final String id;

        Kind(String id) {
            this.id = id;
        }

        public static Kind byId(String id) {
            for (Kind kind : values()) if (kind.id.equals(id)) return kind;
            throw new PanelFormatException("Unknown control node: " + id);
        }
    }

    public static Node create(CompoundTag tag, NodeSystem system) {
        Kind kind = Kind.byId(PanelTagRead.text(tag, "nodeType", PanelLimits.MAX_KEY_LENGTH));
        return switch (kind) {
            case INPUT -> new NodeInput(0, 0, "");
            case MATH -> new NodeMath(0, 0);
            case BOOLEAN -> new NodeBoolean(0, 0);
            case BUFFER -> new NodeBuffer(0, 0);
            case CONDITIONAL -> new NodeConditional(0, 0);
            case FUNCTION -> new NodeFunction(0, 0);
            case COMPOSITE_READ -> new NodeCompositeRead(0, 0);
            case COMPOSITE_WRITE -> new NodeCompositeWrite(0, 0);
            case GET_VAR -> new NodeGetVar(0, 0, system.parent);
            case SET_VAR -> new NodeSetVar(0, 0, system.parent);
            case QUERY_BLOCK -> new NodeQueryBlock(0, 0, system.parent);
            case CANCEL_EVENT -> new NodeCancelEvent(0, 0);
            case EVENT_BROADCAST -> new NodeEventBroadcast(0, 0, eventChoices(tag));
            case REDSTONE_INPUT -> new NodeRedstoneInput(0, 0, system.parent);
            case REDSTONE_OUTPUT -> new NodeRedstoneOutput(0, 0);
            case LEAFIA_IC10 -> new NodeIC10(0, 0, system.parent);
            case LEAFIA_CACHE -> new NodeCache(0, 0);
            case LEAFIA_CLOCK -> new NodeClock(0, 0, system.parent.panel.parent.getControlWorld());
            case LEAFIA_PARSE_FLOAT -> new NodeParseFloat(0, 0);
            case LEAFIA_RNG -> new NodeRNG(0, 0, system.parent.panel.parent.getControlWorld());
            case LEAFIA_RNG_D ->
                    new NodeRNGDecimal(0, 0, system.parent.panel.parent.getControlWorld());
            case LEAFIA_SUMMARIZER -> new NodeSummarizer(0, 0);
            case ADD_STRING -> new NodeAddString(0, 0);
            case FORMAT -> new NodeFormat(0, 0);
            case SIPFX -> new NodeSIPfx(0, 0);
            case SUB_STRING -> new NodeSubString(0, 0);
            case LEAFIA_PULSE -> new NodePulse(0, 0);
            case LEAFIA_SR_LATCH -> new NodeSRLatch(0, 0);
            case BULK_QUERY -> new NodeBulkQuery(0, 0, system.parent);
            case LEAFIA_GRAPH -> new NodeGraphAdd(0, 0, system.parent);
            case LEAFIA_GRAPH_BOUNDS -> new NodeGraphBounds(0, 0, system.parent);
            case SOUNDER -> new NodeSounder(0, 0);
            case LEAFIA_ROR_RECEIVER ->
                    new NodeRoRReceiver(0, 0, system.parent.panel.parent.getControlWorld());
            case LEAFIA_ROR_SENDER ->
                    new NodeRoRSender(0, 0, system.parent.panel.parent.getControlWorld());
        };
    }

    public static Node materializeConfiguration(
            PanelEditTransaction.NodeSpec spec, NodeSystem system) {
        try {
            return materializeDeclaredNode(spec, system);
        } catch (GraphEvaluationException problem) {
            if (problem.code() != ControlProblem.VM_STATE_BUDGET) throw problem;
            throw declaredStateLimit(spec, problem.detail());
        } catch (EndpointRefusalException refusal) {
            if (refusal.code() != ControlProblem.VM_STATE_BUDGET) throw refusal;
            throw declaredStateLimit(spec, refusal.detail());
        }
    }

    private static PanelFormatException declaredStateLimit(
            PanelEditTransaction.NodeSpec spec, String detail) {
        return new PanelFormatException(
                EditError.LIMIT_EXCEEDED,
                EditPath.of(EditPath.Field.NODES)
                        .entry(spec.id().toString())
                        .member(EditPath.Field.CONFIGURATION),
                detail);
    }

    private static Node materializeDeclaredNode(
            PanelEditTransaction.NodeSpec spec, NodeSystem system) {
        Node node =
                switch (spec.configuration()) {
                    case PanelEditTransaction.NoConfiguration _ ->
                            materializeUnconfigured(spec.kind(), system);
                    case PanelEditTransaction.EventInput input ->
                            new NodeInput(0, 0, "")
                                    .setName(input.name())
                                    .setSchema(system.eventFields());
                    case PanelEditTransaction.MathConfiguration math ->
                            new NodeMath(0, 0).setData(math.operation());
                    case PanelEditTransaction.BooleanConfiguration bool ->
                            new NodeBoolean(0, 0).setData(bool.operation());
                    case PanelEditTransaction.BufferConfiguration buffer ->
                            new NodeBuffer(0, 0).setValueKind(buffer.kind());
                    case PanelEditTransaction.ValueConfiguration value -> {
                        TypedValueNode typed =
                                switch (spec.kind()) {
                                    case CONDITIONAL -> new NodeConditional(0, 0);
                                    case COMPOSITE_READ -> new NodeCompositeRead(0, 0);
                                    case LEAFIA_CACHE -> new NodeCache(0, 0);
                                    default -> throw invalidConfiguration(spec.kind());
                                };
                        yield typed.setValuePrototype(value.prototype());
                    }
                    case PanelEditTransaction.VariableConfiguration variable ->
                            switch (spec.kind()) {
                                case GET_VAR ->
                                        new NodeGetVar(0, 0, system.parent)
                                                .setData(variable.name(), variable.global());
                                default -> throw invalidConfiguration(spec.kind());
                            };
                    case PanelEditTransaction.AssignmentConfiguration assignment -> {
                        if (spec.kind() != Kind.SET_VAR) throw invalidConfiguration(spec.kind());
                        yield new NodeSetVar(0, 0, system.parent)
                                .setData(assignment.name(), assignment.global())
                                .setGuarded(assignment.guarded());
                    }
                    case PanelEditTransaction.QueryConfiguration query ->
                            new NodeQueryBlock(0, 0, system.parent)
                                    .setQuery(query.link(), query.property(), query.prototype());
                    case PanelEditTransaction.BroadcastConfiguration broadcast -> {
                        var output =
                                new NodeEventBroadcast(
                                        0,
                                        0,
                                        broadcast.choices().stream()
                                                .map(ControlEvent::getRegisteredEvent)
                                                .toList());
                        output.setEvent(broadcast.event());
                        yield output;
                    }
                    case PanelEditTransaction.RedstoneRead redstone ->
                            new NodeRedstoneInput(0, 0, system.parent)
                                    .setData(redstone.facing(), redstone.mode());
                    case PanelEditTransaction.RedstoneWrite redstone ->
                            new NodeRedstoneOutput(0, 0)
                                    .setData(redstone.facing(), redstone.mode());
                    case PanelEditTransaction.AggregateConfiguration aggregate ->
                            new NodeSummarizer(0, 0).setCombineMethod(aggregate.method());
                    case PanelEditTransaction.BulkQueryConfiguration query ->
                            new NodeBulkQuery(0, 0, system.parent)
                                    .setData(query.property(), query.method());
                    case PanelEditTransaction.FormatConfiguration format ->
                            new NodeFormat(0, 0).setData(format.format());
                    case PanelEditTransaction.PulseConfiguration pulse ->
                            new NodePulse(0, 0).setMode(pulse.mode());
                    case PanelEditTransaction.SoundConfiguration sound ->
                            new NodeSounder(0, 0).setSound(sound.sound());
                    case PanelEditTransaction.ProgramConfiguration program -> {
                        var script = new NodeIC10(0, 0, system.parent);
                        script.program.setSource(program.source());
                        yield script;
                    }
                };
        if (!node.type().equals(spec.kind().id)) throw invalidConfiguration(spec.kind());
        node.setId(spec.id());
        node.setPosition(spec.x(), spec.y());
        return node;
    }

    private static Node materializeUnconfigured(Kind kind, NodeSystem system) {
        return switch (kind) {
            case FUNCTION,
                    COMPOSITE_WRITE,
                    CANCEL_EVENT,
                    LEAFIA_CLOCK,
                    LEAFIA_PARSE_FLOAT,
                    LEAFIA_RNG,
                    LEAFIA_RNG_D,
                    ADD_STRING,
                    SIPFX,
                    SUB_STRING,
                    LEAFIA_SR_LATCH,
                    LEAFIA_GRAPH,
                    LEAFIA_GRAPH_BOUNDS,
                    LEAFIA_ROR_RECEIVER,
                    LEAFIA_ROR_SENDER -> {
                var declaration = new CompoundTag();
                declaration.putString("nodeType", kind.id);
                yield create(declaration, system);
            }
            default -> throw invalidConfiguration(kind);
        };
    }

    private static PanelFormatException invalidConfiguration(Kind kind) {
        return new PanelFormatException("Invalid configuration for node " + kind.id);
    }

    public static PanelEditTransaction.Configuration captureConfiguration(Node node) {
        return switch (node) {
            case NodeInput input -> new PanelEditTransaction.EventInput(input.name());
            case NodeMath math -> new PanelEditTransaction.MathConfiguration(math.operation());
            case NodeBoolean bool ->
                    new PanelEditTransaction.BooleanConfiguration(bool.operation());
            case NodeBuffer buffer ->
                    new PanelEditTransaction.BufferConfiguration(buffer.valueKind());
            case TypedValueNode typed ->
                    new PanelEditTransaction.ValueConfiguration(typed.valuePrototype());
            case NodeGetVar variable ->
                    new PanelEditTransaction.VariableConfiguration(
                            variable.global(), variable.variableName());
            case NodeSetVar variable ->
                    new PanelEditTransaction.AssignmentConfiguration(
                            variable.global(), variable.variableName(), variable.guarded());
            case NodeQueryBlock query ->
                    new PanelEditTransaction.QueryConfiguration(
                            query.queryLink(), query.dataName(), query.queryPrototype());
            case NodeEventBroadcast broadcast ->
                    new PanelEditTransaction.BroadcastConfiguration(
                            broadcast.eventName(), broadcast.broadcastChoices());
            case NodeRedstoneInput redstone ->
                    new PanelEditTransaction.RedstoneRead(redstone.facing(), redstone.mode());
            case NodeRedstoneOutput redstone ->
                    new PanelEditTransaction.RedstoneWrite(redstone.facing(), redstone.mode());
            case NodeSummarizer summary ->
                    new PanelEditTransaction.AggregateConfiguration(summary.combineMethod());
            case NodeBulkQuery query ->
                    new PanelEditTransaction.BulkQueryConfiguration(
                            query.combineMethod(), query.dataName());
            case NodeFormat format -> new PanelEditTransaction.FormatConfiguration(format.format());
            case NodePulse pulse -> new PanelEditTransaction.PulseConfiguration(pulse.mode());
            case NodeSounder sound -> new PanelEditTransaction.SoundConfiguration(sound.sound());
            case NodeIC10 program ->
                    new PanelEditTransaction.ProgramConfiguration(program.program.source(), false);
            default ->
                    switch (Kind.byId(node.type())) {
                        case FUNCTION,
                                COMPOSITE_WRITE,
                                CANCEL_EVENT,
                                LEAFIA_CLOCK,
                                LEAFIA_PARSE_FLOAT,
                                LEAFIA_RNG,
                                LEAFIA_RNG_D,
                                ADD_STRING,
                                SIPFX,
                                SUB_STRING,
                                LEAFIA_SR_LATCH,
                                LEAFIA_GRAPH,
                                LEAFIA_GRAPH_BOUNDS,
                                LEAFIA_ROR_RECEIVER,
                                LEAFIA_ROR_SENDER ->
                                new PanelEditTransaction.NoConfiguration();
                        default ->
                                throw new PanelFormatException(
                                        "Unsupported node configuration: " + node.type());
                    };
        };
    }

    private static List<ControlEvent> eventChoices(CompoundTag node) {
        CompoundTag choices = PanelTagRead.compound(node, "itemList");
        if (choices.isEmpty() || choices.size() > PanelLimits.MAX_BROADCAST_EVENTS)
            throw new PanelFormatException("Invalid broadcast event count: " + choices.size());
        List<ControlEvent> events = new ArrayList<>();
        Set<String> unique = new HashSet<>();
        for (int i = 0; i < choices.size(); i++) {
            String eventName = PanelTagRead.text(choices, "item" + i, PanelLimits.MAX_KEY_LENGTH);
            if (!unique.add(eventName))
                throw new PanelFormatException("Duplicate broadcast event: " + eventName);
            events.add(ControlEvent.getRegisteredEvent(eventName));
        }
        return events;
    }
}
