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

public enum EditError {
    STALE_SESSION("stale"),
    INVALID_DOCUMENT("invalid_document"),
    INVALID_VALUE("invalid_value"),
    INVALID_GEOMETRY("invalid_geometry"),
    OVERLAP("overlap"),
    OVERHANG("overhang"),
    INVALID_GRAPH("invalid_graph"),
    INCOMPATIBLE_PORT("incompatible_port"),
    UNKNOWN_NODE("unknown_node"),
    INVALID_IDENTITY("invalid_identity"),
    LIMIT_EXCEEDED("limit_exceeded");

    private final String id;

    EditError(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "gui.leafia.control_panel.edit." + id;
    }

    public static EditError fromId(String id) {
        for (var error : values()) if (error.id.equals(id)) return error;
        throw new IllegalArgumentException("Unknown panel edit result " + id);
    }
}
