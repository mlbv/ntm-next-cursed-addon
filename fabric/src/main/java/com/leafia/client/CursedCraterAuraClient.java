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

import com.leafia.packet.CraterAuraPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public final class CursedCraterAuraClient {
    private static @Nullable ClientLevel owner;
    private static @Nullable LocalPlayer viewer;
    private static boolean allowed;

    private CursedCraterAuraClient() {}

    public static void clear() {
        owner = null;
        viewer = null;
        allowed = false;
    }

    public static void receive(CraterAuraPayload payload) {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null
                || client.player == null
                || !level.dimension().identifier().equals(payload.dimension)) return;
        owner = level;
        viewer = client.player;
        allowed = payload.allowed;
    }

    public static boolean allowed(Player player) {
        var client = Minecraft.getInstance();
        return allowed && owner == client.level && viewer == client.player && player == viewer;
    }
}
