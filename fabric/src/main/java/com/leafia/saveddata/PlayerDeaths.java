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

package com.leafia.saveddata;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class PlayerDeaths extends SavedData {
    private static final Codec<PlayerDeaths> CODEC =
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG)
                    .xmap(PlayerDeaths::new, deaths -> deaths.ticks);
    public static final SavedDataType<PlayerDeaths> TYPE =
            new SavedDataType<>(
                    Identifier.parse("leafia:player_deaths"), PlayerDeaths::new, CODEC, null);
    private final Map<UUID, Long> ticks;

    public PlayerDeaths() {
        this(Map.of());
    }

    private PlayerDeaths(Map<UUID, Long> ticks) {
        this.ticks = new HashMap<>(ticks);
    }

    public static PlayerDeaths get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public static void died(Player player) {
        var level = (ServerLevel) player.level();
        get(level).record(player.getUUID(), level.getGameTime());
    }

    public long lastDeath(UUID player) {
        return ticks.getOrDefault(player, 0L);
    }

    public void record(UUID player, long tick) {
        ticks.put(player, tick);
        setDirty();
    }
}
