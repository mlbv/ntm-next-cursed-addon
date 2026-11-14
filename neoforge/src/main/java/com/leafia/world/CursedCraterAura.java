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

package com.leafia.world;

import com.hbm.packet.PacketWire;
import com.hbm.platform.PlayerLevelChange;
import com.hbm.platform.ServerEvents;
import com.hbm.world.biome.NtmBiomes;
import com.leafia.packet.CraterAuraPayload;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class CursedCraterAura {
    private CursedCraterAura() {}

    public static void register() {
        CraterAuraPayload.register();
        final Consumer<ServerPlayer> callback = CursedCraterAura::reset;
        ServerEvents.JOIN.add(callback);
        final Consumer<ServerPlayer> callback2 = CursedCraterAura::reset;
        ServerEvents.RESPAWN.add(callback2);
        final PlayerLevelChange callback3 = (player, origin, destination) -> reset(player);
        ServerEvents.LEVEL_CHANGE.add(callback3);
        final Consumer<MinecraftServer> callback4 =
                server -> {
                    for (var player : server.getPlayerList().getPlayers()) publish(player);
                };
        ServerEvents.TICK_POST.add(callback4);
    }

    private static void reset(ServerPlayer player) {
        ((com.leafia.world.CursedCraterAuraPlayer) (player)).aura$reset();
    }

    public static boolean eligible(ServerPlayer player) {
        var level = player.level();
        var pos = player.blockPosition();
        var column = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (column == null) return false;
        if (CursedCraterExposure.underground(player, column))
            return ((com.leafia.world.CursedCraterAuraLevel) (level)).aura$generatedCrater(pos);
        for (int x = (pos.getX() - 2) >> 4; x <= ((pos.getX() + 2) >> 4); x++)
            for (int z = (pos.getZ() - 2) >> 4; z <= ((pos.getZ() + 2) >> 4); z++)
                if (level.getChunkSource().getChunkNow(x, z) == null) return false;
        var biome = level.getBiome(pos);
        return biome.is(NtmBiomes.CRATER) || biome.is(NtmBiomes.CRATER_INNER);
    }

    public static void publish(ServerPlayer player) {
        var state = (CursedCraterAuraPlayer) ((java.lang.Object) (player));
        if (!state.aura$clientReady()) return;
        var dimension = player.level().dimension().identifier();
        boolean allowed = eligible(player);
        if (dimension.equals(state.aura$dimension()) && allowed == state.aura$allowed()) return;
        state.aura$published(dimension, allowed);
        PacketWire.sendTo(new CraterAuraPayload(dimension, allowed), player);
    }
}
