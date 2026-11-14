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

package com.leafia.blockentity.machine.elevator;

public enum ElevatorStyle {
    S6_FLOOR("s6floor", Surface.FLOOR),
    S6_CEILING("s6ceiling", Surface.CEILING),
    S6_DOOR("s6door", Surface.WALL),
    S6_WALL("s6wall", Surface.WALL),
    S6_WINDOW("s6window", Surface.WALL),
    SKYLIFT_DOOR("skyliftdoor", Surface.WALL);

    public enum Surface {
        FLOOR,
        CEILING,
        WALL
    }

    private final String id;
    private final Surface surface;

    ElevatorStyle(String id, Surface surface) {
        this.id = id;
        this.surface = surface;
    }

    public String id() {
        return id;
    }

    public Surface surface() {
        return surface;
    }

    public boolean door() {
        return this == S6_DOOR || this == SKYLIFT_DOOR;
    }
}
