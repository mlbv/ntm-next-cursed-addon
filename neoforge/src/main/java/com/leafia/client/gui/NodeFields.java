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

package com.leafia.client.gui;

import com.leafia.control.InputPort;
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.PanelEndpoint;
import com.leafia.control.PortEdits;
import com.leafia.control.editor.NodeCatalog;
import com.leafia.control.nodes.*;
import com.leafia.control.nodes.Node;
import com.leafia.control.nodes.NodeBoolean;
import com.leafia.control.nodes.NodeBuffer;
import com.leafia.control.nodes.NodeEventBroadcast;
import com.leafia.control.nodes.NodeFunction;
import com.leafia.control.nodes.NodeGetVar;
import com.leafia.control.nodes.NodeIC10;
import com.leafia.control.nodes.NodeMath;
import com.leafia.control.nodes.NodeQueryBlock;
import com.leafia.control.nodes.NodeRedstoneInput;
import com.leafia.control.nodes.NodeRedstoneOutput;
import com.leafia.control.nodes.NodeSetVar;
import com.leafia.control.nodes.TypedValueNode;
import com.leafia.control.nodes.cursed.*;
import com.leafia.control.nodes.cursed.NodeBulkQuery;
import com.leafia.control.nodes.cursed.NodeFormat;
import com.leafia.control.nodes.cursed.NodePulse;
import com.leafia.control.nodes.cursed.NodeSounder;
import com.leafia.control.nodes.cursed.NodeSummarizer;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

final class NodeFields {
    enum Kind {
        BUTTON,
        DROPDOWN,
        TEXT
    }

    record Field(
            Kind kind,
            Component label,
            String value,
            List<NodePopup.Option> options,
            Consumer<String> changed,
            Runnable action) {}

    private record PortValue(DataValue value, Node source, int output, boolean line) {}

    private NodeFields() {}

