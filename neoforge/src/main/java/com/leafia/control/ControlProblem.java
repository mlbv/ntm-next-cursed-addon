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

public enum ControlProblem {
    NONFINITE("nonfinite"),
    INVALID_COLOR("invalid_color"),
    INVALID_DURATION("invalid_duration"),
    DFC_LEVEL_RANGE("dfc_level_range", "gui.leafia.dfc.control.level_range"),
    CYCLE("cycle"),
    DEPTH("depth"),
    EVENT_DEPTH("event_depth"),
    EVENT_BUDGET("event_budget"),
    MISSING_OUTPUT("missing_output"),
    TYPE_MISMATCH("type_mismatch"),
    INVALID_OWNER("invalid_owner"),
    MISSING_KEY("missing_key"),
    INVALID_FORMAT("invalid_format"),
    UNCONFIGURED("unconfigured"),
    MISSING_ENDPOINT("missing_endpoint"),
    MISSING_QUERY("missing_query"),
    INVALID_RANGE("invalid_range"),
    EVALUATION_BUDGET("evaluation_budget"),
    MISSING_VARIABLE("missing_variable"),
    INVALID_OUTPUT("invalid_output"),
    MISSING_EVENT_FIELD("missing_event_field"),
    INVALID_VALUE("invalid_value"),
    VM_STATE_BUDGET("vm_state_budget"),
    DEFINITION_BUDGET("definition_budget"),
    MATH_DOMAIN("math_domain");

    private static final int MAX_DETAIL_LENGTH = 512;
    private final String id;
    private final String translationKey;

    ControlProblem(String id) {
        this(id, "gui.leafia.control.runtime." + id);
    }

    ControlProblem(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public static ControlProblem fromId(String id) {
        return switch (id) {
            case "nonfinite" -> NONFINITE;
            case "invalid_color" -> INVALID_COLOR;
            case "invalid_duration" -> INVALID_DURATION;
            case "dfc_level_range" -> DFC_LEVEL_RANGE;
            case "cycle" -> CYCLE;
            case "depth" -> DEPTH;
            case "event_depth" -> EVENT_DEPTH;
            case "event_budget" -> EVENT_BUDGET;
            case "missing_output" -> MISSING_OUTPUT;
            case "type_mismatch" -> TYPE_MISMATCH;
            case "invalid_owner" -> INVALID_OWNER;
            case "missing_key" -> MISSING_KEY;
            case "invalid_format" -> INVALID_FORMAT;
            case "unconfigured" -> UNCONFIGURED;
            case "missing_endpoint" -> MISSING_ENDPOINT;
            case "missing_query" -> MISSING_QUERY;
            case "invalid_range" -> INVALID_RANGE;
            case "evaluation_budget" -> EVALUATION_BUDGET;
            case "missing_variable" -> MISSING_VARIABLE;
            case "invalid_output" -> INVALID_OUTPUT;
            case "missing_event_field" -> MISSING_EVENT_FIELD;
            case "invalid_value" -> INVALID_VALUE;
            case "vm_state_budget" -> VM_STATE_BUDGET;
            case "definition_budget" -> DEFINITION_BUDGET;
            case "math_domain" -> MATH_DOMAIN;
            default -> throw new PanelFormatException("Unknown panel runtime problem code: " + id);
        };
    }

    static String boundedDetail(String detail) {
        var result = new StringBuilder(Math.min(detail.length(), MAX_DETAIL_LENGTH));
        for (int offset = 0; offset < detail.length(); ) {
            int value = detail.codePointAt(offset);
            String escaped =
                    switch (value) {
                        case '\n' -> "\\n";
                        case '\r' -> "\\r";
                        case '\t' -> "\\t";
                        default -> new String(Character.toChars(value));
                    };
            if (result.length() + escaped.length() > MAX_DETAIL_LENGTH - 1)
                return result.append('\u2026').toString();
            result.append(escaped);
            offset += Character.charCount(value);
        }
        return result.toString();
    }
}
