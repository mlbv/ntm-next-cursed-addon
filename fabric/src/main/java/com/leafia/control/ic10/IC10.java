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

import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import static com.leafia.control.ic10.IC10.IC10Type.*;

public final class IC10 {
    private static final ScriptValue QUERY_ERROR = ScriptValue.text("< ERROR >");

    private IC10() {}

    public enum IC10Type {
        NUMBER,
        REGISTER,
        STRING,
        INTEGER,
        ANY,
        NAME
    }

    private sealed interface Definition permits IC10Instruction, Group {}

    private record DefinitionEntry(String name, Definition definition) {}

    private record Group(List<DefinitionEntry> entries) implements Definition {
        private Group {
            entries = List.copyOf(entries);
        }
    }

    public static final class IC10Instruction implements Definition {
        public final List<IC10Argument> args;
        public final BiConsumer<IC10State, ScriptArguments> function;
        public final List<String> desc;

        private IC10Instruction(
                List<IC10Argument> args,
                BiConsumer<IC10State, ScriptArguments> function,
                String... desc) {
            this.args = List.copyOf(args);
            this.function = function;
            this.desc = List.of(desc);
        }
    }

    public record IC10Argument(String name, IC10Type type) {}

    private static IC10Instruction make(
            List<IC10Argument> args,
            BiConsumer<IC10State, ScriptArguments> function,
            String... desc) {
        return new IC10Instruction(args, function, desc);
    }

    private static List<IC10Argument> args(IC10Argument... args) {
        return List.of(args);
    }

    private static Group group(DefinitionEntry... entries) {
        return new Group(List.of(entries));
    }

    private static DefinitionEntry entry(String name, Definition definition) {
        return new DefinitionEntry(name, definition);
    }

    private static final Group DEFINITIONS;
    public static final Map<String, IC10Instruction> instructions;
    public static final Map<IC10Instruction, String> instructionNames;
    public static final Map<IC10Instruction, String> category;

    private static void collect(
            Group group,
            String path,
            Map<String, IC10Instruction> byName,
            Map<IC10Instruction, String> names,
            Map<IC10Instruction, String> categories) {
        for (var entry : group.entries()) {
            switch (entry.definition()) {
                case Group child ->
                        collect(
                                child,
                                path.isEmpty() ? entry.name() : path + "/" + entry.name(),
                                byName,
                                names,
                                categories);
                case IC10Instruction instruction -> {
                    if (byName.putIfAbsent(entry.name(), instruction) != null)
                        throw new IllegalStateException(
                                "Duplicate IC10 instruction: " + entry.name());
                    names.put(instruction, entry.name());
                    categories.put(instruction, path);
                }
            }
        }
    }

    public static final IC10Instruction define =
            make(
                    args(new IC10Argument("name", NAME), new IC10Argument("value", ANY)),
                    (env, args) -> {},
                    "Creates a label that will be replaced",
                    "throughout the program with the provided value.");

    private static boolean equals(ScriptValue first, ScriptValue second) {
        return ScriptValueConversions.equal(first, second);
    }

    private static ScriptValue integral(double value) {
        if (value >= Long.MIN_VALUE && value < 0x1.0p63) return ScriptValue.integral((long) value);
        return ScriptValue.decimal(value);
    }

    private static ScriptValue integral(long value) {
        return ScriptValue.integral(value);
    }

    private enum QueryReduction {
        SUM,
        MEAN,
        PRODUCT,
        MINIMUM,
        MAXIMUM
    }