    static List<Field> create(
            ControlPanelScreen screen,
            NodeSystem system,
            Node node,
            Runnable descend,
            Runnable refresh) {
        List<Field> fields = new ArrayList<>();
        Runnable changed =
                () -> {
                    PortEdits.reconcileOutputs(system, node);
                    node.connectionChanged();
                    refresh.run();
                };
        if (node instanceof TypedValueNode typed) {
            fields.add(
                    drop(valueTypeName(typed.valuePrototype()), valueTypeOptions(typed, changed)));
        } else if (node instanceof NodeMath math) {
            fields.add(
                    drop(
                            mathName(math.operation()),
                            options(
                                    NodeMath.Operation.values(),
                                    NodeFields::mathName,
                                    op -> preserveInputs(math, () -> math.setData(op)),
                                    changed)));
        } else if (node instanceof NodeBoolean bool) {
            fields.add(
                    drop(
                            Component.literal(bool.operation().name()),
                            options(
                                    NodeBoolean.BoolOperation.values(),
                                    op -> Component.literal(op.name()),
                                    op -> preserveInputs(bool, () -> bool.setData(op)),
                                    changed)));
        } else if (node instanceof NodeGetVar variable) {
            fields.add(scope(variable.global(), global -> variable.setData("", global), changed));
            fields.add(
                    drop(
                            Component.literal(variable.variableName()),
                            strings(
                                    (variable.global()
                                                    ? system.parent.panel.globalVars
                                                    : system.parent.vars)
                                            .keySet(),
                                    name -> variable.setData(name, variable.global()),
                                    changed)));
        } else if (node instanceof NodeSetVar variable) {
            fields.add(scope(variable.global(), global -> variable.setData("", global), changed));
            fields.add(
                    drop(
                            Component.literal(variable.variableName()),
                            strings(
                                    (variable.global()
                                                    ? system.parent.panel.globalVars
                                                    : system.parent.vars)
                                            .keySet(),
                                    name -> variable.setData(name, variable.global()),
                                    changed)));
            fields.add(
                    drop(
                            assignmentMode(variable.guarded()),
                            options(
                                    new Boolean[] {false, true},
                                    NodeFields::assignmentMode,
                                    variable::setGuarded,
                                    changed)));
        } else if (node instanceof NodeQueryBlock query) {
            fields.add(
                    drop(
                            Component.literal(query.queryLink()),
                            strings(
                                    system.parent.taggedLinks.keySet(),
                                    name -> {
                                        query.setQuery(name, "", new DataValueFloat(0));
                                    },
                                    changed)));
            PanelEndpoint endpoint =
                    query.queryLink().isEmpty()
                                    || !system.parent.taggedLinks.containsKey(query.queryLink())
                            ? null
                            : screen.endpoints(system.parent).stream()
                                    .filter(
                                            candidate ->
                                                    candidate
                                                            .position()
                                                            .equals(
                                                                    system.parent.taggedLinks.get(
                                                                            query.queryLink())))
                                    .findFirst()
                                    .orElse(null);
            fields.add(
                    drop(
                            Component.literal(query.dataName()),
                            strings(
                                    endpoint == null ? List.of() : endpoint.queryNames(),
                                    name -> {
                                        query.setQuery(
                                                query.queryLink(),
                                                name,
                                                endpoint.queryPrototype(name));
                                    },
                                    changed)));
        } else if (node instanceof NodeBulkQuery query) {
            fields.add(
                    drop(
                            Component.literal(query.combineMethod().name()),
                            options(
                                    NodeBulkQuery.CombineMethod.values(),
                                    mode -> Component.literal(mode.name()),
                                    mode -> query.setData(query.dataName(), mode),
                                    changed)));
            Set<String> names = new LinkedHashSet<>();
            for (PanelEndpoint endpoint : screen.endpoints(system.parent)) {
                endpoint.queryTypes()
                        .forEach(
                                (name, type) -> {
                                    if (type == DataValue.DataType.NUMBER) names.add(name);
                                });
            }
            fields.add(
                    drop(
                            Component.literal(query.dataName()),
                            strings(
                                    names,
                                    name -> {
                                        query.setData(name, query.combineMethod());
                                    },
                                    changed)));
        } else if (node instanceof NodeSummarizer summary) {
            fields.add(
                    drop(
                            Component.literal(summary.combineMethod().name()),
                            options(
                                    NodeBulkQuery.CombineMethod.values(),
                                    mode -> Component.literal(mode.name()),
                                    mode -> summary.setCombineMethod(mode),
                                    changed)));
        } else if (node instanceof NodeBuffer buffer) {
            fields.add(
                    drop(
                            Component.literal(buffer.valueKind().name()),
                            options(
                                    NodeBuffer.SignalKind.values(),
                                    kind -> Component.literal(kind.name()),
                                    kind -> preserveInputs(buffer, () -> buffer.setValueKind(kind)),
                                    changed)));
        } else if (node instanceof NodePulse pulse) {
            fields.add(
                    drop(
                            Component.literal(pulse.mode().name()),
                            options(
                                    NodePulse.PulseMode.values(),
                                    mode -> Component.literal(mode.name()),
                                    mode -> pulse.setMode(mode),
                                    changed)));
        } else if (node instanceof NodeSounder sound) {
            fields.add(
                    drop(
                            Component.literal(sound.sound().name()),
                            options(
                                    NodeSounder.NodeSnd.values(),
                                    choice -> Component.literal(choice.name()),
                                    choice -> sound.setSound(choice),
                                    changed)));
        } else if (node instanceof NodeFormat format) {
            fields.add(
                    new Field(
                            Kind.TEXT,
                            NodeCatalog.Entry.FORMAT.title(),
                            format.format(),
                            List.of(),
                            value -> {
                                format.setData(value);
                                changed.run();
                            },
                            null));
        } else if (node instanceof NodeFunction) {
            fields.add(button("gui.leafia.control.nodes.edit_body", descend));
        } else if (node instanceof NodeIC10 ic10) {
            fields.add(
                    button(
                            "gui.leafia.control.nodes.edit_code",
                            () -> screen.push(new IC10Page(screen, system, ic10))));
            fields.add(
                    button(
                            "gui.leafia.control.nodes.reset_state",
                            () -> {
                                screen.requestProgramReset(ic10);
                                changed.run();
                            }));
        } else if (node instanceof NodeEventBroadcast broadcast) {
            List<String> events =
                    screen.endpoints(system.parent).stream()
                            .flatMap(endpoint -> endpoint.inEvents().stream())
                            .distinct()
                            .toList();
            fields.add(
                    drop(
                            Component.literal(broadcast.eventName()),
                            strings(events, broadcast::setEvent, changed)));
        } else if (node instanceof NodeRedstoneInput input) {
            Direction facing = input.facing();
            NodeRedstoneInput.ReadMode mode = input.mode();
            fields.add(
                    drop(
                            Component.literal(facing.getName()),
                            options(
                                    Direction.values(),
                                    direction -> Component.literal(direction.getName()),
                                    direction -> input.setData(direction, mode),
                                    changed)));
            fields.add(
                    drop(
                            redstoneMode(true, mode),
                            options(
                                    NodeRedstoneInput.ReadMode.values(),
                                    choice -> redstoneMode(true, choice),
                                    choice -> input.setData(facing, choice),
                                    changed)));
        } else if (node instanceof NodeRedstoneOutput output) {
            Direction facing = output.facing();
            NodeRedstoneOutput.OutputMode mode = output.mode();
            fields.add(
                    drop(
                            Component.literal(facing.getName()),
                            options(
                                    Direction.values(),
                                    direction -> Component.literal(direction.getName()),
                                    direction -> output.setData(direction, mode),
                                    changed)));
            fields.add(
                    drop(
                            redstoneMode(false, mode),
                            options(
                                    NodeRedstoneOutput.OutputMode.values(),
                                    choice -> redstoneMode(false, choice),
                                    choice -> output.setData(facing, choice),
                                    changed)));
        }
        return fields;
    }

