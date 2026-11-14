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

package com.leafia.blockentity.machine;

import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.platform.Network;
import com.hbm.platform.ServerEvents;
import com.leafia.packet.CursedWindPayload;
import com.leafia.saveddata.CursedWindData;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class CursedWind {
    private static double clientPower, clientAngle, clientLastAngle;

    private CursedWind() {}

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        CursedWindPayload.TYPE,
                        CursedWindPayload.STREAM_CODEC,
                        CursedWindPayload::handle,
                        PayloadHandlerThread.MAIN));
        final Consumer<ServerPlayer> callback =
                player ->
                        PacketWire.sendTo(
                                new CursedWindPayload(
                                        CursedWindData.get(player.level().getServer())),
                                player);
        ServerEvents.JOIN.add(callback);
    }

    public static double multiplier(Level level) {
        return level.dimension() == Level.OVERWORLD ? 1 : 0;
    }

    public static double clientPower() {
        return clientPower;
    }

    public static double clientAngle() {
        return clientAngle;
    }

    public static double clientLastAngle() {
        return clientLastAngle;
    }

    public static void clearClient() {
        receive(0, 0, 0);
    }

    public static void receive(double power, double angle, double lastAngle) {
        clientPower = power;
        clientAngle = angle;
        clientLastAngle = lastAngle;
    }

    public static void tick(MinecraftServer server) {
        if (!server.tickRateManager().runsNormally()) return;
        CursedWindData wind = CursedWindData.get(server);
        wind.tick();
        PacketWire.sendToAll(new CursedWindPayload(wind));
    }
}
