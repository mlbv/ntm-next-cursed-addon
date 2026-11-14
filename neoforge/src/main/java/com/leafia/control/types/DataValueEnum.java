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

package com.leafia.control.types;

public final class DataValueEnum<T extends Enum<T>> extends DataValue {
    private final T value;
    private final Class<T> enumClass;
    private final String domain;

    public DataValueEnum(T value) {
        this.enumClass = value.getDeclaringClass();
        this.domain = DataEnumDomains.id(enumClass);
        this.value = value;
    }

    public T value() {
        return value;
    }

    public Class<T> enumClass() {
        return enumClass;
    }

    public String domain() {
        return domain;
    }

    public static DataValueEnum<?> of(Enum<?> value) {
        return DataEnumDomains.value(value);
    }

    @Override
    public DataType getType() {
        return DataType.ENUM;
    }

    @Override
    public DataValueEnum<T> copy() {
        return this;
    }

    @Override
    public String toString() {
        return value.toString();
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof DataValueEnum<?> other && value == other.value;
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
