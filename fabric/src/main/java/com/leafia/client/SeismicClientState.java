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

package com.leafia.client;

import com.leafia.packet.SeismicSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class SeismicClientState {
    private static Identifier dimension;
    private static float seismic;
    private static boolean automatic;

    private SeismicClientState() {}

    public static void receive(SeismicSyncPayload payload) {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().identifier().equals(payload.dimension)) return;
        dimension = payload.dimension;
        seismic = payload.seismic;
        automatic = payload.automatic;
    }

    private static boolean current() {
        var level = Minecraft.getInstance().level;
        return level != null && level.dimension().identifier().equals(dimension);
    }

    public static float value() {
        return current() ? seismic : 0;
    }

    public static boolean automatic() {
        return current() && automatic;
    }

    public static void clear() {
        dimension = null;
        seismic = 0;
        automatic = false;
    }
}
