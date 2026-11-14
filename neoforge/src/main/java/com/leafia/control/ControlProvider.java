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

import com.leafia.control.types.DataValue;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface ControlProvider {
    default boolean controlEndpointActive() {
        return true;
    }

    default List<String> getInEvents() {
        return List.of();
    }

    default List<String> getOutEvents() {
        return List.of();
    }

    default Map<String, DataValue> getQueryData() {
        return Map.of();
    }

    default void receiveEvent(BlockPos from, ControlEvent event) {}

    BlockPos getControlPos();

    Level getControlWorld();
}
