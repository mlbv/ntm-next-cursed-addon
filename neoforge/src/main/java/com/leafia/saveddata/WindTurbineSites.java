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
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import java.util.stream.LongStream;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class WindTurbineSites extends SavedData {
    static final Codec<WindTurbineSites> CODEC =
            Codec.LONG
                    .listOf()
                    .xmap(
                            WindTurbineSites::new,
                            sites -> LongStream.of(sites.positions.toLongArray()).boxed().toList());
    static final SavedDataType<WindTurbineSites> TYPE =
            new SavedDataType<>(
                    Identifier.parse("leafia:wind_turbine_sites"),
                    WindTurbineSites::new,
                    CODEC,
                    null);
    private final LongOpenHashSet positions = new LongOpenHashSet();
    private final Long2IntOpenHashMap chunks = new Long2IntOpenHashMap();

    WindTurbineSites() {}

    private WindTurbineSites(List<Long> saved) {
        for (long value : saved) {
            if (!positions.add(value))
                throw new IllegalArgumentException("Duplicate wind turbine position " + value);
            chunks.addTo(chunk(value), 1);
        }
    }

    public static WindTurbineSites get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private static long chunk(long position) {
        return ChunkPos.pack(BlockPos.getX(position) >> 4, BlockPos.getZ(position) >> 4);
    }

    public static boolean near(ServerLevel level, BlockPos position) {
        var sites = level.getDataStorage().get(TYPE);
        return sites != null && sites.near(position);
    }

    private boolean near(BlockPos position) {
        int cx = position.getX() >> 4, cz = position.getZ() >> 4;
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                if (chunks.get(ChunkPos.pack(cx + dx, cz + dz)) > 0) return true;
        return false;
    }

    public void add(BlockPos position) {
        if (!positions.add(position.asLong())) return;
        chunks.addTo(chunk(position.asLong()), 1);
        setDirty();
    }

    public void remove(BlockPos position) {
        if (!positions.remove(position.asLong())) return;
        long key = chunk(position.asLong());
        int count = chunks.addTo(key, -1);
        if (count == 1) chunks.remove(key);
        setDirty();
    }
}
