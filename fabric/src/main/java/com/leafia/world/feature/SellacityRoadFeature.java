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

package com.leafia.world.feature;

import com.hbm.platform.BiomeInjection;
import com.hbm.registration.Registrar;
import com.hbm.world.BiomeTarget;
import com.leafia.world.biome.CursedBiomes;
import com.leafia.world.gen.sellacity.SellacityRoadHeight;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

public final class SellacityRoadFeature extends Feature<NoneFeatureConfiguration> {
    public static final SellacityRoadFeature INSTANCE = new SellacityRoadFeature();
    public static final MapCodec<SellacityRoadFeature> CODEC = MapCodec.unit(INSTANCE);
    public static final Identifier ID = Identifier.parse("leafia:sellacity_roads");
    public static final ResourceKey<PlacedFeature> PLACED =
            ResourceKey.create(Registries.PLACED_FEATURE, ID);
    private static final Identifier[] TEMPLATES = {
        Identifier.parse("leafia:roads/road_cross"),
        Identifier.parse("leafia:roads/road_t"),
        Identifier.parse("leafia:roads/road_curve"),
        Identifier.parse("leafia:roads/road_straight")
    };

    private SellacityRoadFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    public static void register() {
        Registrar.registerFeature(ID.toString(), INSTANCE);
        BiomeInjection.addFeaturesToBiome(
                BiomeTarget.tags(BiomeTags.IS_OVERWORLD),
                GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
                PLACED);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return roads(context.level(), context.random(), context.origin());
    }

    private static boolean roads(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int minX = origin.getX() & ~15,
                minZ = origin.getZ() & ~15,
                chunkX = minX >> 4,
                chunkZ = minZ >> 4,
                parents = 0;
        for (int dz = -1; dz <= 1; dz++)
            for (int dx = -1; dx <= 1; dx++)
                if (level.getBiome(new BlockPos(minX + dx * 16 + 8, 56, minZ + dz * 16 + 8))
                        .is(CursedBiomes.RUINS)) parents |= 1 << (dx + 1 + (dz + 1) * 3);
        if (parents == 0) return false;
        var server = level.getLevel();
        var map =
                ((com.leafia.world.gen.sellacity.SellacityWorldgenLevel) (server))
                        .leafia$sellacityRoads();
        var clip =
                new BoundingBox(minX, level.getMinY(), minZ, minX + 15, level.getMaxY(), minZ + 15);
        boolean placed = false;
        for (int z = Math.floorDiv(minZ, 7) * 7; z <= minZ + 15; z += 7)
            for (int x = Math.floorDiv(minX, 7) * 7; x <= minX + 15; x += 7) {
                var cell = map.cell(Math.floorDiv(x, 7), Math.floorDiv(z, 7));
                if (cell == null) continue;
                boolean admitted = false;
                for (int pz = Math.floorDiv(z, 16);
                        pz <= Math.floorDiv(z + 6, 16) && !admitted;
                        pz++)
                    for (int px = Math.floorDiv(x, 16);
                            px <= Math.floorDiv(x + 6, 16) && !admitted;
                            px++)
                        admitted =
                                (parents & (1 << (px - chunkX + 1 + (pz - chunkZ + 1) * 3))) != 0;
                if (!admitted) continue;
                var id = TEMPLATES[cell.kind()];
                var template =
                        server.getStructureManager()
                                .get(id)
                                .orElseThrow(
                                        () ->
                                                new IllegalStateException(
                                                        "Missing Sellacity road template " + id));
                if (template.getSize().getX() != 7
                        || template.getSize().getY() != 1
                        || template.getSize().getZ() != 7)
                    throw new IllegalStateException("Invalid Sellacity road extent " + id);
                var rotation =
                        switch (cell.turns()) {
                            case 0 -> Rotation.NONE;
                            case 1 -> Rotation.CLOCKWISE_90;
                            case 2 -> Rotation.CLOCKWISE_180;
                            case 3 -> Rotation.COUNTERCLOCKWISE_90;
                            default -> throw new IllegalArgumentException("Unknown road rotation");
                        };
                var settings =
                        new StructurePlaceSettings()
                                .setRotation(rotation)
                                .setRotationPivot(new BlockPos(3, 0, 3))
                                .setBoundingBox(clip)
                                .setIgnoreEntities(true)
                                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING)
                                .addProcessor(SellacityRoadHeight.INSTANCE);
                var at = new BlockPos(x, level.getMinY(), z);
                if (!template.placeInWorld(
                        level,
                        at,
                        at,
                        settings,
                        random,
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE))
                    throw new IllegalStateException(
                            "Sellacity road placement refused " + id + " at " + at);
                placed = true;
            }
        return placed;
    }
}
