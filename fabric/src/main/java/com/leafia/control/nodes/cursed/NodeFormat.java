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

package com.leafia.control.nodes.cursed;

import com.leafia.control.ControlProblem;
import com.leafia.control.InputPort;
import com.leafia.control.NodeConnection;
import com.leafia.control.NodeSystem;
import com.leafia.control.OutputPort;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import com.leafia.control.PortEdits;
import com.leafia.control.ValueType;
import com.leafia.control.nodes.Node;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.HashMap;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Pattern;
import net.minecraft.nbt.CompoundTag;

public class NodeFormat extends Node {
    private static final Pattern SPECIFIER =
            Pattern.compile("%(?:(\\d+)\\$)?([-#+ 0,(<]*)(\\d+)?(\\.\\d+)?([tT])?([a-zA-Z%])");

    private sealed interface Argument permits NumericArgument, TextArgument {
        void capture();

        Runnable preserve();

        Object convert(char conversion);
    }

    private static final class NumericArgument implements Argument {
        private final InputPort<DataValueFloat> port;
        private float value;

        NumericArgument(InputPort<DataValueFloat> port) {
            this.port = port;
        }

        @Override
        public void capture() {
            value = port.read().value();
        }

        @Override
        public Runnable preserve() {
            float saved = value;
            return () -> value = saved;
        }

        @Override
        public Object convert(char conversion) {
            if (conversion == 's' || conversion == 'S') return Float.toString(value);
            if ("doxX".indexOf(conversion) >= 0) return (long) value;
            return value;
        }
    }

    private static final class TextArgument implements Argument {
        private final InputPort<DataValue> port;
        private String value;

        TextArgument(InputPort<DataValue> port) {
            this.port = port;
        }

        @Override
        public void capture() {
            value = port.read().toString();
        }

        @Override
        public Runnable preserve() {
            String saved = value;
            return () -> value = saved;
        }

        @Override
        public Object convert(char conversion) {
            return value;
        }
    }

    private record Conversion(int start, int end, int logicalInput, char type, String suffix) {}

    private record Binding(Argument argument, char type) {}

    public final OutputPort<DataValueString> result;
    private String format = "%s";
    private String normalizedFormat = "%s";
    private String compiledSource;

    private enum FormatReason {
        LENGTH,
        WIDTH,
        PRECISION,
        CONVERSION,
        COUNT,
        INDEX,
        REUSE,
        SYNTAX,
        FLAGS
    }

    private record FormatIssue(FormatReason reason, String token) {
        @Override
        public String toString() {
            return reason.name() + "=" + token;
        }
    }

    private static final class FormatFailure extends IllegalArgumentException {
        final FormatIssue issue;

        FormatFailure(FormatReason reason, String token) {
            issue = new FormatIssue(reason, token);
        }
    }

    private static final class BoundedText implements Appendable {
        private final StringBuilder text = new StringBuilder();

        private void reserve(int count) {
            if (count > PanelLimits.MAX_TEXT_LENGTH - text.length())
                throw new FormatFailure(
                        FormatReason.LENGTH, Integer.toString(text.length() + count));
        }

        @Override
        public BoundedText append(CharSequence value) {
            CharSequence actual = value == null ? "null" : value;
            return append(actual, 0, actual.length());
        }

        @Override
        public BoundedText append(CharSequence value, int start, int end) {
            CharSequence actual = value == null ? "null" : value;
            reserve(end - start);
            text.append(actual, start, end);
            return this;
        }

        @Override
        public BoundedText append(char value) {
            reserve(1);
            text.append(value);
            return this;
        }

        @Override
        public String toString() {
            return text.toString();
        }
    }

    private static String render(String format, Object[] arguments) {
        var output = new BoundedText();
        try (var formatter = new Formatter(output, Locale.ROOT)) {
            formatter.format(format, arguments);
        }
        return output.toString();
    }

