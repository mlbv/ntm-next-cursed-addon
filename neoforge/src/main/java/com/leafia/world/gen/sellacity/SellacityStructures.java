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

package com.leafia.world.gen.sellacity;

import com.leafia.world.biome.CursedBiomes;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jspecify.annotations.Nullable;

public final class SellacityStructures {
    private static final Set<String> FEATURES =
            Set.of(
                    "oil_bubble",
                    "meteorite",
                    "geyser",
                    "glyphid_hive",
                    "dud",
                    "locked_safe",
                    "lantern_behemoth",
                    "bosnia_mine",
                    "library_dungeon",
                    "barrel",
                    "arctic_vault",
                    "capsule",
                    "keyhole",
                    "geysir_nether");
    private static final Set<String> STRUCTURES = Set.of("antenna", "desert_atom", "spaceship");

    private SellacityStructures() {}

    public static boolean blockedBiome(Holder<Biome> biome) {
        return biome.is(CursedBiomes.BARRENS) || biome.is(CursedBiomes.RUINS);
    }

    public static boolean feature(@Nullable Identifier id) {
        return id != null && id.getNamespace().equals("hbm") && FEATURES.contains(id.getPath());
    }

    public static boolean structure(@Nullable Identifier id) {
        return id != null && id.getNamespace().equals("hbm") && STRUCTURES.contains(id.getPath());
    }

    public static boolean feature(WorldGenLevel level, PlacedFeature feature, BlockPos origin) {
        var id = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).getKey(feature);
        if (!feature(id)) return false;
        return blockedBiome(
                level.getBiome(
                        new BlockPos(
                                Math.floorDiv(origin.getX(), 16) * 16 + 8,
                                65,
                                Math.floorDiv(origin.getZ(), 16) * 16 + 8)));
    }
}
