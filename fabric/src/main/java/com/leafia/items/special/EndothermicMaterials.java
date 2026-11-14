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

import com.hbm.blocks.ModBlocks;
import com.hbm.config.FalloutConfigJSON.FalloutEntry;
import com.hbm.config.FalloutConfigJSON.WeightedState;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class EndothermicMaterials {
    public static final TagKey<Block> GROUND = tag("endothermic_ground"),
            LOGS_1 = tag("endothermic_logs_1"),
            LOGS_2 = tag("endothermic_logs_2"),
            PLANKS = tag("endothermic_planks"),
            FLOODABLE = tag("endothermic_floodable");

    private EndothermicMaterials() {}

    private static TagKey<Block> tag(String id) {
        return TagKey.create(Registries.BLOCK, Identifier.parse("leafia:" + id));
    }

    public static List<FalloutEntry> rules(ServerLevel level) {
        var blocks = level.registryAccess().lookupOrThrow(Registries.BLOCK);
        return List.of(
                rule(
                        HolderSet.direct(Blocks.GRASS_BLOCK.builtInRegistryHolder()),
                        ModBlocks.FROZEN_GRASS.get().defaultBlockState()),
                rule(blocks.getOrThrow(GROUND), ModBlocks.FROZEN_DIRT.get().defaultBlockState()),
                rule(blocks.getOrThrow(LOGS_1), ModBlocks.FROZEN_LOG.get().defaultBlockState()),
                rule(blocks.getOrThrow(LOGS_2), ModBlocks.FROZEN_LOG.get().defaultBlockState()),
                rule(blocks.getOrThrow(PLANKS), ModBlocks.FROZEN_PLANKS.get().defaultBlockState()));
    }

    private static FalloutEntry rule(HolderSet<Block> targets, BlockState output) {
        return new FalloutEntry(
                Optional.of(targets),
                Optional.empty(),
                true,
                true,
                List.of(new WeightedState(output, 1)),
                List.of(),
                1,
                0,
                45,
                .9,
                List.of());
    }
}
