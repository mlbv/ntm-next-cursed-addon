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

package com.leafia.items.special;

import com.hbm.util.ChunkUtil;
import com.leafia.world.biome.CursedBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.JukeboxSong;

public final class DigammaJukebox {
    public static final ResourceKey<JukeboxSong> SONG =
            ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.parse("leafia:digamma"));

    private DigammaJukebox() {}

    public static int playbackData(ServerLevel level, int event, BlockPos position, int original) {
        if (event != 1010
                || ChunkUtil.chunkIfLoaded(level, position) == null
                || !level.getBiome(position).is(CursedBiomes.DIGAMMA_CRATER)) return original;
        var songs = level.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG);
        return songs.getId(songs.getOrThrow(SONG).value());
    }
}
