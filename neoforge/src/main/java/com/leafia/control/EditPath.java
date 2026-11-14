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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public record EditPath(List<Segment> segments) {
    public static final int MAX_SEGMENTS = 128;
    public static final EditPath ROOT = new EditPath(List.of());

    public EditPath {
        segments = List.copyOf(segments);
        if (segments.size() > MAX_SEGMENTS)
            throw new IllegalArgumentException("Editor diagnostic path is too deep");
    }

    public enum Field {
        DOCUMENT,
        GEOMETRY,
        CONTROLS,
        VARIABLES,
        CUSTOM_VARIABLES,
        CONFIGURATION,
        LINKS,
        SEND_GRAPHS,
        RECEIVE_GRAPHS,
        NODES,
        INPUTS,
        OUTPUTS,
        PORT_TYPE,
        PORT_VALUE,
        EDGE,
        PROGRAM,
        SOURCE,
        TEXT,
        IDENTITY,
        EVENT;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public sealed interface Segment permits Member, Element, Entry {}

    public record Member(Field field) implements Segment {}

    public record Element(int index) implements Segment {
        public Element {
            if (index < 0) throw new IllegalArgumentException("Negative diagnostic index");
        }
    }

    public record Entry(String key) implements Segment {
        public Entry {
            if (key.length() > PanelLimits.MAX_KEY_LENGTH)
                throw new IllegalArgumentException("Diagnostic key is too long");
        }
    }

    public static EditPath of(Field field) {
        return ROOT.member(field);
    }

    public EditPath member(Field field) {
        return append(new Member(field));
    }

    public EditPath element(int index) {
        return append(new Element(index));
    }

    public EditPath entry(String key) {
        return append(new Entry(key));
    }

    public EditPath then(EditPath suffix) {
        var result = new ArrayList<>(segments);
        result.addAll(suffix.segments);
        return new EditPath(result);
    }

    private EditPath append(Segment segment) {
        var result = new ArrayList<>(segments);
        result.add(segment);
        return new EditPath(result);
    }

    public String displayValue() {
        if (segments.isEmpty()) return Field.DOCUMENT.id();
        return segments.stream()
                .map(
                        segment ->
                                switch (segment) {
                                    case Member member -> member.field.id();
                                    case Element element -> "[" + element.index + "]";
                                    case Entry entry -> "[" + entry.key + "]";
                                })
                .collect(Collectors.joining("."));
    }
}
