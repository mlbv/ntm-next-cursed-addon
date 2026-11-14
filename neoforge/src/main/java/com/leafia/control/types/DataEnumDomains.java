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

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;

final class DataEnumDomains {
    private DataEnumDomains() {}

    static String id(Class<? extends Enum<?>> enumClass) {
        if (enumClass == DyeColor.class) return "minecraft:dye_color";
        if (enumClass == Direction.class) return "minecraft:direction";
        throw new DataValueFormatException("Unsupported panel enum domain: " + enumClass.getName());
    }

    static DataValueEnum<?> value(Enum<?> value) {
        return switch (value) {
            case DyeColor dye -> new DataValueEnum<>(dye);
            case Direction direction -> new DataValueEnum<>(direction);
            default ->
                    throw new DataValueFormatException(
                            "Unsupported panel enum domain: "
                                    + value.getDeclaringClass().getName());
        };
    }

    static DataValueEnum<?> decode(String domain, String name) {
        return switch (domain) {
            case "minecraft:dye_color" -> new DataValueEnum<>(named(DyeColor.class, name));
            case "minecraft:direction" -> new DataValueEnum<>(named(Direction.class, name));
            default -> throw new DataValueFormatException("Unknown panel enum domain: " + domain);
        };
    }

    static <E extends Enum<E>> E named(Class<E> enumClass, String name) {
        id(enumClass);
        try {
            return Enum.valueOf(enumClass, name);
        } catch (IllegalArgumentException exception) {
            throw new DataValueFormatException(
                    "Unknown member " + name + " in panel enum domain " + id(enumClass), exception);
        }
    }
}
