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
    private static @Nullable ClientLevel owner;
    private static List<FalloutField> fields = List.of();
    private static long receivedTick;
    private static long serverTick;

    private FalloutFieldsClient() {}

    public static void initialize() {
        FalloutSnapshotPayload.CLIENT = FalloutFieldsClient::receive;
    }

    public static void clear() {
        owner = null;
        fields = List.of();
        receivedTick = 0;
        serverTick = 0;
    }

    private static void receive(FalloutSnapshotPayload payload) {
        var level = Minecraft.getInstance().level;
        if (level == null || !level.dimension().identifier().equals(payload.dimension)) return;
        if (level == owner && payload.gameTime < serverTick) return;
        owner = level;
        fields = payload.fields;
        receivedTick = GameTime.ticks();
        serverTick = payload.gameTime;
    }

    public static List<FalloutField> fields(ClientLevel level) {
        if (level != owner) return List.of();
        return fields;
    }

    public static long additionalTicks(ClientLevel level) {
        return level == owner ? Math.max(0, GameTime.ticks() - receivedTick) : 0;
    }

    public static @Nullable FalloutField densest(ClientLevel level, double x, double z) {
        if (level != owner) return null;
        long age = additionalTicks(level);
        FalloutField chosen = null;
        double strongest = 0;
        for (var field : fields)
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
