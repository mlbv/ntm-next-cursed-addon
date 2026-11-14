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

public final class PanelReadBudget {
    private int nodes;
    private int programBytes;

    public void nodes(int count) {
        if (count < 0 || count > PanelLimits.MAX_NODES - nodes)
            throw new PanelFormatException("Panel node count exceeds " + PanelLimits.MAX_NODES);
        nodes += count;
    }

    public void program(int bytes) {
        if (bytes < 0 || bytes > PanelLimits.MAX_PAYLOAD_BYTES - programBytes)
            throw new PanelFormatException(
                    "Expanded panel programs exceed " + PanelLimits.MAX_PAYLOAD_BYTES + " bytes");
        programBytes += bytes;
    }
}