    private FormatIssue invalidReason;
    private List<Binding> bindings = List.of();
    private List<Argument> argumentOrder = List.of();

    public NodeFormat(float x, float y) {
        super(x, y);
        result = output("Output", ValueType.STRING, new DataValueString(""));
        editorElements = 1;
        updateFormat();
    }

    @Override
    public String type() {
        return "format";
    }

    public String format() {
        return format;
    }

    public NodeFormat setData(String format) {
        requireDetachedDefinition();
        this.format = Objects.requireNonNull(format);
        updateFormat();
        return this;
    }

    private void updateFormat() {
        Map<String, NodeConnection<?>> previous = new HashMap<>();
        for (NodeConnection<?> port : inputs) previous.put(port.name, port);
        resetInputs();
        invalidReason = null;
        bindings = List.of();
        argumentOrder = List.of();
        try {
            compile(previous);
        } catch (FormatFailure failure) {
            invalidReason = failure.issue;
            resetInputs();
        } catch (IllegalFormatException failure) {
            invalidReason = new FormatIssue(FormatReason.FLAGS, format);
            resetInputs();
        } catch (NumberFormatException | ArithmeticException failure) {
            invalidReason = new FormatIssue(FormatReason.INDEX, format);
            resetInputs();
        }
        recalcSize();
        resetEvaluation();
        if (!format.equals(compiledSource)) savedStateChanged();
        compiledSource = format;
    }

    private void compile(Map<String, NodeConnection<?>> previous) {
        if (format.length() > PanelLimits.MAX_FORMAT_SOURCE_LENGTH)
            throw new FormatFailure(FormatReason.LENGTH, Integer.toString(format.length()));
        List<Conversion> conversions = new ArrayList<>();
        TreeMap<Integer, Boolean> numeric = new TreeMap<>();
        var matcher = SPECIFIER.matcher(format);
        int ordinary = 0;
        int last = -1;
        int cursor = 0;
        while ((cursor = format.indexOf('%', cursor)) >= 0) {
            matcher.region(cursor, format.length());
            if (!matcher.lookingAt())
                throw new FormatFailure(FormatReason.SYNTAX, Integer.toString(cursor));
            int start = cursor;
            cursor = matcher.end();
            char type = matcher.group(6).charAt(0);
            String flags = matcher.group(2);
            if (matcher.group(3) != null
                    && Integer.parseInt(matcher.group(3)) > PanelLimits.MAX_FORMAT_WIDTH)
                throw new FormatFailure(FormatReason.WIDTH, matcher.group(3));
            if (matcher.group(4) != null
                    && Integer.parseInt(matcher.group(4).substring(1))
                            > PanelLimits.MAX_FORMAT_PRECISION)
                throw new FormatFailure(FormatReason.PRECISION, matcher.group(4));
            if (type == '%' || type == 'n') continue;
            if (matcher.group(5) != null || "sSdoxXeEfgGaA".indexOf(type) < 0)
                throw new FormatFailure(FormatReason.CONVERSION, Character.toString(type));
            if (conversions.size() == PanelLimits.MAX_FORMAT_ARGUMENTS)
                throw new FormatFailure(
                        FormatReason.COUNT, Integer.toString(conversions.size() + 1));
            int logical;
            if (flags.indexOf('<') >= 0) {
                if (matcher.group(1) != null)
                    throw new FormatFailure(FormatReason.REUSE, matcher.group());
                logical = last;
            } else if (matcher.group(1) != null)
                logical = Math.subtractExact(Integer.parseInt(matcher.group(1)), 1);
            else logical = ordinary++;
            if (logical < 0)
                throw new FormatFailure(FormatReason.INDEX, Integer.toString(logical + 1));
            last = logical;
            numeric.merge(logical, type != 's' && type != 'S', Boolean::logicalOr);
            String suffix =
                    flags.replace("<", "")
                            + (matcher.group(3) == null ? "" : matcher.group(3))
                            + (matcher.group(4) == null ? "" : matcher.group(4))
                            + type;
            conversions.add(new Conversion(start, cursor, logical, type, suffix));
        }
        Map<Integer, Argument> arguments = new HashMap<>();
        for (var entry : numeric.entrySet()) {
            String name = "Input " + (entry.getKey() + 1);
            NodeConnection<?> old = previous.get(name);
            if (entry.getValue()) {
                InputPort<DataValueFloat> port =
                        input(name, ValueType.NUMBER, new DataValueFloat(0));
                preserve(port, old);
                arguments.put(entry.getKey(), new NumericArgument(port));
            } else {
                InputPort<DataValue> port = input(name, ValueType.ANY, new DataValueString(""));
                preserve(port, old);
                arguments.put(entry.getKey(), new TextArgument(port));
            }
        }
        argumentOrder = numeric.keySet().stream().map(arguments::get).toList();
        List<Binding> result = new ArrayList<>();
        StringBuilder normalized = new StringBuilder();
        cursor = 0;
        for (Conversion conversion : conversions) {
            normalized
                    .append(format, cursor, conversion.start())
                    .append('%')
                    .append(result.size() + 1)
                    .append('$')
                    .append(conversion.suffix());
            cursor = conversion.end();
            result.add(new Binding(arguments.get(conversion.logicalInput()), conversion.type()));
        }
        normalizedFormat = normalized.append(format, cursor, format.length()).toString();
        bindings = List.copyOf(result);
        Object[] examples = new Object[bindings.size()];
        for (int i = 0; i < examples.length; i++) {
            char conversion = bindings.get(i).type();
            if (conversion == 's' || conversion == 'S') examples[i] = "";
            else if ("doxX".indexOf(conversion) >= 0) examples[i] = 0L;
            else examples[i] = 0.0F;
        }
        render(normalizedFormat, examples);
    }

