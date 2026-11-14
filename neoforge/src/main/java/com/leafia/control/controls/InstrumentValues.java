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

import com.leafia.control.ValueKey;
import com.leafia.control.ValueType;
import com.leafia.control.types.*;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import net.minecraft.world.item.DyeColor;

public final class InstrumentValues {
    private InstrumentValues() {}

    public static final ValueKey<DataValueFloat> B =
            new ValueKey<>("b", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> BLUE =
            new ValueKey<>("blue", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueBoolean> CLAMP =
            new ValueKey<>("clamp", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueEnum<DyeColor>> COLOR =
            new ValueKey<>(
                    "color",
                    ValueType.enumeration(DyeColor.class),
                    new DataValueEnum<>(DyeColor.WHITE));
    public static final ValueKey<DataValueFloat> COLOR_B =
            new ValueKey<>("colorB", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> COLOR_G =
            new ValueKey<>("colorG", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> COLOR_R =
            new ValueKey<>("colorR", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> DECIMALS =
            new ValueKey<>("decimals", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> DECIMAL_LENGTH =
            new ValueKey<>("decimalLength", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> DIGIT_COUNT =
            new ValueKey<>("digitCount", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> DIVISIONS =
            new ValueKey<>("divisions", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> FROM_INDEX =
            new ValueKey<>("from index", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> G =
            new ValueKey<>("g", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> GREEN =
            new ValueKey<>("green", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> HEIGHT =
            new ValueKey<>("height", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> HORIZONTAL_LINE_DIVISION =
            new ValueKey<>("horizontalLineDivision", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueBoolean> IS_COVER_OPEN =
            new ValueKey<>("isCoverOpen", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueBoolean> IS_DECIMAL =
            new ValueKey<>("isDecimal", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueBoolean> IS_LIT =
            new ValueKey<>("isLit", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueBoolean> IS_ON =
            new ValueKey<>("isOn", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueBoolean> IS_PUSHED =
            new ValueKey<>("isPushed", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueString> LABEL =
            new ValueKey<>("label", ValueType.STRING, new DataValueString(""));
    public static final ValueKey<DataValueFloat> LENGTH =
            new ValueKey<>("length", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> MAX_VALUE =
            new ValueKey<>("maxValue", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> MIN_VALUE =
            new ValueKey<>("minValue", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> NEEDLE_OFFSET =
            new ValueKey<>("needleOffset", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> NUMBER_VALUE =
            new ValueKey<>("value", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueBoolean> OFFSET_U =
            new ValueKey<>("offsetU", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueBoolean> OFFSET_V =
            new ValueKey<>("offsetV", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueFloat> POSITION =
            new ValueKey<>("position", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> POSITIONS =
            new ValueKey<>("positions", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> R =
            new ValueKey<>("r", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> RED =
            new ValueKey<>("red", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> SCALE =
            new ValueKey<>("scale", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueFloat> SEGMENTS =
            new ValueKey<>("segments", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueString> SKIN =
            new ValueKey<>("skin", ValueType.STRING, new DataValueString(""));
    public static final ValueKey<DataValueFloat> SUBDIVISIONS =
            new ValueKey<>("subdivisions", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueString> TEXT =
            new ValueKey<>("text", ValueType.STRING, new DataValueString(""));
    public static final ValueKey<DataValueFloat> TEXT_OFFSET =
            new ValueKey<>("textOffset", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueString> TEXT_VALUE =
            new ValueKey<>("value", ValueType.STRING, new DataValueString(""));
    public static final ValueKey<DataValueFloat> VERTICAL_LINE_SPAN =
            new ValueKey<>("verticalLineSpan", ValueType.NUMBER, new DataValueFloat(0));
    public static final ValueKey<DataValueBoolean> WHITE =
            new ValueKey<>("white", ValueType.BOOLEAN, new DataValueBoolean(false));
    public static final ValueKey<DataValueFloat> WIDTH =
            new ValueKey<>("width", ValueType.NUMBER, new DataValueFloat(0));
}
