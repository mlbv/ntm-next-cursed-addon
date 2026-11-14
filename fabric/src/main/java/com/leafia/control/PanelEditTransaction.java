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

import com.leafia.control.controls.InstrumentValues;
import com.leafia.control.ic10.IC10Program;
import com.leafia.control.ic10.IC10Source;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeBoolean.BoolOperation;
import com.leafia.control.nodes.NodeBuffer.SignalKind;
import com.leafia.control.nodes.NodeMath.Operation;
import com.leafia.control.nodes.NodeRedstoneInput.ReadMode;
import com.leafia.control.nodes.NodeRedstoneOutput.OutputMode;
import com.leafia.control.nodes.cursed.NodeBulkQuery.CombineMethod;
import com.leafia.control.nodes.cursed.NodePulse.PulseMode;
import com.leafia.control.nodes.cursed.NodeSounder.NodeSnd;
import com.leafia.control.types.DataValue.DataType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueCodec;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.control.types.DataValueString;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;

public final class PanelEditTransaction {
    private PanelEditTransaction() {}

    public static Document captureDefinition(ControlPanel panel) {
        return captureDefinition(panel, Set.of());
    }

    public static Document captureDefinition(ControlPanel panel, Set<UUID> programResets) {
        var state = new CaptureState(programResets);
        count(
                panel.controls.size(),
                PanelLimits.MAX_CONTROLS,
                EditPath.of(EditPath.Field.CONTROLS));
        var instruments = new ArrayList<Instrument>();
        for (var control : panel.controls) instruments.add(captureInstrument(control, state));
        return new Document(
                new Geometry(
                        panel.height(),
                        panel.angle(),
                        panel.aOffset(),
                        panel.bOffset(),
                        panel.cOffset(),
                        panel.dOffset()),
                prototypes(panel.globalVars),
                instruments);
    }

    public static ControlPanel materializeDefinition(
            ControlProvider parent, CompoundTag definition) {
        return materializeDefinition(parent, decode(definition));
    }

    public static ControlPanel materializeDefinition(ControlProvider parent, Document definition) {
        try {
            return materializeCheckedDefinition(parent, definition);
        } catch (EndpointRefusalException refusal) {
            throw expectedBudgetRefusal(refusal);
        }
    }

    private static ControlPanel materializeCheckedDefinition(
            ControlProvider parent, Document definition) {
        requireCanonicalPrototypes(definition);
        var geometry = definition.geometry;
        var panel =
                new ControlPanel(
                        parent,
                        geometry.height,
                        geometry.angle,
                        geometry.a,
                        geometry.b,
                        geometry.c,
                        geometry.d);
        definition.globals.forEach((name, value) -> panel.setVar(name, prototype(value)));
        var state = new CaptureState();
        count(
                definition.controls.size(),
                PanelLimits.MAX_CONTROLS,
                EditPath.of(EditPath.Field.CONTROLS));
        for (var instrument : definition.controls)
            panel.addControl(materializeInstrument(panel, instrument, state));
        PanelEditValidation.validate(panel);
        return panel;
    }

    public static Instrument captureInstrumentDefinition(Control source) {
        return captureInstrument(source, new CaptureState());
    }

    private static Instrument captureInstrument(Control control, CaptureState state) {
        state.claim(control.id());
        var links = new LinkedHashMap<String, BlockPos>();
        control.taggedLinks.forEach((name, position) -> links.put(name, position.immutable()));
        return new Instrument(
                control.id(),
                control.registryName,
                control.name(),
                control.posX(),
                control.posY(),
                prototypes(control.vars),
                control.customVarNames,
                control.getConfigs(),
                links,
                captureGraphs(control.sendNodeMap, state),
                captureGraphs(control.receiveNodeMap, state));
    }

    private static Control materializeInstrument(
            ControlPanel panel, Instrument definition, CaptureState state) {
        state.claim(definition.id);
        var control = ControlRegistry.getNew(definition.type, panel);
        control.setId(definition.id);
        control.setName(definition.name);
        control.setPosition(definition.x, definition.y);
        control.applyConfigs(definition.configuration);
        var prepared = control.prepareEditorVariables(initialVariables(definition, control));
        if (!prepared.customNames().equals(definition.customVariables))
            throw invalid("Custom variable declarations differ from their code-owned schema");
        control.installEditorVariables(prepared);
        definition.links.forEach((name, position) -> control.setLink(name, position.immutable()));
        materializeGraphs(control, definition.send, true, state);
        materializeGraphs(control, definition.receive, false, state);
        return control;
    }

    public static Control copyInstrument(ControlPanel target, Control source) {
        return copyInstrument(target, captureInstrumentDefinition(source));
    }

    public static Control copyInstrument(ControlPanel target, Instrument definition) {
        var copy = materializeInstrument(target, definition, new CaptureState());
        copy.setId(UUID.randomUUID());
        copy.sendNodeMap.values().forEach(NodeSystem::regenerateIds);
        copy.receiveNodeMap.values().forEach(NodeSystem::regenerateIds);
        return copy;
    }

    private static void materializeGraphs(
            Control control, Map<String, Graph> definitions, boolean send, CaptureState state) {
        for (var entry : definitions.entrySet()) {
            registeredEvent(entry.getKey());
            var system =
                    new NodeSystem(
                            control,
                            send ? NodeSystem.GraphMode.SEND : NodeSystem.GraphMode.RECEIVE,
                            entry.getKey());
            control.setGraph(
                    send ? NodeSystem.GraphMode.SEND : NodeSystem.GraphMode.RECEIVE,
                    entry.getKey(),
                    system);
            materializeGraph(system, entry.getValue(), 0, state);
        }
    }

