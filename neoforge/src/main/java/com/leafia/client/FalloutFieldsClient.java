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

import com.hbm.util.GameTime;
import com.leafia.handler.fallout.FalloutField;
import com.leafia.packet.FalloutSnapshotPayload;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;

public final class FalloutFieldsClient {
    public static final class LevelState {
        private List<FalloutField> fields = List.of();
        private long receivedTick;
        private long serverTick = Long.MIN_VALUE;
    }

    private FalloutFieldsClient() {}

    public static void initialize() {
        FalloutSnapshotPayload.CLIENT = FalloutFieldsClient::receive;
    }

    private static void receive(FalloutSnapshotPayload payload) {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().identifier().equals(payload.dimension)) return;
        var state = CursedClientLevel.of(level).leafia$fallout();
        if (payload.gameTime < state.serverTick) return;
        state.fields = payload.fields;
        state.receivedTick = GameTime.ticks();
        state.serverTick = payload.gameTime;
    }

    public static List<FalloutField> fields(ClientLevel level) {
        return CursedClientLevel.of(level).leafia$fallout().fields;
    }

    public static long additionalTicks(ClientLevel level) {
        return Math.max(
                0, GameTime.ticks() - CursedClientLevel.of(level).leafia$fallout().receivedTick);
    }

    public static @Nullable FalloutField densest(ClientLevel level, double x, double z) {
        long age = additionalTicks(level);
        FalloutField chosen = null;
        double strongest = 0;
        for (var field : fields(level))
            if (field.contains(x, z)) {
                double strength = field.density(age) * field.distanceMultiplier(x, z);
                if (strength >= strongest) {
                    chosen = field;
                    strongest = strength;
                }
            }
        return chosen;
    }
}
