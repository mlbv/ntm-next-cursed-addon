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

package com.leafia.inventory.container;

import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.packet.APRConfigurationPayload;
import com.leafia.packet.APRControlPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class APRMenus {
    private APRMenus() {}

    public static void open(Player player, APRCoreBlockEntity core) {
        if (!(player instanceof ServerPlayer server) || player.isSpectator()) return;
        core.syncTo(server);
        (core.assembled() ? CursedMenus.APR_MAIN : CursedMenus.APR_CONFIGURATION)
                .open(player, core);
    }

    public static void register() {
        APRConfigurationPayload.register();
        APRControlPayload.register();
    }
}
