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

import com.hbm.platform.ServerEvents;
import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

public final class WindChunkClaims {
    private static final RegistryHandle<TicketType> TYPE =
            Registrar.registerTicketType(
                    "leafia:wind_scan",
                    () ->
                            new TicketType(
                                    0,
                                    TicketType.FLAG_LOADING
                                            | TicketType.FLAG_KEEP_DIMENSION_ACTIVE));
    private static final Map<ServerLevel, Long2ObjectOpenHashMap<Claim>> LEVELS =
            new IdentityHashMap<>();

    private WindChunkClaims() {}

    public static void register() {
        final Consumer<MinecraftServer> callback = WindChunkClaims::serverStopped;
        ServerEvents.STOPPING.add(callback);
        final Consumer<MinecraftServer> callback2 =
                server -> {
                    if (server.tickRateManager().runsNormally()) WindObstructionQuery.tick(server);
                };
        ServerEvents.TICK_POST.add(callback2);
    }

    private static final class Claim {
        final CompletableFuture<?> loading;
        int owners = 1;

        Claim(CompletableFuture<?> loading) {
            this.loading = loading;
        }

        void check() {
            if (!loading.isDone()) return;
            ChunkResult<?> result = (ChunkResult<?>) loading.join();
            if (!result.isSuccess())
                throw new IllegalStateException(
                        "Wind scan chunk load failed: " + result.getError());
        }
    }

    static void acquire(ServerLevel level, long key) {
        var claims = LEVELS.computeIfAbsent(level, ignored -> new Long2ObjectOpenHashMap<>());
        Claim claim = claims.get(key);
        if (claim == null) {
            var future =
                    level.getChunkSource()
                            .addTicketAndLoadWithRadius(TYPE.get(), ChunkPos.unpack(key), 0);
            claims.put(key, new Claim(future));
        } else claim.owners++;
    }

    static void check(ServerLevel level, long key) {
        LEVELS.get(level).get(key).check();
    }

    static void release(ServerLevel level, long key) {
        var claims = LEVELS.get(level);
        Claim claim = claims.get(key);
        if (--claim.owners != 0) return;
        claims.remove(key);
        level.getChunkSource().removeTicketWithRadius(TYPE.get(), ChunkPos.unpack(key), 0);
        if (claims.isEmpty()) LEVELS.remove(level);
    }

    static void serverStopped(MinecraftServer server) {
        WindObstructionQuery.stop(server);
        if (LEVELS.keySet().stream().anyMatch(level -> level.getServer() == server))
            throw new IllegalStateException("Unreleased wind scan chunk claims");
    }
}