    private static void aggregateQuery(
            IC10State state, ScriptArguments args, QueryReduction reduction) {
        double result = reduction == QueryReduction.PRODUCT ? 1 : 0;
        int count = 0;
        for (var data : state.node.host.linkedQueryData()) {
            if (!(data.get(args.text(1)) instanceof DataValueFloat number)) {
                state.setRegister(args.register(0), QUERY_ERROR);
                return;
            }
            double value = number.value();
            result =
                    switch (reduction) {
                        case SUM, MEAN -> result + value;
                        case PRODUCT -> result * value;
                        case MINIMUM -> count == 0 ? value : Math.min(result, value);
                        case MAXIMUM -> count == 0 ? value : Math.max(result, value);
                    };
            count++;
        }
        if (count == 0) state.setRegister(args.register(0), QUERY_ERROR);
        else
            state.setRegister(
                    args.register(0),
                    ScriptValue.decimal(
                            reduction == QueryReduction.MEAN ? result / count : result));
    }

    static {
        DEFINITIONS =
                group(
                        entry(
                                "setup",
                                group(
                                        entry(
                                                "alias",
                                                make(
                                                        args(
                                                                new IC10Argument("name", NAME),
                                                                new IC10Argument(
                                                                        "target", REGISTER)),
                                                        (env, args) -> {},
                                                        "Labels register with name.")))),
                        entry(
                                "l",
                                make(
                                        args(
                                                new IC10Argument("register", REGISTER),
                                                new IC10Argument("key", STRING)),
                                        (env, args) -> {
                                            DataValue value = env.input(args.text(1));
                                            env.setPanelRegister(args.register(0), value);
                                        },
                                        "Register = value of key in Input")),
                        entry(
                                "ln",
                                make(
                                        args(
                                                new IC10Argument("register", REGISTER),
                                                new IC10Argument("key", STRING)),
                                        (env, args) -> {
                                            DataValue value = env.input(args.text(1));
                                            Double num =
                                                    ScriptValueConversions.explicitNumberOrNull(
                                                            ScriptValue.fromPanel(value));
                                            env.setRegister(
                                                    args.register(0),
                                                    ScriptValue.decimal(num != null ? num : -1D));
                                        },
                                        "Register = value of key in Input as a number",
                                        "-1 if invalid")),
                        entry(
                                "s",
                                make(
                                        args(
                                                new IC10Argument("key", STRING),
                                                new IC10Argument("a", ANY)),
                                        (env, args) -> {
                                            env.output(args.text(0), args.value(1).toPanel());
                                        },
                                        "Value of key in Output = a")),
                        entry(
                                "pulse",
                                make(
                                        args(
                                                new IC10Argument("key", STRING),
                                                new IC10Argument("a", ANY),
                                                new IC10Argument("b", ANY)),
                                        (env, args) -> {
                                            env.pulse(
                                                    args.text(0),
                                                    args.value(1).toPanel(),
                                                    args.value(2).toPanel());
                                        },
                                        "Value of key in Output = a for 1 tick, then b")),
                        entry(
                                "math",
                                group(
                                        entry(
                                                "rand",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER)),
                                                        (env, args) -> {
                                                            env.setRegister(
                                                                    args.register(0),
                                                                    ScriptValue.decimal(
                                                                            env.node.host
                                                                                    .random()));
                                                        },
                                                        "Register = A random decimal value between 0 and 1")),
                                        entry(
                                                "ops",
                                                group(
                                                        entry(
                                                                "move",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a", ANY)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    args.value(1));
                                                                        },
                                                                        "Register = a")),
                                                        entry(
                                                                "add",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    args
                                                                                                                    .number(
                                                                                                                            1)
                                                                                                            + args
                                                                                                                    .number(
                                                                                                                            2)));
                                                                        },
                                                                        "Register = a + b")),
                                                        entry(
                                                                "sub",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    args
                                                                                                                    .number(
                                                                                                                            1)
                                                                                                            - args
                                                                                                                    .number(
                                                                                                                            2)));
                                                                        },
                                                                        "Register = a - b")),
                                                        entry(
                                                                "mul",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    args
                                                                                                                    .number(
                                                                                                                            1)
                                                                                                            * args
                                                                                                                    .number(
                                                                                                                            2)));
                                                                        },
                                                                        "Register = a * b")),
                                                        entry(
                                                                "div",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    args
                                                                                                                    .number(
                                                                                                                            1)
                                                                                                            / args
                                                                                                                    .number(
                                                                                                                            2)));
                                                                        },
                                                                        "Register = a / b")),
                                                        entry(
                                                                "mod",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            double divisor =
                                                                                    Math.abs(
                                                                                            args
                                                                                                    .number(
                                                                                                            2));
                                                                            double remainder =
                                                                                    args.number(1)
                                                                                            % divisor;
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    remainder
                                                                                                                    < 0
                                                                                                            ? (remainder
                                                                                                                            + divisor)
                                                                                                                    % divisor
                                                                                                            : remainder
                                                                                                                            == 0
                                                                                                                    ? 0D
                                                                                                                    : remainder));
                                                                        },
                                                                        "Register = a mod b (positive modulo)")),
                                                        entry(
                                                                "pow",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .pow(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1),
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    2))));
                                                                        },
                                                                        "Register = a ^ b")))),
                                        entry(
                                                "advanced",
                                                group(
                                                        entry(
                                                                "sqrt",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .sqrt(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Register = square root of a")),
                                                        entry(
                                                                "exp",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .exp(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Register = exp(a)")),
                                                        entry(
                                                                "log",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .log(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Register = log(a)")))),
                                        entry(
                                                "utility",
                                                group(
                                                        entry(
                                                                "max",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .max(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1),
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    2))));
                                                                        },
                                                                        "Register = max of a or b")),
                                                        entry(
                                                                "min",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .min(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1),
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    2))));
                                                                        },
                                                                        "Register = min of a or b")),
                                                        entry(
                                                                "floor",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    integral(
                                                                                            Math
                                                                                                    .floor(
                                                                                                            args
                                                                                                                    .number(
                                                                                                                            1))));
                                                                        },
                                                                        "Register = largest integer less than or equal a")),
                                                        entry(
                                                                "ceil",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    integral(
                                                                                            Math
                                                                                                    .ceil(
                                                                                                            args
                                                                                                                    .number(
                                                                                                                            1))));
                                                                        },
                                                                        "Register = smallest integer greater than or equal a")),
                                                        entry(
                                                                "round",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    integral(
                                                                                            Math
                                                                                                    .round(
                                                                                                            args
                                                                                                                    .number(
                                                                                                                            1))));
                                                                        },
                                                                        "Register = a rounded to nearest integer")))),
                                        entry(
                                                "trigonometry",
                                                group(
                                                        entry(
                                                                "sin",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .sin(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Returns the sine of the specified angle (radians)")),
                                                        entry(
                                                                "asin",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .asin(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Returns the angle (radians) whose sine is the specified value")),
                                                        entry(
                                                                "cos",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .cos(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Returns the cosine of the specified angle (radians)")),
                                                        entry(
                                                                "acos",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .acos(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Returns the angle (radians) whose cosine is the specified value")),
                                                        entry(
                                                                "tan",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .tan(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Returns the tangent of the specified angle (radians)")),
                                                        entry(
                                                                "atan",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .atan(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1))));
                                                                        },
                                                                        "Returns the angle (radians) whose tangent is the specified value")),
                                                        entry(
                                                                "atan2",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .decimal(
                                                                                                    Math
                                                                                                            .atan2(
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1),
                                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    2))));
                                                                        },
                                                                        "Returns the angle (radians) whose tangent is the",
                                                                        "quotient of two specified values: a (y) and b (x)")))))),
                        entry(
                                "conditionals",
                                group(
                                        entry(
                                                "register",
                                                group(
                                                        entry(
                                                                "seq",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a", ANY),
                                                                                new IC10Argument(
                                                                                        "b", ANY)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    equals(
                                                                                                                    args
                                                                                                                            .value(
                                                                                                                                    1),
                                                                                                                    args
                                                                                                                            .value(
                                                                                                                                    2))
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a == b, otherwise 0")),
                                                        entry(
                                                                "seqz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    == 0
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a == 0, otherwise 0")),
                                                        entry(
                                                                "sne",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a", ANY),
                                                                                new IC10Argument(
                                                                                        "b", ANY)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    !equals(
                                                                                                                    args
                                                                                                                            .value(
                                                                                                                                    1),
                                                                                                                    args
                                                                                                                            .value(
                                                                                                                                    2))
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a != b, otherwise 0")),
                                                        entry(
                                                                "snez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    != 0
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a != 0, otherwise 0")),
                                                        entry(
                                                                "sgt",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    > args
                                                                                                                            .number(
                                                                                                                                    2)
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a > b, otherwise 0")),
                                                        entry(
                                                                "sgtz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    > 0
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a > 0, otherwise 0")),
                                                        entry(
                                                                "sge",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    >= args
                                                                                                                            .number(
                                                                                                                                    2)
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a >= b, otherwise 0")),
                                                        entry(
                                                                "sgez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    >= 0
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a >= 0, otherwise 0")),
                                                        entry(
                                                                "slt",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    < args
                                                                                                                            .number(
                                                                                                                                    2)
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a < b, otherwise 0")),
                                                        entry(
                                                                "sltz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    < 0
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a < 0, otherwise 0")),
                                                        entry(
                                                                "sle",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    <= args
                                                                                                                            .number(
                                                                                                                                    2)
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a <= b, otherwise 0")),
                                                        entry(
                                                                "slez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "register",
                                                                                        REGISTER),
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER)),
                                                                        (env, args) -> {
                                                                            env.setRegister(
                                                                                    args.register(
                                                                                            0),
                                                                                    ScriptValue
                                                                                            .integral(
                                                                                                    args
                                                                                                                            .number(
                                                                                                                                    1)
                                                                                                                    <= 0
                                                                                                            ? 1
                                                                                                            : 0));
                                                                        },
                                                                        "Register = 1 if a <= 0, otherwise 0")))),
                                        entry(
                                                "branch",
                                                group(
                                                        entry(
                                                                "beq",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a", ANY),
                                                                                new IC10Argument(
                                                                                        "b", ANY),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (equals(
                                                                                    args.value(0),
                                                                                    args.value(1)))
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Branch to line c if a == b")),
                                                        entry(
                                                                "beqz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) == 0)
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Branch to line b if a == 0")),
                                                        entry(
                                                                "bne",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a", ANY),
                                                                                new IC10Argument(
                                                                                        "b", ANY),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (!equals(
                                                                                    args.value(0),
                                                                                    args.value(1)))
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Branch to line c if a != b")),
                                                        entry(
                                                                "bnez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) != 0)
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Branch to line b if a != 0")),
                                                        entry(
                                                                "bgt",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    > args.number(
                                                                                            1))
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Branch to line c if a > b")),
                                                        entry(
                                                                "bgtz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) > 0)
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Branch to line b if a > 0")),
                                                        entry(
                                                                "bge",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    >= args.number(
                                                                                            1))
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Branch to line c if a >= b")),
                                                        entry(
                                                                "bgez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) >= 0)
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Branch to line b if a >= 0")),
                                                        entry(
                                                                "blt",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    < args.number(
                                                                                            1))
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Branch to line c if a < b")),
                                                        entry(
                                                                "bltz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) < 0)
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Branch to line b if a < 0")),
                                                        entry(
                                                                "ble",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    <= args.number(
                                                                                            1))
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Branch to line c if a <= b")),
                                                        entry(
                                                                "blez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) <= 0)
                                                                                env.line =
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Branch to line b if a <= 0")))),
                                        entry(
                                                "relative branch",
                                                group(
                                                        entry(
                                                                "breq",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a", ANY),
                                                                                new IC10Argument(
                                                                                        "b", ANY),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (equals(
                                                                                    args.value(0),
                                                                                    args.value(1)))
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Skip c lines if a == b")),
                                                        entry(
                                                                "breqz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) == 0)
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Skip b lines if a == 0")),
                                                        entry(
                                                                "brne",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a", ANY),
                                                                                new IC10Argument(
                                                                                        "b", ANY),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (!equals(
                                                                                    args.value(0),
                                                                                    args.value(1)))
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Skip c lines if a != b")),
                                                        entry(
                                                                "brnez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) != 0)
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Skip b lines if a != 0")),
                                                        entry(
                                                                "brgt",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    > args.number(
                                                                                            1))
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Skip c lines if a > b")),
                                                        entry(
                                                                "brgtz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) > 0)
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Skip b lines if a > 0")),
                                                        entry(
                                                                "brge",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    >= args.number(
                                                                                            1))
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Skip c lines if a >= b")),
                                                        entry(
                                                                "brgez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) >= 0)
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Skip b lines if a >= 0")),
                                                        entry(
                                                                "brlt",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    < args.number(
                                                                                            1))
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Skip c lines if a < b")),
                                                        entry(
                                                                "brltz",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) < 0)
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Skip b lines if a < 0")),
                                                        entry(
                                                                "brle",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "c",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0)
                                                                                    <= args.number(
                                                                                            1))
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        2);
                                                                        },
                                                                        "Skip c lines if a <= b")),
                                                        entry(
                                                                "brlez",
                                                                make(
                                                                        args(
                                                                                new IC10Argument(
                                                                                        "a",
                                                                                        NUMBER),
                                                                                new IC10Argument(
                                                                                        "b",
                                                                                        INTEGER)),
                                                                        (env, args) -> {
                                                                            if (args.number(0) <= 0)
                                                                                env.line +=
                                                                                        args
                                                                                                .integer(
                                                                                                        1);
                                                                        },
                                                                        "Skip b lines if a <= 0")))))),
                        entry(
                                "stack",
                                group(
                                        entry(
                                                "push",
                                                make(
                                                        args(new IC10Argument("a", ANY)),
                                                        (env, args) -> {
                                                            env.push(args.value(0));
                                                        },
                                                        "Pushes the value of a to the stack at sp and increments sp")),
                                        entry(
                                                "pop",
                                                make(
                                                        args(new IC10Argument("reg", REGISTER)),
                                                        (env, args) -> {
                                                            env.pop(args.register(0));
                                                        },
                                                        "Register = the value at the top of the stack and decrements sp")),
                                        entry(
                                                "peek",
                                                make(
                                                        args(new IC10Argument("reg", REGISTER)),
                                                        (env, args) -> {
                                                            env.peek(args.register(0));
                                                        },
                                                        "Register = the value at the top of the stack")))),
                        entry(
                                "j",
                                make(
                                        args(new IC10Argument("a", INTEGER)),
                                        (env, args) -> {
                                            env.line = args.integer(0);
                                        },
                                        "Jump execution to line a")),
                        entry(
                                "jr",
                                make(
                                        args(new IC10Argument("a", INTEGER)),
                                        (env, args) -> {
                                            env.line += args.integer(0);
                                        },
                                        "Skip execution by a lines")),
                        entry(
                                "jal",
                                make(
                                        args(new IC10Argument("a", INTEGER)),
                                        (env, args) -> {
                                            env.setRegister(
                                                    IC10State.register_ra,
                                                    ScriptValue.integral(env.line));
                                            env.line = args.integer(0);
                                        },
                                        "Jump execution to line a and store next line number in ra")),
                        entry(
                                "yield",
                                make(
                                        args(),
                                        (env, args) -> {
                                            env.yield = 10;
                                        },
                                        "Pauses execution for 1 stationeers tick (= half a second)",
                                        "assuming this node is in the tick event")),
                        entry(
                                "sleep",
                                make(
                                        args(new IC10Argument("a", INTEGER)),
                                        (env, args) -> {
                                            env.yield = args.integer(0);
                                        },
                                        "Pauses execution for a minecraft ticks",
                                        "assuming this node is in the tick event")),
                        entry(
                                "ror",
                                group(
                                        entry(
                                                "lr",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument(
                                                                        "frequency", STRING)),
                                                        (env, args) -> {
                                                            ScriptValue signal =
                                                                    env.node.host.radioListen(
                                                                            args.text(1));
                                                            if (signal != null)
                                                                env.setRegister(
                                                                        args.register(0),
                                                                        ScriptValue.text(
                                                                                ScriptValueConversions
                                                                                        .textOperand(
                                                                                                signal)));
                                                            else
                                                                env.setRegister(
                                                                        args.register(0),
                                                                        ScriptValue.text(""));
                                                        },
                                                        "Register = value from RoR signal with",
                                                        "specified frequency (as string)")),
                                        entry(
                                                "lnr",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument(
                                                                        "frequency", STRING)),
                                                        (env, args) -> {
                                                            ScriptValue signal =
                                                                    env.node.host.radioListen(
                                                                            args.text(1));
                                                            if (signal != null) {
                                                                Double num =
                                                                        ScriptValueConversions
                                                                                .numericOrNull(
                                                                                        signal);
                                                                env.setRegister(
                                                                        args.register(0),
                                                                        ScriptValue.decimal(
                                                                                num != null
                                                                                        ? num
                                                                                        : -1D));
                                                            } else
                                                                env.setRegister(
                                                                        args.register(0),
                                                                        ScriptValue.integral(-1));
                                                        },
                                                        "Register = numeric value from RoR signal with",
                                                        "specified frequency; -1 if invalid")),
                                        entry(
                                                "sr",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "frequency", STRING),
                                                                new IC10Argument("a", STRING)),
                                                        (env, args) -> {
                                                            env.node.host.radioBroadcast(
                                                                    args.text(0),
                                                                    ScriptValue.text(args.text(1)));
                                                        },
                                                        "RoR signal with specified frequency",
                                                        "= a (as string)")),
                                        entry(
                                                "snr",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "frequency", STRING),
                                                                new IC10Argument("a", INTEGER)),
                                                        (env, args) -> {
                                                            env.node.host.radioBroadcast(
                                                                    args.text(0),
                                                                    ScriptValue.integral(
                                                                            args.integer(1)));
                                                        },
                                                        "RoR signal with specified frequency",
                                                        "= a (as number)")))),
                        entry(
                                "variables",
                                group(
                                        entry(
                                                "llv",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument("name", STRING)),
                                                        (env, args) -> {
                                                            DataValue var =
                                                                    env.node.host.local(
                                                                            args.text(1));
                                                            env.setPanelRegister(
                                                                    args.register(0), var);
                                                        },
                                                        "Register =",
                                                        "Local variable with specified name")),
                                        entry(
                                                "lgv",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument("name", STRING)),
                                                        (env, args) -> {
                                                            DataValue var =
                                                                    env.node.host.global(
                                                                            args.text(1));
                                                            env.setPanelRegister(
                                                                    args.register(0), var);
                                                        },
                                                        "Register =",
                                                        "Global variable with specified name")),
                                        entry(
                                                "slv",
                                                make(
                                                        args(
                                                                new IC10Argument("name", STRING),
                                                                new IC10Argument("a", ANY)),
                                                        (env, args) -> {
                                                            env.node.host.local(
                                                                    args.text(0),
                                                                    args.value(1).toPanel());
                                                        },
                                                        "Local variable with specified name",
                                                        "= a (preserving its value type)")),
                                        entry(
                                                "snlv",
                                                make(
                                                        args(
                                                                new IC10Argument("name", STRING),
                                                                new IC10Argument("a", NUMBER)),
                                                        (env, args) -> {
                                                            env.node.host.local(
                                                                    args.text(0),
                                                                    new DataValueFloat(
                                                                            (float)
                                                                                    args.number(
                                                                                            1)));
                                                        },
                                                        "Local variable with specified name",
                                                        "= a (as number)")),
                                        entry(
                                                "sgv",
                                                make(
                                                        args(
                                                                new IC10Argument("name", STRING),
                                                                new IC10Argument("a", ANY)),
                                                        (env, args) -> {
                                                            env.node.host.global(
                                                                    args.text(0),
                                                                    args.value(1).toPanel());
                                                        },
                                                        "Global variable with specified name",
                                                        "= a (preserving its value type)")),
                                        entry(
                                                "sngv",
                                                make(
                                                        args(
                                                                new IC10Argument("name", STRING),
                                                                new IC10Argument("a", NUMBER)),
                                                        (env, args) -> {
                                                            env.node.host.global(
                                                                    args.text(0),
                                                                    new DataValueFloat(
                                                                            (float)
                                                                                    args.number(
                                                                                            1)));
                                                        },
                                                        "Global variable with specified name",
                                                        "= a (as number)")))),
                        entry(
                                "print",
                                make(
                                        args(
                                                new IC10Argument("a", STRING),
                                                new IC10Argument("b", ANY)),
                                        (env, args) -> {
                                            env.node.host.print(args.text(0), args.value(1));
                                        },
                                        "Sends message to players in 3x3x3 area",
                                        "in form of a: b")),
                        entry(
                                "querying",
                                group(
                                        entry(
                                                "query",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument("link", STRING),
                                                                new IC10Argument(
                                                                        "property", STRING)),
                                                        (env, args) -> {
                                                            DataValue var =
                                                                    env.node.host.query(
                                                                            args.text(1),
                                                                            args.text(2));
                                                            if (var == null)
                                                                env.setRegister(
                                                                        args.register(0),
                                                                        QUERY_ERROR);
                                                            else {
                                                                env.setPanelRegister(
                                                                        args.register(0), var);
                                                            }
                                                        },
                                                        "Register = property of linked machine")),
                                        entry(
                                                "queryadd",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument(
                                                                        "property", STRING)),
                                                        (env, args) ->
                                                                aggregateQuery(
                                                                        env,
                                                                        args,
                                                                        QueryReduction.SUM),
                                                        "Register = bulk query ADD with property")),
                                        entry(
                                                "queryavg",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument(
                                                                        "property", STRING)),
                                                        (env, args) ->
                                                                aggregateQuery(
                                                                        env,
                                                                        args,
                                                                        QueryReduction.MEAN),
                                                        "Register = bulk query AVERAGE with property")),
                                        entry(
                                                "querymul",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument(
                                                                        "property", STRING)),
                                                        (env, args) ->
                                                                aggregateQuery(
                                                                        env,
                                                                        args,
                                                                        QueryReduction.PRODUCT),
                                                        "Register = bulk query MULTIPLY with property")),
                                        entry(
                                                "queryh",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument(
                                                                        "property", STRING)),
                                                        (env, args) ->
                                                                aggregateQuery(
                                                                        env,
                                                                        args,
                                                                        QueryReduction.MAXIMUM),
                                                        "Register = bulk query HIGHEST with property")),
                                        entry(
                                                "queryl",
                                                make(
                                                        args(
                                                                new IC10Argument(
                                                                        "register", REGISTER),
                                                                new IC10Argument(
                                                                        "property", STRING)),
                                                        (env, args) ->
                                                                aggregateQuery(
                                                                        env,
                                                                        args,
                                                                        QueryReduction.MINIMUM),
                                                        "Register = bulk query LOWEST with property")))));
        var byName = new LinkedHashMap<String, IC10Instruction>();
        var names = new LinkedHashMap<IC10Instruction, String>();
        var categories = new LinkedHashMap<IC10Instruction, String>();
        collect(DEFINITIONS, "", byName, names, categories);
        instructions = Collections.unmodifiableMap(byName);
        instructionNames = Collections.unmodifiableMap(names);
        category = Collections.unmodifiableMap(categories);
    }
}
