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

package com.leafia.data;

import com.hbm.data.DataGroup;
import com.hbm.data.DataGroups;
import com.hbm.registration.Registrar;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class CursedExplosionData {
    public static final ResourceKey<Registry<DataGroup>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:explosion_config"));
    private static final List<DataGroups.Group> GROUPS = new ArrayList<>();
    private static final DataGroups.Group UNSTABLE =
            DataGroups.group(GROUPS, Identifier.parse("leafia:unstable"));
    public static final DataGroups.Param<Boolean> EMIT_NUKE_CLOUDS =
            UNSTABLE.bool("emit_nuke_clouds", true);
    private static final DataGroups.Group SOLINIUM =
            DataGroups.group(GROUPS, Identifier.parse("leafia:solinium"));
    public static final DataGroups.Param<Map<Block, Block>> SOLINIUM_TRANSMUTATIONS =
            SOLINIUM.add(
                    "transmutations",
                    Map.of(),
                    Codec.unboundedMap(
                            BuiltInRegistries.BLOCK.byNameCodec(),
                            BuiltInRegistries.BLOCK.byNameCodec()));
    private static final DataGroups.Group PEACE =
            DataGroups.group(GROUPS, Identifier.parse("leafia:peace_dimensions"));
    public static final DataGroups.Param<Boolean> PEACE_LIST =
            PEACE.bool("listed_dimensions_are_peaceful", true);
    public static final DataGroups.Param<List<Identifier>> PEACE_DIMENSIONS =
            PEACE.add("dimensions", List.of(), Identifier.CODEC.listOf());

    public static boolean allowsDestruction(Level level) {
        boolean listed = PEACE_DIMENSIONS.get().contains(level.dimension().identifier());
        return PEACE_LIST.get() ? !listed : listed;
    }

    private CursedExplosionData() {}

    public static void register() {
        Registrar.registerSyncedDataPackRegistry(REGISTRY, DataGroup.CODEC);
        DataGroups.addon(CursedExplosionData::applyDataPack);
    }

    public static List<DataGroups.Group> groups() {
        return List.copyOf(GROUPS);
    }

    public static void applyDataPack(RegistryAccess registries) {
        DataGroups.apply(registries, REGISTRY, GROUPS);
    }
}
