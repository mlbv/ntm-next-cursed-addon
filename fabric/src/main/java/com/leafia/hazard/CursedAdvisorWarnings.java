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

package com.leafia.hazard;

import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.platform.Network;
import com.leafia.items.special.AdvisorWarningKind;
import com.leafia.packet.CursedAdvisorWarningPayload;
import net.minecraft.server.level.ServerPlayer;

public final class CursedAdvisorWarnings {
    private static int pending;

    private CursedAdvisorWarnings() {}

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        CursedAdvisorWarningPayload.TYPE,
                        CursedAdvisorWarningPayload.STREAM_CODEC,
                        CursedAdvisorWarningPayload::handle,
                        PayloadHandlerThread.MAIN));
    }

    public static void emit(ServerPlayer player, int warning) {
        ((com.leafia.extprop.AdvisorPlayerState) (player))
                .advisor$raise(AdvisorWarningKind.hazard(warning));
        PacketWire.sendTo(new CursedAdvisorWarningPayload(warning), player);
    }

    public static void receive(int warning) {
        pending |= 1 << warning;
    }

    public static boolean pending(int warning) {
        return (pending & (1 << warning)) != 0;
    }

    public static boolean consume(int warning) {
        boolean present = pending(warning);
        pending &= ~(1 << warning);
        return present;
    }

    public static void clear() {
        pending = 0;
    }
}
