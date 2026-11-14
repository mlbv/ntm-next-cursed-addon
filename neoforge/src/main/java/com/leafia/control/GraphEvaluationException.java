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

public final class GraphEvaluationException extends RuntimeException {
    private final UUID nodeId;
    private final ControlProblem code;
    private final String detail;

    public GraphEvaluationException(UUID nodeId, ControlProblem code, String detail) {
        super(code.id(), null, false, false);
        this.nodeId = nodeId;
        this.code = code;
        this.detail = ControlProblem.boundedDetail(detail);
    }

    public UUID nodeId() {
        return nodeId;
    }

    public ControlProblem code() {
        return code;
    }

    public String detail() {
        return detail;
    }
}
