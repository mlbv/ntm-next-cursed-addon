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

package com.leafia.control.nodes;

import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import com.leafia.control.PanelTagRead;
import net.minecraft.nbt.CompoundTag;

public final class NodeOptions {
    private NodeOptions() {}

    public static <E extends Enum<E>> E read(CompoundTag tag, String key, Class<E> type) {
        String value = PanelTagRead.text(tag, key, PanelLimits.MAX_KEY_LENGTH);
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException failure) {
            throw new PanelFormatException("Invalid node option " + key + ": " + value, failure);
        }
    }
}
