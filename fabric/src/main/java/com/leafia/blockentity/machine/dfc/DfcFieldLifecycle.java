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

package com.leafia.blockentity.machine.dfc;

import com.hbm.entity.logic.NukeExplosionMK3Entity;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.minecraft.server.level.ServerLevel;

public final class DfcFieldLifecycle {
    private DfcFieldLifecycle() {}

    public static void register() {
        final Consumer<ServerLevel> callback = DfcFieldLifecycle::levelLoaded;
        ServerLevelEvents.LOAD.register((server, level) -> callback.accept(level));
    }

    public static void levelLoaded(ServerLevel level) {
        NukeExplosionMK3Entity.at.keySet().removeIf(entry -> entry.dim() == level.dimension());
    }
}