    private static void materializeGraph(
            NodeSystem system, Graph definition, int depth, CaptureState state) {
        if (depth > PanelLimits.MAX_GRAPH_DEPTH)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.NODES),
                    "Function graph depth exceeds its limit");
        count(
                definition.nodes.size(),
                PanelLimits.MAX_NODES - state.nodes,
                EditPath.of(EditPath.Field.NODES));
        state.nodes += definition.nodes.size();
        for (var spec : definition.nodes) {
            state.claim(spec.id);
            var node = NodeRegistry.materializeConfiguration(spec, system);
            PanelEditValidation.validateEditorBounds(node);
            system.addNode(node);
        }
        for (var index = 0; index < definition.nodes.size(); index++) {
            var spec = definition.nodes.get(index);
            var node = system.nodes.get(index);
            applyDeclaredPorts(node.inputs, spec.inputs, true);
            applyDeclaredPorts(node.outputs, spec.outputs, false);
            for (var input : spec.inputs) {
                if (input.source == -1) {
                    if (input.output != -1 || input.line)
                        throw invalid("Invalid unconnected input");
                    continue;
                }
                if (input.source < 0 || input.source >= system.nodes.size())
                    throw invalid("Input source leaves its graph");
                var source = system.nodes.get(input.source);
                if (input.output < 0 || input.output >= source.outputs.size())
                    throw invalid("Input output index is outside its schema");
                PortEdits.connect(node.inputs.get(input.index), source, input.output, input.line);
            }
            if (spec.kind == NodeRegistry.Kind.FUNCTION) {
                if (spec.nested == null) throw invalid("Function definition omits its body");
                materializeGraph(system.subSystems.get(node), spec.nested, depth + 1, state);
            } else if (spec.nested != null) throw invalid("Only functions own graph bodies");
        }
        system.compileEvaluationPlan();
    }

    private static void applyDeclaredPorts(
            List<NodeConnection<?>> declared, List<PortSpec> definition, boolean input) {
        if (declared.size() != definition.size())
            throw invalid("Port count differs from the code-owned schema");
        for (var index = 0; index < declared.size(); index++) {
            var port = declared.get(index);
            var spec = definition.get(index);
            if (!port.name.equals(spec.name)
                    || port.index != spec.index
                    || port.isInput != input
                    || spec.input != input
                    || port.type != spec.type)
                throw invalid("Port definition differs from the code-owned schema");
            if (input) PortEdits.setDefault(port, spec.value);
            else {
                port.valueType.check(spec.value);
                if (spec.source != -1 || spec.output != -1 || spec.line)
                    throw invalid("An output cannot own an input edge");
            }
        }
    }

    static PanelFormatException expectedBudgetRefusal(EndpointRefusalException refusal) {
        if (refusal.code() != ControlProblem.VM_STATE_BUDGET) throw refusal;
        return new PanelFormatException(
                EditError.LIMIT_EXCEEDED,
                EditPath.of(EditPath.Field.DOCUMENT),
                "Panel value-state budget exceeded",
                refusal);
    }

    public static Graph captureGraphDefinition(NodeSystem system) {
        return captureGraph(system, 0, new CaptureState());
    }

    public static void materializeGraphDefinition(NodeSystem target, Graph definition) {
        if (!target.nodes.isEmpty())
            throw new IllegalStateException("A graph definition needs an empty target");
        try {
            materializeGraph(target, definition, 0, new CaptureState());
        } catch (EndpointRefusalException refusal) {
            throw expectedBudgetRefusal(refusal);
        }
    }

    private static Map<String, Graph> captureGraphs(
            Map<String, NodeSystem> systems, CaptureState state) {
        var result = new LinkedHashMap<String, Graph>();
        systems.forEach((event, system) -> result.put(event, captureGraph(system, 0, state)));
        return result;
    }

    private static Graph captureGraph(NodeSystem system, int depth, CaptureState state) {
        if (depth > PanelLimits.MAX_GRAPH_DEPTH)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.NODES),
                    "Function graph depth exceeds its limit");
        count(
                system.nodes.size(),
                PanelLimits.MAX_NODES - state.nodes,
                EditPath.of(EditPath.Field.NODES));
        state.nodes += system.nodes.size();
        var indices = new IdentityHashMap<Node, Integer>();
        for (var index = 0; index < system.nodes.size(); index++)
            indices.put(system.nodes.get(index), index);
        var nodes = new ArrayList<NodeSpec>();
        for (var node : system.nodes) {
            state.claim(node.id());
            PanelEditValidation.validateEditorBounds(node);
            var kind = nodeKind(node.type());
            var configuration = NodeRegistry.captureConfiguration(node);
            configuration =
                    switch (configuration) {
                        case ValueConfiguration value ->
                                new ValueConfiguration(prototype(value.prototype));
                        case QueryConfiguration query ->
                                new QueryConfiguration(
                                        query.link, query.property, prototype(query.prototype));
                        case ProgramConfiguration program ->
                                new ProgramConfiguration(
                                        program.source, state.programResets.contains(node.id()));
                        default -> configuration;
                    };
            if (configuration instanceof ProgramConfiguration program) {
                state.programBytes += IC10Source.byteLength(program.source);
                count(
                        state.programBytes,
                        PanelLimits.MAX_PAYLOAD_BYTES,
                        EditPath.of(EditPath.Field.PROGRAM));
            }
            nodes.add(
                    new NodeSpec(
                            node.id(),
                            kind,
                            node.posX(),
                            node.posY(),
                            configuration,
                            capturePorts(node.inputs, indices, true),
                            capturePorts(node.outputs, indices, false),
                            kind == NodeRegistry.Kind.FUNCTION
                                    ? captureGraph(system.subSystems.get(node), depth + 1, state)
                                    : null));
        }
        return new Graph(nodes);
    }

    private static List<PortSpec> capturePorts(
            List<NodeConnection<?>> ports, Map<Node, Integer> indices, boolean input) {
        count(
                ports.size(),
                PanelLimits.MAX_PORTS,
                EditPath.of(input ? EditPath.Field.INPUTS : EditPath.Field.OUTPUTS));
        var result = new ArrayList<PortSpec>();
        for (var port : ports) {
            if (input)
                PanelEditValidation.validateConnection((InputPort<?>) port, indices.keySet());
            var source = port.sourceNode();
            var index = source == null ? -1 : indices.get(source);
            result.add(
                    new PortSpec(
                            port.name,
                            port.index,
                            input,
                            port.type,
                            input ? port.defaultValue() : prototype(port.defaultValue()),
                            index,
                            port.sourceIndex(),
                            port.drawsLine()));
        }
        return result;
    }

    private static Map<String, DataValue> prototypes(Map<String, DataValue> values) {
        count(values.size(), PanelLimits.MAX_VARIABLES, EditPath.of(EditPath.Field.VARIABLES));
        var result = new LinkedHashMap<String, DataValue>();
        values.forEach(
                (name, value) -> {
                    key(name);
                    result.put(name, prototype(value));
                });
        return result;
    }

    private static DataValue prototype(DataValue value) {
        return switch (value) {
            case DataValueFloat _ -> new DataValueFloat(0);
            case DataValueBoolean _ -> new DataValueBoolean(false);
            case DataValueString _ -> new DataValueString("");
            case DataValueComposite _ -> new DataValueComposite();
            case DataValueEnum<?> entry -> enumPrototype(entry);
        };
    }

    private static <E extends Enum<E>> DataValueEnum<E> enumPrototype(DataValueEnum<E> value) {
        return new DataValueEnum<>(value.enumClass().getEnumConstants()[0]);
    }

    private static final class CaptureState {
        private final Set<UUID> ids = new HashSet<>();
        private final Set<UUID> programResets;

        private CaptureState() {
            this(Set.of());
        }

        private CaptureState(Set<UUID> programResets) {
            this.programResets = Set.copyOf(programResets);
        }

        private int nodes;
        private int programBytes;

        private void claim(UUID id) {
            if (!ids.add(id))
                throw new PanelFormatException(
                        EditError.INVALID_IDENTITY,
                        EditPath.of(EditPath.Field.IDENTITY),
                        "Duplicate panel identity " + id);
        }
    }

    public record Geometry(float height, float angle, float a, float b, float c, float d) {
        void write(CompoundTag tag) {
            tag.putFloat("height", height);
            tag.putFloat("angle", angle);
            tag.putFloat("a_offset", a);
            tag.putFloat("b_offset", b);
            tag.putFloat("c_offset", c);
            tag.putFloat("d_offset", d);
        }
    }

    public record Document(
            Geometry geometry, Map<String, DataValue> globals, List<Instrument> controls) {
        public Document {
            globals = ordered(globals);
            controls = List.copyOf(controls);
        }

        public CompoundTag encode() {
            var tag = new CompoundTag();
            geometry.write(tag);
            tag.put("globalvars", DataValueCodec.encodeMap(globals));
            var instruments = new CompoundTag();
            for (var index = 0; index < controls.size(); index++)
                instruments.put("control" + index, controls.get(index).encode());
            tag.put("controls", instruments);
            return tag;
        }
    }

    public record Instrument(
            UUID id,
            String type,
            String name,
            float x,
            float y,
            Map<String, DataValue> variables,
            Set<String> customVariables,
            Map<String, DataValue> configuration,
            Map<String, BlockPos> links,
            Map<String, Graph> send,
            Map<String, Graph> receive) {
        public Instrument {
            variables = ordered(variables);
            customVariables = Collections.unmodifiableSet(new LinkedHashSet<>(customVariables));
            configuration = ordered(configuration);
            links = ordered(links);
            send = ordered(send);
            receive = ordered(receive);
        }

        CompoundTag encode() {
            var tag = new CompoundTag();
            tag.putString("id", id.toString());
            tag.putString("name", type);
            tag.putString("myName", name);
            tag.putFloat("X", x);
            tag.putFloat("Y", y);
            tag.put("vars", DataValueCodec.encodeMap(variables));
            tag.put("configs", DataValueCodec.encodeMap(configuration));
            var custom = new CompoundTag();
            var index = 0;
            for (var key : customVariables) custom.putString("var" + index++, key);
            tag.put("customvars", custom);
            var targets = new CompoundTag();
            links.forEach(
                    (key, pos) ->
                            targets.putIntArray(
                                    key, new int[] {pos.getX(), pos.getY(), pos.getZ()}));
            tag.put("taglnk", targets);
            tag.put("SN", graphs(send));
            tag.put("RN", graphs(receive));
            return tag;
        }
    }

    public record Graph(List<NodeSpec> nodes) {
        public Graph {
            nodes = List.copyOf(nodes);
        }

        CompoundTag encode() {
            var tag = new CompoundTag();
            var table = new CompoundTag();
            for (var index = 0; index < nodes.size(); index++)
                table.put("n" + index, nodes.get(index).encode());
            tag.put("N", table);
            return tag;
        }
    }

    public sealed interface Configuration
            permits NoConfiguration,
                    EventInput,
                    MathConfiguration,
                    BooleanConfiguration,
                    BufferConfiguration,
                    ValueConfiguration,
                    VariableConfiguration,
                    AssignmentConfiguration,
                    QueryConfiguration,
                    BroadcastConfiguration,
                    RedstoneRead,
                    RedstoneWrite,
                    AggregateConfiguration,
                    BulkQueryConfiguration,
                    FormatConfiguration,
                    PulseConfiguration,
                    SoundConfiguration,
                    ProgramConfiguration {}

    public record NoConfiguration() implements Configuration {}

    public record EventInput(String name) implements Configuration {}

    public record MathConfiguration(Operation operation) implements Configuration {}

    public record BooleanConfiguration(BoolOperation operation) implements Configuration {}

    public record BufferConfiguration(SignalKind kind) implements Configuration {}

    public record ValueConfiguration(DataValue prototype) implements Configuration {}

    public record VariableConfiguration(boolean global, String name) implements Configuration {}

    public record AssignmentConfiguration(boolean global, String name, boolean guarded)
            implements Configuration {}

    public record QueryConfiguration(String link, String property, DataValue prototype)
            implements Configuration {}

    public record BroadcastConfiguration(String event, List<String> choices)
            implements Configuration {
        public BroadcastConfiguration {
            choices = List.copyOf(choices);
        }
    }

    public record RedstoneRead(Direction facing, ReadMode mode) implements Configuration {}

    public record RedstoneWrite(Direction facing, OutputMode mode) implements Configuration {}

    public record AggregateConfiguration(CombineMethod method) implements Configuration {}

    public record BulkQueryConfiguration(CombineMethod method, String property)
            implements Configuration {}

    public record FormatConfiguration(String format) implements Configuration {}

    public record PulseConfiguration(PulseMode mode) implements Configuration {}

    public record SoundConfiguration(NodeSnd sound) implements Configuration {}

    public record ProgramConfiguration(String source, boolean reset) implements Configuration {}

    public record NodeSpec(
            UUID id,
            NodeRegistry.Kind kind,
            float x,
            float y,
            Configuration configuration,
            List<PortSpec> inputs,
            List<PortSpec> outputs,
            Graph nested) {
        public NodeSpec {
            inputs = List.copyOf(inputs);
            outputs = List.copyOf(outputs);
        }

        CompoundTag encode() {
            var tag = new CompoundTag();
            tag.putString("id", id.toString());
            tag.putString("nodeType", kind.id);
            tag.putFloat("X", x);
            tag.putFloat("Y", y);
            tag.put("in", ports(inputs));
            tag.put("out", ports(outputs));
            switch (configuration) {
                case NoConfiguration _ -> {}
                case EventInput input -> tag.putString("name", input.name);
                case MathConfiguration math -> tag.putString("op", math.operation.name());
                case BooleanConfiguration bool -> tag.putString("op", bool.operation.name());
                case BufferConfiguration buffer -> tag.putString("valueKind", buffer.kind.name());
                case ValueConfiguration value ->
                        tag.put("valuePrototype", value.prototype.writeToNBT());
                case VariableConfiguration variable -> {
                    tag.putBoolean("global", variable.global);
                    tag.putString("varName", variable.name);
                }
                case AssignmentConfiguration assignment -> {
                    tag.putBoolean("global", assignment.global);
                    tag.putString("varName", assignment.name);
                    tag.putBoolean("guarded", assignment.guarded);
                }
                case QueryConfiguration query -> {
                    tag.putString("blockPos", query.link);
                    tag.putString("dataName", query.property);
                    tag.put("queryType", query.prototype.writeToNBT());
                }
                case BroadcastConfiguration broadcast -> {
                    tag.putString("eventName", broadcast.event);
                    var choices = new CompoundTag();
                    for (var index = 0; index < broadcast.choices.size(); index++)
                        choices.putString("item" + index, broadcast.choices.get(index));
                    tag.put("itemList", choices);
                }
                case RedstoneRead redstone -> {
                    tag.putString("facing", redstone.facing.name());
                    tag.putString("mode", redstone.mode.name());
                }
                case RedstoneWrite redstone -> {
                    tag.putString("facing", redstone.facing.name());
                    tag.putString("mode", redstone.mode.name());
                }
                case AggregateConfiguration aggregate ->
                        tag.putString("combineMethod", aggregate.method.name());
                case BulkQueryConfiguration query -> {
                    tag.putString("combineMethod", query.method.name());
                    tag.putString("dataName", query.property);
                }
                case FormatConfiguration format -> tag.putString("format", format.format);
                case PulseConfiguration pulse -> tag.putString("mode", pulse.mode.name());
                case SoundConfiguration sound -> tag.putString("sound", sound.sound.name());
                case ProgramConfiguration program -> {
                    tag.putByteArray("compressed", IC10Source.encode(program.source));
                    if (program.reset) tag.putBoolean("editorReset", true);
                }
            }
            if (nested != null) tag.put("SS", nested.encode());
            return tag;
        }
    }

    public record PortSpec(
            String name,
            int index,
            boolean input,
            DataType type,
            DataValue value,
            int source,
            int output,
            boolean line) {
        CompoundTag encode() {
            var tag = new CompoundTag();
            tag.putString("name", name);
            tag.putInt("idx", index);
            tag.putBoolean("in", input);
            tag.putString("T", type.id());
            tag.put("D", value.writeToNBT());
            tag.putInt("Ni", source);
            tag.putInt("Ci", output);
            tag.putBoolean("DL", line);
            return tag;
        }
    }

    public static Document decode(CompoundTag tag) {
        keys(
                tag,
                "height",
                "angle",
                "a_offset",
                "b_offset",
                "c_offset",
                "d_offset",
                "globalvars",
                "controls");
        var geometry =
                new Geometry(
                        number(tag, "height"),
                        number(tag, "angle"),
                        number(tag, "a_offset"),
                        number(tag, "b_offset"),
                        number(tag, "c_offset"),
                        number(tag, "d_offset"));
        var state = new DecodeState();
        var controls = new ArrayList<Instrument>();
        var table = compound(tag, "controls");
        count(table.size(), PanelLimits.MAX_CONTROLS, EditPath.of(EditPath.Field.CONTROLS));
        for (var index = 0; index < table.size(); index++) {
            try {
                var control = compound(table, "control" + index);
                var type = text(control, "name", PanelLimits.MAX_KEY_LENGTH);
                controlFields(control, type);
                var customTag = compound(control, "customvars");
                count(
                        customTag.size(),
                        PanelLimits.MAX_VARIABLES,
                        EditPath.of(EditPath.Field.CUSTOM_VARIABLES));
                var custom = new LinkedHashSet<String>();
                for (var n = 0; n < customTag.size(); n++) {
                    if (!custom.add(text(customTag, "var" + n, PanelLimits.MAX_KEY_LENGTH)))
                        throw invalid("Duplicate custom variable");
                }
                var linksTag = compound(control, "taglnk");
                count(linksTag.size(), PanelLimits.MAX_LINKS, EditPath.of(EditPath.Field.LINKS));
                var links = new LinkedHashMap<String, BlockPos>();
                for (var key : linksTag.keySet()) {
                    key(key);
                    var xyz = PanelTagRead.integers(linksTag, key);
                    if (xyz.length != 3) throw invalid("Invalid link position " + key);
                    links.put(key, new BlockPos(xyz[0], xyz[1], xyz[2]));
                }
                var variables = values(control, "vars");
                if (!variables.keySet().containsAll(custom))
                    throw invalid("Custom variable has no value");
                controls.add(
                        new Instrument(
                                state.identity(control),
                                type,
                                text(control, "myName", PanelLimits.MAX_TEXT_LENGTH),
                                number(control, "X"),
                                number(control, "Y"),
                                variables,
                                custom,
                                values(control, "configs"),
                                links,
                                decodeGraphs(control, "SN", state),
                                decodeGraphs(control, "RN", state)));
            } catch (PanelFormatException invalid) {
                throw invalid.prefixed(EditPath.of(EditPath.Field.CONTROLS).element(index));
            }
        }
        var result = new Document(geometry, values(tag, "globalvars"), controls);
        requireCanonicalPrototypes(result);
        return result;
    }

    private static Map<String, Graph> decodeGraphs(
            CompoundTag parent, String name, DecodeState state) {
        var table = compound(parent, name);
        count(
                table.size(),
                PanelLimits.MAX_VARIABLES,
                EditPath.of(
                        name.equals("SN")
                                ? EditPath.Field.SEND_GRAPHS
                                : EditPath.Field.RECEIVE_GRAPHS));
        var result = new LinkedHashMap<String, Graph>();
        for (var event : table.keySet()) {
            key(event);
            registeredEvent(event);
            try {
                result.put(event, graph(compound(table, event), 0, state));
            } catch (PanelFormatException invalid) {
                throw invalid.prefixed(
                        EditPath.of(
                                        name.equals("SN")
                                                ? EditPath.Field.SEND_GRAPHS
                                                : EditPath.Field.RECEIVE_GRAPHS)
                                .entry(event));
            }
        }
        return result;
    }

    private static Graph graph(CompoundTag tag, int depth, DecodeState state) {
        if (depth > PanelLimits.MAX_GRAPH_DEPTH)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    EditPath.of(EditPath.Field.NODES),
                    "Function graph depth exceeds " + PanelLimits.MAX_GRAPH_DEPTH);
        keys(tag, "N");
        var nodes = compound(tag, "N");
        count(nodes.size(), PanelLimits.MAX_NODES - state.nodes, EditPath.of(EditPath.Field.NODES));
        state.nodes += nodes.size();
        var result = new ArrayList<NodeSpec>();
        for (var index = 0; index < nodes.size(); index++) {
            try {
                var node = compound(nodes, "n" + index);
                var kind = nodeKind(text(node, "nodeType", PanelLimits.MAX_KEY_LENGTH));
                var configuration = configuration(kind, node, state);
                var nested =
                        kind == NodeRegistry.Kind.FUNCTION
                                ? graph(compound(node, "SS"), depth + 1, state)
                                : null;
                if (kind != NodeRegistry.Kind.FUNCTION && node.contains("SS"))
                    throw invalid("Only function nodes own a graph");
                result.add(
                        new NodeSpec(
                                state.identity(node),
                                kind,
                                number(node, "X"),
                                number(node, "Y"),
                                configuration,
                                decodePorts(compound(node, "in"), true),
                                decodePorts(compound(node, "out"), false),
                                nested));
            } catch (PanelFormatException invalid) {
                throw invalid.prefixed(EditPath.of(EditPath.Field.NODES).element(index));
            }
        }
        return new Graph(result);
    }

    private static Configuration configuration(
            NodeRegistry.Kind kind, CompoundTag tag, DecodeState state) {
        var allowed = new HashSet<>(Set.of("id", "nodeType", "X", "Y", "in", "out"));
        Configuration result =
                switch (kind) {
                    case INPUT -> {
                        allowed.add("name");
                        yield new EventInput(text(tag, "name", PanelLimits.MAX_KEY_LENGTH));
                    }
                    case MATH -> {
                        allowed.add("op");
                        yield new MathConfiguration(choice(tag, "op", Operation.class));
                    }
                    case BOOLEAN -> {
                        allowed.add("op");
                        yield new BooleanConfiguration(choice(tag, "op", BoolOperation.class));
                    }
                    case GET_VAR -> {
                        allowed.addAll(Set.of("global", "varName"));
                        yield new VariableConfiguration(
                                bool(tag, "global"),
                                text(tag, "varName", PanelLimits.MAX_KEY_LENGTH));
                    }
                    case SET_VAR -> {
                        allowed.addAll(Set.of("global", "varName", "guarded"));
                        yield new AssignmentConfiguration(
                                bool(tag, "global"),
                                text(tag, "varName", PanelLimits.MAX_KEY_LENGTH),
                                bool(tag, "guarded"));
                    }
                    case QUERY_BLOCK -> {
                        allowed.addAll(Set.of("blockPos", "dataName", "queryType"));
                        yield new QueryConfiguration(
                                text(tag, "blockPos", PanelLimits.MAX_KEY_LENGTH),
                                text(tag, "dataName", PanelLimits.MAX_KEY_LENGTH),
                                value(tag, "queryType"));
                    }
                    case EVENT_BROADCAST -> {
                        allowed.addAll(Set.of("eventName", "itemList"));
                        var table = compound(tag, "itemList");
                        count(
                                table.size(),
                                PanelLimits.MAX_PORTS,
                                EditPath.of(EditPath.Field.EVENT));
                        if (table.isEmpty()) throw invalid("Broadcast has no event choices");
                        var choices = new ArrayList<String>();
                        var unique = new HashSet<String>();
                        for (var index = 0; index < table.size(); index++) {
                            var event = text(table, "item" + index, PanelLimits.MAX_KEY_LENGTH);
                            registeredEvent(event);
                            if (!unique.add(event))
                                throw invalid("Duplicate broadcast event " + event);
                            choices.add(event);
                        }
                        var event = text(tag, "eventName", PanelLimits.MAX_KEY_LENGTH);
                        if (!unique.contains(event))
                            throw invalid("Broadcast event is not a declared choice");
                        yield new BroadcastConfiguration(event, choices);
                    }
                    case REDSTONE_INPUT -> {
                        allowed.addAll(Set.of("facing", "mode"));
                        yield new RedstoneRead(
                                choice(tag, "facing", Direction.class),
                                choice(tag, "mode", ReadMode.class));
                    }
                    case REDSTONE_OUTPUT -> {
                        allowed.addAll(Set.of("facing", "mode"));
                        yield new RedstoneWrite(
                                choice(tag, "facing", Direction.class),
                                choice(tag, "mode", OutputMode.class));
                    }
                    case LEAFIA_SUMMARIZER -> {
                        allowed.addAll(Set.of("combineMethod"));
                        yield new AggregateConfiguration(
                                choice(tag, "combineMethod", CombineMethod.class));
                    }
                    case BULK_QUERY -> {
                        allowed.addAll(Set.of("combineMethod", "dataName"));
                        yield new BulkQueryConfiguration(
                                choice(tag, "combineMethod", CombineMethod.class),
                                text(tag, "dataName", PanelLimits.MAX_KEY_LENGTH));
                    }
                    case FORMAT -> {
                        allowed.add("format");
                        yield new FormatConfiguration(
                                text(tag, "format", PanelLimits.MAX_TEXT_LENGTH));
                    }
                    case LEAFIA_PULSE -> {
                        allowed.addAll(Set.of("mode"));
                        yield new PulseConfiguration(choice(tag, "mode", PulseMode.class));
                    }
                    case SOUNDER -> {
                        allowed.add("sound");
                        yield new SoundConfiguration(choice(tag, "sound", NodeSnd.class));
                    }
                    case LEAFIA_IC10 -> {
                        allowed.addAll(Set.of("compressed", "editorReset"));
                        yield new ProgramConfiguration(
                                source(tag, state),
                                tag.contains("editorReset") && bool(tag, "editorReset"));
                    }
                    case FUNCTION -> {
                        allowed.add("SS");
                        yield new NoConfiguration();
                    }
                    case BUFFER -> {
                        allowed.addAll(Set.of("valueKind"));
                        yield new BufferConfiguration(choice(tag, "valueKind", SignalKind.class));
                    }
                    case LEAFIA_CACHE, CONDITIONAL, COMPOSITE_READ -> {
                        allowed.add("valuePrototype");
                        yield new ValueConfiguration(value(tag, "valuePrototype"));
                    }
                    default -> new NoConfiguration();
                };
        if (!allowed.containsAll(tag.keySet()))
            throw invalid("Unknown field in " + kind.id + " node");
        if (result instanceof ValueConfiguration value
                        && !value.prototype.equals(prototype(value.prototype))
                || result instanceof QueryConfiguration query
                        && !query.prototype.equals(prototype(query.prototype))) {
            throw invalid("Node type metadata must contain a canonical prototype");
        }
        return result;
    }

    private static List<PortSpec> decodePorts(CompoundTag table, boolean input) {
        count(
                table.size(),
                PanelLimits.MAX_PORTS,
                EditPath.of(input ? EditPath.Field.INPUTS : EditPath.Field.OUTPUTS));
        var result = new ArrayList<PortSpec>();
        for (var index = 0; index < table.size(); index++) {
            try {
                var tag = compound(table, "con" + index);
                keys(tag, "name", "idx", "in", "T", "D", "Ni", "Ci", "DL");
                if (integer(tag, "idx") != index || bool(tag, "in") != input)
                    throw invalid("Invalid port identity");
                DataType type;
                try {
                    type = DataType.fromId(text(tag, "T", PanelLimits.MAX_KEY_LENGTH));
                } catch (IllegalArgumentException invalid) {
                    throw new PanelFormatException(
                            EditError.INVALID_GRAPH,
                            EditPath.of(EditPath.Field.PORT_TYPE),
                            "Invalid port type",
                            invalid);
                }
                var source = integer(tag, "Ni");
                var output = integer(tag, "Ci");
                var line = bool(tag, "DL");
                if (source < -1
                        || output < -1
                        || (source == -1) != (output == -1)
                        || source == -1 && line
                        || !input && (source != -1 || line))
                    throw invalid("Invalid port connection");
                var value = value(tag, "D");
                if (!input && !value.equals(prototype(value)))
                    throw invalid("Output type metadata must contain a canonical prototype");
                result.add(
                        new PortSpec(
                                text(tag, "name", PanelLimits.MAX_KEY_LENGTH),
                                index,
                                input,
                                type,
                                value,
                                source,
                                output,
                                line));
            } catch (PanelFormatException invalid) {
                throw invalid.prefixed(
                        EditPath.of(input ? EditPath.Field.INPUTS : EditPath.Field.OUTPUTS)
                                .element(index));
            }
        }
        return List.copyOf(result);
    }

    static CompoundTag merge(Document before, Document edited, ControlPanel livePanel) {
        var live = livePanel.writeToNBT(new CompoundTag());
        var result = edited.encode();
        result.put(
                "globalvars",
                DataValueCodec.encodeMap(
                        preservedVariables(
                                before.globals,
                                edited.globals,
                                values(live, "globalvars"),
                                Set.of())));
        var baseControls = index(before.controls);
        var currentControls = indexed(compound(live, "controls"), "control");
        var controls = new CompoundTag();
        for (var index = 0; index < edited.controls.size(); index++) {
            var changed = edited.controls.get(index);
            var original = baseControls.get(changed.id);
            var current = currentControls.get(changed.id);
            if (original != null && !original.type.equals(changed.type))
                throw invalid("An instrument identity cannot change type");
            var tag = changed.encode();
            if (original == null)
                tag.put(
                        "vars",
                        DataValueCodec.encodeMap(initialVariables(changed, livePanel.parent)));
            var runtime = initialInstrumentRuntime(changed);
            var runtimeKind = InstrumentRuntimeKind.forType(changed.type);
            var resetHistory =
                    original != null
                            && runtimeKind == InstrumentRuntimeKind.SAMPLES
                            && !Objects.equals(
                                    original.configuration.get(InstrumentValues.SEGMENTS.name()),
                                    changed.configuration.get(InstrumentValues.SEGMENTS.name()));
            for (var field : runtimeKind.fields) {
                if (original != null && !resetHistory) {
                    if (!current.contains(field))
                        throw new IllegalStateException(
                                "Missing live instrument runtime field " + field);
                    tag.put(field, current.get(field).copy());
                } else tag.put(field, runtime.get(field));
            }
            if (original != null) {
                if (current == null)
                    throw new IllegalStateException(
                            "Live instrument disappeared without a configuration revision");
                var protectedNames = new HashSet<>(original.variables.keySet());
                protectedNames.removeAll(original.customVariables);
                if (!changed.customVariables.containsAll(
                                original.customVariables.stream()
                                        .filter(changed.variables::containsKey)
                                        .toList())
                        || !Collections.disjoint(changed.customVariables, protectedNames))
                    throw invalid("Invalid custom variable ownership");
                tag.put(
                        "vars",
                        DataValueCodec.encodeMap(
                                preservedVariables(
                                        original.variables,
                                        changed.variables,
                                        values(current, "vars"),
                                        protectedNames)));
                var custom = new LinkedHashSet<>(changed.customVariables);
                var liveCustom = compound(current, "customvars");
                for (var customIndex = 0; customIndex < liveCustom.size(); customIndex++) {
                    var name = text(liveCustom, "var" + customIndex, PanelLimits.MAX_KEY_LENGTH);
                    if (!original.variables.containsKey(name)) custom.add(name);
                }
                var serializedCustom = new CompoundTag();
                var customIndex = 0;
                for (var name : custom) serializedCustom.putString("var" + customIndex++, name);
                tag.put("customvars", serializedCustom);
            }
            tag.put(
                    "SN",
                    mergeGraphs(
                            original == null ? Map.of() : original.send,
                            changed.send,
                            current == null ? new CompoundTag() : compound(current, "SN")));
            tag.put(
                    "RN",
                    mergeGraphs(
                            original == null ? Map.of() : original.receive,
                            changed.receive,
                            current == null ? new CompoundTag() : compound(current, "RN")));
            controls.put("control" + index, tag);
        }
        result.put("controls", controls);
        return result;
    }

    private static Map<String, DataValue> initialVariables(
            Instrument definition, ControlProvider parent) {
        var defaults =
                ControlRegistry.getNew(definition.type, new ControlPanel(parent, 0, 0, 0, 0, 0, 0));
        defaults.applyConfigs(definition.configuration);
        return initialVariables(definition, defaults);
    }

    private static Map<String, DataValue> initialVariables(
            Instrument definition, Control defaults) {
        if (!definition.variables.keySet().containsAll(defaults.vars.keySet())
                || !Collections.disjoint(definition.customVariables, defaults.vars.keySet())) {
            throw invalid("Invalid built-in variable declarations");
        }
        var values = new LinkedHashMap<>(definition.variables);
        for (var entry : defaults.vars.entrySet()) {
            ValueType.of(definition.variables.get(entry.getKey())).check(entry.getValue());
            values.put(entry.getKey(), entry.getValue());
        }
        return values;
    }

    public static void requireCanonicalPrototypes(Document document) {
        requirePrototypes(document.globals);
        for (var instrument : document.controls) requirePrototypes(instrument.variables);
    }

    private static void requirePrototypes(Map<String, DataValue> values) {
        values.forEach(
                (name, value) -> {
                    if (!value.equals(prototype(value)))
                        throw new PanelFormatException(
                                EditError.INVALID_VALUE,
                                EditPath.of(EditPath.Field.VARIABLES).entry(name),
                                "Variable declaration must contain a canonical type prototype");
                });
    }

    private record VariableTarget(VariableScope scope, String name) {}

    static void applyVariableEdits(
            Document before,
            Document after,
            List<VariableEdit> edits,
            CompoundTag replacement,
            ControlProvider parent) {
        requireCanonicalPrototypes(before);
        requireCanonicalPrototypes(after);
        var intents = new LinkedHashMap<VariableTarget, VariableEdit>();
        for (var edit : VariableEditsCodec.lastIntent(edits))
            intents.put(new VariableTarget(edit.scope(), edit.name()), edit);
        var previousControls = index(before.controls);
        var changedControls = index(after.controls);
        validateDeclarationChanges(
                VariableScope.Global.INSTANCE, before.globals, after.globals, Set.of(), intents);
        for (var instrument : after.controls) {
            var previous = previousControls.get(instrument.id);
            var protectedNames =
                    new HashSet<>(
                            previous == null
                                    ? initialVariables(instrument, parent).keySet()
                                    : previous.variables.keySet());
            if (previous == null) protectedNames.removeAll(instrument.customVariables);
            else protectedNames.removeAll(previous.customVariables);
            validateDeclarationChanges(
                    new VariableScope.ControlScope(instrument.id),
                    previous == null ? Map.of() : previous.variables,
                    instrument.variables,
                    protectedNames,
                    intents);
        }
        var changedTags = indexed(compound(replacement, "controls"), "control");
        var maps = new LinkedHashMap<VariableScope, Map<String, DataValue>>();
        for (var edit : intents.values()) {
            Map<String, DataValue> previous, declared;
            CompoundTag owner;
            String field;
            switch (edit.scope()) {
                case VariableScope.Global _ -> {
                    previous = before.globals;
                    declared = after.globals;
                    owner = replacement;
                    field = "globalvars";
                }
                case VariableScope.ControlScope local -> {
                    var instrument = changedControls.get(local.id());
                    if (instrument == null)
                        throw invalid("Variable operation targets a removed instrument");
                    var prior = previousControls.get(local.id());
                    previous = prior == null ? Map.of() : prior.variables;
                    declared = instrument.variables;
                    owner = changedTags.get(local.id());
                    field = "vars";
                    if (edit instanceof VariableEdit.Remove
                            && prior != null
                            && prior.variables.containsKey(edit.name())
                            && !prior.customVariables.contains(edit.name())) {
                        throw invalid("Cannot remove a built-in variable");
                    }
                }
            }
            var map = maps.get(edit.scope());
            if (map == null) {
                map = new LinkedHashMap<>(values(owner, field));
                maps.put(edit.scope(), map);
            }
            switch (edit) {
                case VariableEdit.SetValue set -> {
                    var declaration = declared.get(set.name());
                    if (declaration == null) throw invalid("Variable operation has no declaration");
                    ValueType.of(declaration).check(set.value());
                    map.put(set.name(), set.value());
                }
                case VariableEdit.Remove remove -> {
                    if (declared.containsKey(remove.name()))
                        throw invalid("Removed variable is still declared");
                    if (previous.containsKey(remove.name())) map.remove(remove.name());
                }
            }
        }
        maps.forEach(
                (scope, map) -> {
                    if (scope instanceof VariableScope.Global)
                        replacement.put("globalvars", DataValueCodec.encodeMap(map));
                    else
                        changedTags
                                .get(((VariableScope.ControlScope) scope).id())
                                .put("vars", DataValueCodec.encodeMap(map));
                });
        checkDeclaredTypes(after.globals, values(replacement, "globalvars"));
        for (var instrument : after.controls)
            checkDeclaredTypes(
                    instrument.variables, values(changedTags.get(instrument.id), "vars"));
    }

    private static void checkDeclaredTypes(
            Map<String, DataValue> declarations, Map<String, DataValue> values) {
        declarations.forEach(
                (name, declaration) -> {
                    var value = values.get(name);
                    if (value == null) throw invalid("Declared variable has no initialized value");
                    ValueType.of(declaration).check(value);
                });
    }

    private static void validateDeclarationChanges(
            VariableScope scope,
            Map<String, DataValue> before,
            Map<String, DataValue> after,
            Set<String> protectedNames,
            Map<VariableTarget, VariableEdit> intents) {
        for (var entry : before.entrySet()) {
            var key = entry.getKey();
            var next = after.get(key);
            var operation = intents.get(new VariableTarget(scope, key));
            if (next == null) {
                if (protectedNames.contains(key) || !(operation instanceof VariableEdit.Remove)) {
                    throw invalid(
                            "Variable declaration removal requires an allowed explicit operation");
                }
            } else if (!ValueType.of(entry.getValue()).accepts(next)) {
                if (protectedNames.contains(key) || !(operation instanceof VariableEdit.SetValue)) {
                    throw invalid(
                            "Variable type change requires an allowed explicit set operation");
                }
            }
        }
    }

    private enum InstrumentRuntimeKind {
        NONE(Set.of()),
        LEVEL(Set.of("currentLevel")),
        ANGLE(Set.of("currentAngle")),
        BRIGHTNESS(Set.of("current")),
        SAMPLES(Set.of("graphData"));

        private final Set<String> fields;

        InstrumentRuntimeKind(Set<String> fields) {
            this.fields = fields;
        }

        static InstrumentRuntimeKind forType(String type) {
            return switch (type) {
                case "leafia_sbswitch", "leafia_lever_h", "leafia_lever_v" -> LEVEL;
                case "leafia_meter_v" -> ANGLE;
                case "leafia_textindicator" -> BRIGHTNESS;
                case "leafia_graph" -> SAMPLES;
                default -> NONE;
            };
        }
    }

    private static void controlFields(CompoundTag tag, String type) {
        var allowed =
                new HashSet<>(
                        Set.of(
                                "id",
                                "name",
                                "myName",
                                "X",
                                "Y",
                                "vars",
                                "customvars",
                                "configs",
                                "taglnk",
                                "SN",
                                "RN"));
        if (!allowed.containsAll(tag.keySet()))
            throw invalid("Unknown field in instrument " + type);
    }

    private static CompoundTag initialInstrumentRuntime(Instrument instrument) {
        var tag = new CompoundTag();
        switch (InstrumentRuntimeKind.forType(instrument.type)) {
            case NONE -> {}
            case LEVEL -> tag.putFloat("currentLevel", 50);
            case ANGLE -> tag.putFloat("currentAngle", 0);
            case BRIGHTNESS -> tag.putInt("current", 0);
            case SAMPLES -> {
                var declared = instrument.configuration.get(InstrumentValues.SEGMENTS.name());
                if (!(declared instanceof DataValueFloat number)
                        || number.value() != (int) number.value()
                        || number.value() < 1
                        || number.value() > 200) {
                    throw new PanelFormatException(
                            EditError.INVALID_VALUE,
                            EditPath.of(EditPath.Field.CONFIGURATION)
                                    .entry(InstrumentValues.SEGMENTS.name()),
                            "Invalid graph segment count");
                }
                var samples = new ListTag();
                for (var index = 0; index < (int) number.value(); index++)
                    samples.add(FloatTag.valueOf(0));
                tag.put("graphData", samples);
            }
        }
        return tag;
    }

    private static Map<String, DataValue> preservedVariables(
            Map<String, DataValue> before,
            Map<String, DataValue> after,
            Map<String, DataValue> live,
            Set<String> protectedNames) {
        var result = new LinkedHashMap<>(live);
        for (var key : before.keySet())
            if (!after.containsKey(key)) {
                if (protectedNames.contains(key))
                    throw invalid("Cannot remove built-in variable " + key);
                result.remove(key);
            }
        for (var entry : after.entrySet()) {
            var previous = before.get(entry.getKey());
            if (protectedNames.contains(entry.getKey())
                    && previous != null
                    && !ValueType.of(previous).accepts(entry.getValue())) {
                throw invalid("Cannot change built-in variable type " + entry.getKey());
            }
            result.putIfAbsent(entry.getKey(), entry.getValue());
        }
        return result;
    }

    private static CompoundTag mergeGraphs(
            Map<String, Graph> before, Map<String, Graph> after, CompoundTag live) {
        var result = new CompoundTag();
        after.forEach(
                (event, graph) ->
                        result.put(
                                event,
                                mergeGraph(
                                        before.get(event),
                                        graph,
                                        live.contains(event)
                                                ? compound(live, event)
                                                : new CompoundTag())));
        return result;
    }

    private static CompoundTag mergeGraph(Graph before, Graph after, CompoundTag live) {
        var result = new CompoundTag();
        result.put("V", live.contains("V") ? compound(live, "V").copy() : new CompoundTag());
        var baseNodes = before == null ? Map.<UUID, NodeSpec>of() : nodeIndex(before.nodes);
        var currentNodes =
                live.contains("N")
                        ? indexed(compound(live, "N"), "n")
                        : Map.<UUID, CompoundTag>of();
        var nodes = new CompoundTag();
        for (var index = 0; index < after.nodes.size(); index++) {
            var changed = after.nodes.get(index);
            var original = baseNodes.get(changed.id);
            var current = currentNodes.get(changed.id);
            if (original != null && original.kind != changed.kind)
                throw invalid("A node identity cannot change type");
            if (original != null && current == null)
                throw new IllegalStateException(
                        "Live node disappeared without a configuration revision");
            var tag = changed.encode();
            var runtime = initialRuntime(changed);
            for (var key : runtime.keySet()) tag.put(key, runtime.get(key));
            if (original != null && !runtimeTypeChanged(original, changed)) {
                for (var key : runtime.keySet()) {
                    if (!current.contains(key))
                        throw new IllegalStateException("Missing live runtime field " + key);
                    tag.put(key, current.get(key).copy());
                }
            }
            if (changed.configuration instanceof ProgramConfiguration program) {
                if (program.reset
                        || !(original != null
                                && original.configuration instanceof ProgramConfiguration previous
                                && previous.source.equals(program.source))) {
                    tag.put("state", IC10Program.initialStateTag());
                }
                tag.remove("editorReset");
            }
            if (changed.nested != null)
                tag.put(
                        "SS",
                        mergeGraph(
                                original == null ? null : original.nested,
                                changed.nested,
                                current == null ? new CompoundTag() : compound(current, "SS")));
            nodes.put("n" + index, tag);
        }
        result.put("N", nodes);
        return result;
    }

    private static CompoundTag initialRuntime(NodeSpec node) {
        var tag = new CompoundTag();
        switch (node.kind) {
            case BUFFER -> {
                tag.putLong("internalCount", 0);
                DataValue idle =
                        ((BufferConfiguration) node.configuration).kind == SignalKind.BOOLEAN
                                ? new DataValueBoolean(false)
                                : new DataValueFloat(0);
                tag.put("previousOutput", idle.writeToNBT());
            }
            case LEAFIA_CACHE ->
                    tag.put(
                            "previous",
                            ((ValueConfiguration) node.configuration).prototype.writeToNBT());
            case LEAFIA_CLOCK -> tag.putLong("counter", 0);
            case LEAFIA_SUMMARIZER -> {
                var samples = new ListTag();
                for (var index = 0; index < 40; index++) samples.add(FloatTag.valueOf(0));
                tag.put("list", samples);
                tag.putInt("needle", 0);
            }
            case LEAFIA_PULSE -> tag.putBoolean("wasOn", false);
            case LEAFIA_SR_LATCH -> tag.putBoolean("state", false);
            case LEAFIA_IC10 -> tag.put("state", IC10Program.initialStateTag());
            case LEAFIA_ROR_RECEIVER -> tag.putString("lastValue", "0");
            default -> {}
        }
        return tag;
    }

    private static boolean runtimeTypeChanged(NodeSpec before, NodeSpec after) {
        if (before.configuration instanceof BufferConfiguration previous
                && after.configuration instanceof BufferConfiguration changed) {
            return previous.kind != changed.kind;
        }
        return before.kind == NodeRegistry.Kind.LEAFIA_CACHE
                && before.configuration instanceof ValueConfiguration previous
                && after.configuration instanceof ValueConfiguration changed
                && !ValueType.of(changed.prototype).accepts(previous.prototype);
    }

    private static CompoundTag graphs(Map<String, Graph> graphs) {
        var tag = new CompoundTag();
        graphs.forEach((event, graph) -> tag.put(event, graph.encode()));
        return tag;
    }

    private static CompoundTag ports(List<PortSpec> ports) {
        var tag = new CompoundTag();
        for (var index = 0; index < ports.size(); index++)
            tag.put("con" + index, ports.get(index).encode());
        return tag;
    }

    private static Map<UUID, Instrument> index(List<Instrument> controls) {
        var result = new LinkedHashMap<UUID, Instrument>();
        controls.forEach(control -> result.put(control.id(), control));
        return result;
    }

    private static Map<UUID, NodeSpec> nodeIndex(List<NodeSpec> nodes) {
        var result = new LinkedHashMap<UUID, NodeSpec>();
        nodes.forEach(node -> result.put(node.id(), node));
        return result;
    }

    private static Map<UUID, CompoundTag> indexed(CompoundTag table, String prefix) {
        var result = new LinkedHashMap<UUID, CompoundTag>();
        for (var index = 0; index < table.size(); index++) {
            var tag = compound(table, prefix + index);
            result.put(uuid(text(tag, "id", 36)), tag);
        }
        return result;
    }

    private static String source(CompoundTag tag, DecodeState state) {
        if (!(tag.get("compressed") instanceof ByteArrayTag))
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.PROGRAM).member(EditPath.Field.SOURCE),
                    "Invalid IC10 source");
        var source = IC10Source.decode(tag.getByteArray("compressed").orElseThrow());
        state.programBytes += IC10Source.byteLength(source);
        count(
                state.programBytes,
                PanelLimits.MAX_PAYLOAD_BYTES,
                EditPath.of(EditPath.Field.PROGRAM));
        return source;
    }

    private static Map<String, DataValue> values(CompoundTag tag, String name) {
        var values = compound(tag, name);
        count(
                values.size(),
                PanelLimits.MAX_VARIABLES,
                EditPath.of(
                        name.equals("configs")
                                ? EditPath.Field.CONFIGURATION
                                : EditPath.Field.VARIABLES));
        values.keySet().forEach(PanelEditTransaction::key);
        try {
            return DataValueCodec.decodeMap(values);
        } catch (DataValueFormatException invalid) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(
                            name.equals("configs")
                                    ? EditPath.Field.CONFIGURATION
                                    : EditPath.Field.VARIABLES),
                    "Invalid panel value map",
                    invalid);
        }
    }

    private static DataValue value(CompoundTag tag, String name) {
        try {
            return DataValue.newFromNBT(tag.get(name));
        } catch (DataValueFormatException invalid) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.of(EditPath.Field.PORT_VALUE).entry(name),
                    "Invalid typed panel value",
                    invalid);
        }
    }

    private static CompoundTag compound(CompoundTag tag, String name) {
        return PanelTagRead.compound(tag, name);
    }

    private static String text(CompoundTag tag, String name, int limit) {
        var value = PanelTagRead.text(tag, name);
        count(value.length(), limit, EditPath.of(EditPath.Field.TEXT).entry(name));
        return value;
    }

    private static float number(CompoundTag tag, String name) {
        return PanelTagRead.number(tag, name);
    }

    private static int integer(CompoundTag tag, String name) {
        return PanelTagRead.integer(tag, name);
    }

    private static boolean bool(CompoundTag tag, String name) {
        return PanelTagRead.bool(tag, name);
    }

    private static <E extends Enum<E>> E choice(CompoundTag tag, String name, Class<E> type) {
        var value = text(tag, name, PanelLimits.MAX_KEY_LENGTH);
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException invalid) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE,
                    EditPath.ROOT.entry(name),
                    "Unknown " + name + ": " + value,
                    invalid);
        }
    }

    private static NodeRegistry.Kind nodeKind(String id) {
        try {
            return NodeRegistry.Kind.byId(id);
        } catch (IllegalArgumentException invalid) {
            throw new PanelFormatException(
                    EditError.UNKNOWN_NODE,
                    EditPath.of(EditPath.Field.NODES),
                    "Unknown panel node " + id,
                    invalid);
        }
    }

    private static void registeredEvent(String event) {
        try {
            ControlEvent.getRegisteredEvent(event);
        } catch (IllegalArgumentException invalid) {
            throw new PanelFormatException("Unknown panel event " + event, invalid);
        }
    }

    private static UUID uuid(String value) {
        return PanelTagRead.uuid(value, EditPath.of(EditPath.Field.IDENTITY));
    }

    private static void key(String value) {
        if (value.isEmpty()) throw invalid("Empty panel key");
        count(value.length(), PanelLimits.MAX_KEY_LENGTH, EditPath.of(EditPath.Field.TEXT));
    }

    private static void keys(CompoundTag tag, String... allowed) {
        if (!Set.of(allowed).containsAll(tag.keySet()))
            throw invalid("Unknown panel document field");
    }

    private static void count(int count, int limit, EditPath path) {
        if (count > limit)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    path,
                    "Resource limit exceeded: " + count + " > " + limit);
    }

    private static <K, V> Map<K, V> ordered(Map<K, V> source) {
        return Collections.unmodifiableMap(new LinkedHashMap<>(source));
    }

    private static PanelFormatException invalid(String message) {
        return new PanelFormatException(message);
    }

    private static final class DecodeState {
        private final Set<UUID> ids = new HashSet<>();
        private int nodes;
        private int programBytes;

        private UUID identity(CompoundTag tag) {
            var id = uuid(text(tag, "id", 36));
            if (!ids.add(id))
                throw new PanelFormatException(
                        EditError.INVALID_IDENTITY,
                        EditPath.of(EditPath.Field.IDENTITY),
                        "Duplicate panel identity " + id);
            return id;
        }
    }
}