    private static void preserve(InputPort<?> port, NodeConnection<?> previous) {
        if (previous == null || previous.type != port.type) return;
        PortEdits.setDefault(port, previous.defaultValue());
        if (previous.sourceNode() != null
                && previous.sourceIndex() >= 0
                && previous.sourceIndex() < previous.sourceNode().outputs.size()
                && port.valueType.accepts(
                        previous.sourceNode().outputs.get(previous.sourceIndex()).valueType))
            PortEdits.connect(
                    port, previous.sourceNode(), previous.sourceIndex(), previous.drawsLine());
    }

    @Override
    protected Runnable preserveEventBinding() {
        List<Runnable> saved = new ArrayList<>(argumentOrder.size());
        for (Argument argument : argumentOrder) saved.add(argument.preserve());
        return () -> saved.forEach(Runnable::run);
    }

    @Override
    protected void compute() {
        if (invalidReason != null)
            throw fault(ControlProblem.INVALID_FORMAT, invalidReason.toString());
        Object[] arguments = new Object[bindings.size()];
        try {
            for (Argument argument : argumentOrder) argument.capture();
            for (int i = 0; i < arguments.length; i++) {
                Binding binding = bindings.get(i);
                arguments[i] = binding.argument().convert(binding.type());
            }
            String result = render(normalizedFormat, arguments);
            this.result.publish(new DataValueString(result));
        } catch (FormatFailure failure) {
            throw fault(ControlProblem.INVALID_FORMAT, failure.issue.toString());
        } catch (IllegalFormatException failure) {
            throw fault(ControlProblem.INVALID_FORMAT, "FLAGS=" + format);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag, NodeSystem system) {
        tag.putString("format", format);
        return super.writeToNBT(tag, system);
    }

    @Override
    public void readFromNBT(CompoundTag tag, NodeSystem system) {
        requireDetachedDefinition();
        format = PanelTagRead.text(tag, "format", PanelLimits.MAX_TEXT_LENGTH);
        updateFormat();
        super.readFromNBT(tag, system);
    }
}
