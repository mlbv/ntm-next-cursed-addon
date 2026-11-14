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

public final class PanelLimits {
    public static final int MAX_CONTROLS = 256;
    public static final int MAX_NODES = 4096;
    public static final int MAX_GRAPH_DEPTH = 32;
    public static final int MAX_PORTS = 128;
    public static final int MAX_LINKS = 256;
    public static final int MAX_VARIABLES = 4096;
    public static final int MAX_KEY_LENGTH = 128;
    public static final int MAX_TEXT_LENGTH = 16384;
    public static final int MAX_PROGRAM_LENGTH = 65536;
    public static final int MAX_PAYLOAD_BYTES = 2 * 1024 * 1024;
    public static final int MAX_COMPOSITE_MEMBERS = 128;
    public static final int MAX_VALUE_DEPTH = 8;
    public static final int MAX_VALUE_NODES = 8192;
    public static final int MAX_VALUE_TEXT_CHARACTERS = 1024 * 1024;
    public static final int MAX_EVALUATION_DEPTH = 128;
    public static final int MAX_EVENT_DEPTH = 64;
    public static final int MAX_EVENT_DELIVERIES = 4096;
    public static final int MAX_RUNTIME_PROBLEMS = 4096;
    public static final int MAX_BROADCAST_EVENTS = 128;
    public static final int MAX_FORMAT_SOURCE_LENGTH = 4096;
    public static final int MAX_FORMAT_ARGUMENTS = 64;
    public static final int MAX_FORMAT_WIDTH = 4096;
    public static final int MAX_FORMAT_PRECISION = 128;
    public static final int MAX_RANDOM_ATTEMPTS = 64;

    public static final int MAX_PERSISTED_STATE_BYTES = 1024 * 1024;

    private PanelLimits() {}
}
