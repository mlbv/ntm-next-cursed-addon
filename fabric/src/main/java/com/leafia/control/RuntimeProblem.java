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

import java.util.UUID;

public record RuntimeProblem(
        UUID nodeId,
        String graph,
        String event,
        int receiverIndex,
        ControlProblem code,
        String detail) {
    public RuntimeProblem {
        if (receiverIndex < -1 || receiverIndex >= PanelLimits.MAX_NODES)
            throw new PanelFormatException(
                    "Invalid panel runtime receiver index: " + receiverIndex);
        if (graph.length() > PanelLimits.MAX_TEXT_LENGTH
                || event.length() > PanelLimits.MAX_KEY_LENGTH)
            throw new PanelFormatException("Panel runtime problem location exceeds its limits");
        detail = ControlProblem.boundedDetail(detail);
    }
}