    private static final List<DataValue> VALUE_PROTOTYPES =
            List.of(
                    new DataValueFloat(0),
                    new DataValueBoolean(false),
                    new DataValueString(""),
                    new DataValueComposite(),
                    new DataValueEnum<>(DyeColor.RED),
                    new DataValueEnum<>(Direction.NORTH));

    private static Component valueTypeName(DataValue value) {
        return switch (value) {
            case DataValueFloat _ ->
                    Component.translatable("gui.leafia.panel.number");
            case DataValueBoolean _ ->
                    Component.translatable("gui.leafia.panel.boolean");
            case DataValueString _ ->
                    Component.translatable("gui.leafia.panel.string");
            case DataValueComposite _ ->
                    Component.translatable("gui.leafia.panel.pack");
            case DataValueEnum<?> enumeration -> Component.literal(enumeration.domain());
        };
    }

    private static List<NodePopup.Option> typeOptions(Consumer<DataValue> set) {
        var options = new ArrayList<NodePopup.Option>();
        for (var value : VALUE_PROTOTYPES)
            options.add(new NodePopup.Option(valueTypeName(value), () -> set.accept(value)));
        return options;
    }

    private static List<NodePopup.Option> valueTypeOptions(TypedValueNode node, Runnable changed) {
        return typeOptions(
                value -> {
                    preserveInputs(node, () -> node.setValuePrototype(value));
                    changed.run();
                });
    }

    static List<NodePopup.Option> defaultTypeOptions(NodeConnection<?> port) {
        return typeOptions(value -> PortEdits.setDefault(port, value));
    }

    private static Field button(String key, Runnable action) {
        return new Field(Kind.BUTTON, Component.translatable(key), "", List.of(), null, action);
    }

    private static Field drop(Component name, List<NodePopup.Option> choices) {
        return new Field(Kind.DROPDOWN, name, "", choices, null, null);
    }

    private static Component assignmentMode(boolean guarded) {
        return Component.translatable(
                "gui.leafia.control.nodes.assignment_" + (guarded ? "when" : "always"));
    }

    private static Field scope(boolean global, Consumer<Boolean> set, Runnable changed) {
        return drop(
                Component.translatable(
                        "gui.leafia.control.nodes.scope_" + (global ? "global" : "local")),
                options(
                        new Boolean[] {true, false},
                        value ->
                                Component.translatable(
                                        "gui.leafia.control.nodes.scope_"
                                                + (value ? "global" : "local")),
                        set,
                        changed));
    }

    static Component mathName(NodeMath.Operation operation) {
        return Component.translatable(
                "gui.leafia.control.math." + operation.name().toLowerCase(Locale.ROOT));
    }

    private static Component redstoneMode(boolean input, Enum<?> mode) {
        return Component.translatable(
                "gui.leafia.control.redstone_"
                        + (input ? "input." : "output.")
                        + mode.name().toLowerCase(Locale.ROOT));
    }

    private static List<NodePopup.Option> strings(
            Iterable<String> names, Consumer<String> set, Runnable changed) {
        List<NodePopup.Option> result = new ArrayList<>();
        for (String name : names)
            result.add(
                    new NodePopup.Option(
                            Component.literal(name),
                            () -> {
                                set.accept(name);
                                changed.run();
                            }));
        return result;
    }

    private static <T> List<NodePopup.Option> options(
            T[] values, Function<T, Component> name, Consumer<T> set, Runnable changed) {
        return Arrays.stream(values)
                .map(
                        value ->
                                new NodePopup.Option(
                                        name.apply(value),
                                        () -> {
                                            set.accept(value);
                                            changed.run();
                                        }))
                .toList();
    }

    private static void preserveInputs(Node node, Runnable change) {
        List<PortValue> previous =
                node.inputs.stream()
                        .map(
                                port ->
                                        new PortValue(
                                                port.defaultValue().copy(),
                                                port.sourceNode(),
                                                port.sourceIndex(),
                                                port.drawsLine()))
                        .toList();
        change.run();
        for (int i = 0; i < Math.min(previous.size(), node.inputs.size()); i++) {
            PortValue value = previous.get(i);
            var input = node.inputs.get(i);
            if (input.valueType.accepts(value.value)) PortEdits.setDefault(input, value.value);
            if (value.source != null
                    && value.output >= 0
                    && value.output < value.source.outputs.size()
                    && input instanceof InputPort<?> typed
                    && typed.accepts(value.source.outputs.get(value.output).valueType))
                PortEdits.connect(input, value.source, value.output, value.line);
        }
    }
}
