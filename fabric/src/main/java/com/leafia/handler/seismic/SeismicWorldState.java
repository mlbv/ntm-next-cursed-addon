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

package com.leafia.handler.seismic;

import com.hbm.handler.ImpactWorldHandler;
import com.hbm.packet.PacketWire;
import com.hbm.platform.PlayerLevelChange;
import com.hbm.platform.ServerEvents;
import com.hbm.saveddata.TomSaveData;
import com.leafia.packet.SeismicCollapsePayload;
import com.leafia.packet.SeismicSyncPayload;
import com.leafia.saveddata.SeismicWorldData;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class SeismicWorldState {
    private static final IdentityHashMap<ServerLevel, LongLinkedOpenHashSet> QUEUED =
            new IdentityHashMap<>();
    private static final Map<UUID, Snapshot> SENT = new HashMap<>();

    private record Snapshot(Identifier dimension, float seismic, boolean automatic) {}

    private SeismicWorldState() {}

    public static void register() {
        SeismicSyncPayload.register();
        SeismicCollapsePayload.register();
        final Consumer<ServerPlayer> callback = player -> SENT.remove(player.getUUID());
        ServerEvents.JOIN.add(callback);
        final Consumer<ServerPlayer> callback2 = player -> SENT.remove(player.getUUID());
        ServerEvents.RESPAWN.add(callback2);
        final PlayerLevelChange callback3 =
                (player, origin, destination) -> SENT.remove(player.getUUID());
        ServerEvents.LEVEL_CHANGE.add(callback3);
        final Consumer<ServerPlayer> callback4 = player -> SENT.remove(player.getUUID());
        ServerEvents.DISCONNECT.add(callback4);
        final Consumer<MinecraftServer> callback5 =
                server -> {
                    QUEUED.clear();
                    SENT.clear();
                    StructuralIntegrity.clear();
                };
        ServerEvents.STOPPING.add(callback5);
        final Consumer<MinecraftServer> callback6 = SeismicWorldState::sync;
        ServerEvents.TICK_POST.add(callback6);
    }

    public static void beforeImpactTick(MinecraftServer server) {
        if (!ImpactWorldHandler.simulationTick(server)) return;
        StructuralIntegrity.beginTick();
        var pending = new IdentityHashMap<>(QUEUED);
        QUEUED.clear();
        for (var entry : pending.entrySet())
            for (long packed : entry.getValue())
                StructuralIntegrity.handleBlock(entry.getKey(), BlockPos.of(packed));
        for (var level : server.getAllLevels()) {
            var impact = TomSaveData.getExisting(level);
            var seismic = SeismicWorldData.existing(level);
            if (impact != null && impact.fire > 0) {
                if (seismic == null) seismic = SeismicWorldData.get(level);
                seismic.settle(true);
            } else if (seismic != null) seismic.settle(false);
        }
    }

    private static void queue(ServerLevel level, BlockPos pos) {
        QUEUED.computeIfAbsent(level, key -> new LongLinkedOpenHashSet()).add(pos.asLong());
    }

    public static void placed(ServerLevel level, BlockPos pos) {
        var data = SeismicWorldData.existing(level);
        if (data != null && data.value() > 0) queue(level, pos);
    }

    public static void neighbors(ServerLevel level, BlockPos pos, @Nullable Direction omitted) {
        if (!SeismicConfig.automatic()) return;
        queue(level, pos);
        for (var direction : Direction.VALUES)
            if (direction != omitted) queue(level, pos.relative(direction));
    }

    private static void sync(MinecraftServer server) {
        boolean automatic = SeismicConfig.automatic();
        for (var player : server.getPlayerList().getPlayers()) {
            var data = SeismicWorldData.existing(player.level());
            var snapshot =
                    new Snapshot(
                            player.level().dimension().identifier(),
                            data == null ? 0 : data.value(),
                            automatic);
            if (snapshot.equals(SENT.put(player.getUUID(), snapshot))) continue;
            PacketWire.sendTo(
                    new SeismicSyncPayload(
                            snapshot.dimension(), snapshot.seismic(), snapshot.automatic()),
                    player);
        }
    }
}
