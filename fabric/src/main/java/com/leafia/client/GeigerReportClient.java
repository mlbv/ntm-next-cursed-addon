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

import com.leafia.items.tool.CursedGeigerReport;
import com.leafia.packet.GeigerReportPayload;
import net.minecraft.client.Minecraft;

public final class GeigerReportClient {
    private GeigerReportClient() {}

    public static void receive(GeigerReportPayload payload) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        for (var line : CursedGeigerReport.lines(payload.readings, SludgeUnits.enabled()))
            player.sendSystemMessage(line);
    }
}
