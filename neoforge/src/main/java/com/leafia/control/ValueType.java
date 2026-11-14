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

import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueComposite;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;

public final class ValueType<T extends DataValue> {
    public static final ValueType<DataValue> ANY =
            new ValueType<>(DataValue.class, DataValue.DataType.GENERIC, null);
    public static final ValueType<DataValueFloat> NUMBER =
            new ValueType<>(DataValueFloat.class, DataValue.DataType.NUMBER, null);
    public static final ValueType<DataValueBoolean> BOOLEAN =
            new ValueType<>(DataValueBoolean.class, DataValue.DataType.BOOLEAN, null);
    public static final ValueType<DataValueString> STRING =
            new ValueType<>(DataValueString.class, DataValue.DataType.STRING, null);
    public static final ValueType<DataValueComposite> COMPOSITE =
            new ValueType<>(DataValueComposite.class, DataValue.DataType.COMPOSITE, null);

    private final Class<?> carrier;
    private final DataValue.DataType kind;
    private final Class<? extends Enum<?>> domain;

    private ValueType(Class<?> carrier, DataValue.DataType kind, Class<? extends Enum<?>> domain) {
        this.carrier = carrier;
        this.kind = kind;
        this.domain = domain;
    }

    public static <E extends Enum<E>> ValueType<DataValueEnum<E>> enumeration(Class<E> domain) {
        return new ValueType<>(DataValueEnum.class, DataValue.DataType.ENUM, domain);
    }

    public DataValue.DataType kind() {
        return kind;
    }

    public Class<? extends Enum<?>> domain() {
        return domain;
    }

    public boolean accepts(DataValue value) {
        return carrier.isInstance(value)
                && (domain == null || ((DataValueEnum<?>) value).enumClass() == domain);
    }

    public boolean accepts(ValueType<?> source) {
        return this == ANY || kind == source.kind && (domain == null || domain == source.domain);
    }

    @SuppressWarnings("unchecked")
    public T check(DataValue value) {
        if (!accepts(value))
            throw new PanelFormatException("Expected " + this + ", received " + value.getType());
        return (T) value;
    }

    public static ValueType<?> of(DataValue value) {
        return switch (value) {
            case DataValueFloat _ -> NUMBER;
            case DataValueBoolean _ -> BOOLEAN;
            case DataValueString _ -> STRING;
            case DataValueComposite _ -> COMPOSITE;
            case DataValueEnum<?> entry -> enumType(entry);
        };
    }

    private static <E extends Enum<E>> ValueType<DataValueEnum<E>> enumType(
            DataValueEnum<E> value) {
        return enumeration(value.enumClass());
    }

    @Override
    public String toString() {
        return domain == null ? kind.name() : kind.name() + "/" + domain.getSimpleName();
    }
}
