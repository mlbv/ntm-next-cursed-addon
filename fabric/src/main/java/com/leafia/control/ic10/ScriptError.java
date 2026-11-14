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

package com.leafia.control.ic10;

import com.leafia.control.PanelFormatException;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

public enum ScriptError {
    NONE(0, null),
    INCORRECT_VARIABLE(1, "IncorrectVariable"),
    OUT_OF_REGISTER_BOUNDS(2, "OutOfRegisterBounds"),
    COMPILE_ERROR(3, "CompileError"),
    STACK_UNDERFLOW(4, "StackUnderflow"),
    STACK_OVERFLOW(5, "StackOverflow"),
    OUT_OF_INSTRUCTIONS(6, "OutOfInstructions"),
    UNRECOGNIZED_INSTRUCTION(7, "UnrecognizedInstruction"),
    INCORRECT_ARGUMENT_COUNT(8, "IncorrectArgumentCount"),
    STATE_BUDGET(9, "StateBudget"),
    DEFINITION_BUDGET(10, "DefinitionBudget");

    private final byte id;
    private final @Nullable String text;
    private final String translationKey;

    ScriptError(int id, @Nullable String text) {
        this.id = (byte) id;
        this.text = text;
        translationKey = "gui.leafia.control.ic10.error." + name().toLowerCase(Locale.ROOT);
    }

    public byte id() {
        return id;
    }

    public @Nullable String text() {
        return text;
    }

    public String translationKey() {
        return translationKey;
    }

    public static ScriptError fromId(byte id) {
        return switch (id) {
            case 0 -> NONE;
            case 1 -> INCORRECT_VARIABLE;
            case 2 -> OUT_OF_REGISTER_BOUNDS;
            case 3 -> COMPILE_ERROR;
            case 4 -> STACK_UNDERFLOW;
            case 5 -> STACK_OVERFLOW;
            case 6 -> OUT_OF_INSTRUCTIONS;
            case 7 -> UNRECOGNIZED_INSTRUCTION;
            case 8 -> INCORRECT_ARGUMENT_COUNT;
            case 9 -> STATE_BUDGET;
            case 10 -> DEFINITION_BUDGET;
            default -> throw new PanelFormatException("Unsupported IC10 error identifier: " + id);
        };
    }
}
