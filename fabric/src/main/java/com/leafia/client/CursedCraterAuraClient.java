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
import net.minecraft.world.entity.player.Player;

public final class CursedCraterAuraClient {
    private CursedCraterAuraClient() {}

    public static void receive(CraterAuraPayload payload) {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null
                || client.player == null
                || !level.dimension().identifier().equals(payload.dimension)) return;
        ((com.leafia.client.CraterAuraViewer) (client.player)).leafia$craterAura(payload.allowed);
    }

    public static boolean allowed(Player player) {
        return player == Minecraft.getInstance().player
                && ((CraterAuraViewer) player).leafia$craterAura();
    }
}
