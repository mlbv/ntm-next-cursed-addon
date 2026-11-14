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
import com.leafia.control.InputPort;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelFormatException;
import com.leafia.control.ValueKey;
import com.leafia.control.ValueType;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;

public record ValuePrototype<T extends DataValue>(ValueType<T> type, T initial) {
    public ValuePrototype {
        initial = type.check(initial);
    }

    public static DataValue typeDefault(DataValue value) {
        return switch (value) {
            case DataValueFloat _ -> new DataValueFloat(0);
            case DataValueBoolean _ -> DataValueBoolean.FALSE;
            case DataValueString _ -> new DataValueString("");
            case DataValueComposite _ -> new DataValueComposite();
            case DataValueEnum<?> enumeration -> enumTypeDefault(enumeration);
        };
    }

    private static <E extends Enum<E>> DataValueEnum<E> enumTypeDefault(DataValueEnum<E> value) {
        return new DataValueEnum<>(value.enumClass().getEnumConstants()[0]);
    }

    public static ValuePrototype<?> of(DataValue value) {
        return capture(ValueType.of(value), value);
    }

    private static <T extends DataValue> ValuePrototype<T> capture(
            ValueType<T> type, DataValue value) {
        return new ValuePrototype<>(type, type.check(value));
    }

    public InputPort<T> input(Node node, String name) {
        return node.input(name, type, initial);
    }

    public OutputPort<T> output(Node node, String name) {
        return node.output(name, type, initial);
    }

    public static <T extends DataValue> InputPort<T> logicalInput(Node node, ValueKey<T> key) {
        return logicalInput(node, key.name(), key.type(), key.initial());
    }

    @SuppressWarnings("unchecked")
    public static <T extends DataValue> InputPort<T> logicalInput(
            Node node, String name, ValueType<T> type, T initial) {
        if (type == ValueType.BOOLEAN)
            return (InputPort<T>) node.inputTruth(name, ValueType.BOOLEAN.check(initial).value());
        return node.input(name, type, initial);
    }

    public static <T extends DataValue> InputPort<T> input(Node node, ValueKey<T> key) {
        return node.input(key.name(), key.type(), key.initial());
    }

    public static <T extends DataValue> OutputPort<T> output(Node node, ValueKey<T> key) {
        return node.output(key.name(), key.type(), key.initial());
    }

    public static <T extends DataValue> void publishDynamic(OutputPort<T> target, DataValue value) {
        if (!target.valueType.accepts(value))
            throw target.parent.fault(
                    ControlProblem.TYPE_MISMATCH,
                    target.name + "=" + target.valueType + "/" + value.getType());
        target.publish(target.valueType.check(value));
    }

    @SuppressWarnings("unchecked")
    public static <T extends DataValue> OutputPort<T> keyedOutput(
            OutputPort<?> port, ValueKey<T> key) {
        if (!port.valueType.accepts(key.type()) || !key.type().accepts(port.valueType))
            throw new PanelFormatException("Event output differs from key: " + key.name());
        return (OutputPort<T>) port;
    }
}
