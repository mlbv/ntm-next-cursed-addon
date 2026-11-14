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

package com.leafia.handler.fallout;

import com.hbm.packet.PacketWire;
import com.hbm.packet.PayloadHandlerThread;
import com.hbm.platform.Network;
import com.hbm.platform.PlayerLevelChange;
import com.hbm.platform.ServerEvents;
import com.leafia.packet.FalloutSnapshotPayload;
import com.leafia.saveddata.FalloutSavedData;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class FalloutFields {
    private FalloutFields() {}

    public static void register() {
        Network.clientbound.add(
                new Network.Registration<>(
                        FalloutSnapshotPayload.TYPE,
                        FalloutSnapshotPayload.STREAM_CODEC,
                        FalloutSnapshotPayload::handle,
                        PayloadHandlerThread.MAIN));
        final Consumer<ServerPlayer> callback = FalloutFields::sendTo;
        ServerEvents.JOIN.add(callback);
        final Consumer<ServerPlayer> callback2 = FalloutFields::sendTo;
        ServerEvents.RESPAWN.add(callback2);
        final PlayerLevelChange callback3 = (player, origin, destination) -> sendTo(player);
        ServerEvents.LEVEL_CHANGE.add(callback3);
        final Consumer<MinecraftServer> callback4 =
                server -> {
                    if (!server.tickRateManager().runsNormally()) return;
                    for (var level : server.getAllLevels()) {
                        var data = level.getDataStorage().get(FalloutSavedData.TYPE);
                        if (data != null && data.tick(level)) synchronize(level, data);
                    }
                };
        ServerEvents.TICK_POST.add(callback4);
    }

    public static FalloutField add(ServerLevel level, double x, double z, double radius) {
        var field = new FalloutField(x, z, radius, 0);
        var data = level.getDataStorage().computeIfAbsent(FalloutSavedData.TYPE);
        data.add(field);
        synchronize(level, data);
        return field;
    }

    public static List<FalloutField> fields(ServerLevel level) {
        var data = level.getDataStorage().get(FalloutSavedData.TYPE);
        return data == null ? List.of() : data.fields();
    }

    public static void expireCovering(ServerLevel level, double x, double z) {
        var data = level.getDataStorage().get(FalloutSavedData.TYPE);
        if (data != null && data.expireCovering(x, z)) synchronize(level, data);
    }

    private static void synchronize(ServerLevel level, FalloutSavedData data) {
        PacketWire.sendToDimension(
                new FalloutSnapshotPayload(
                        level.dimension().identifier(), level.getGameTime(), data.fields()),
                level);
        data.synchronizedNow();
    }

    private static void sendTo(ServerPlayer player) {
        var level = player.level();
        PacketWire.sendTo(
                new FalloutSnapshotPayload(
                        level.dimension().identifier(), level.getGameTime(), fields(level)),
                player);
    }
}
