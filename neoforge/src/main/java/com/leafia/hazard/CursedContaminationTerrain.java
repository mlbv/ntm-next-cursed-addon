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

package com.leafia.hazard;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.VersatileConfig;
import com.leafia.blocks.CursedBlocks;
import com.leafia.data.CursedExplosionData;
import com.leafia.items.special.EndothermicMaterials;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class CursedContaminationTerrain {
    private static final Random RANDOM = new Random();
    private static final Set<Block> CLEAN =
            Set.of(
                    ModBlocks.TILE_LAB.get(),
                    ModBlocks.TILE_LAB_CRACKED.get(),
                    ModBlocks.DECO_RBMK.get(),
                    ModBlocks.DECO_RBMK_SMOOTH.get(),
                    CursedBlocks.DECO_RBMK_PANEL.get(),
                    CursedBlocks.DECO_RBMK_SMOOTH_PANEL.get());
    private static final Set<Block> DOORS =
            Set.of(
                    Blocks.OAK_DOOR,
                    Blocks.SPRUCE_DOOR,
                    Blocks.BIRCH_DOOR,
                    Blocks.JUNGLE_DOOR,
                    Blocks.ACACIA_DOOR,
                    Blocks.DARK_OAK_DOOR,
                    Blocks.IRON_DOOR);
    private static final Set<Block> BARK =
            Set.of(
                    Blocks.OAK_WOOD,
                    Blocks.SPRUCE_WOOD,
                    Blocks.BIRCH_WOOD,
                    Blocks.JUNGLE_WOOD,
                    Blocks.ACACIA_WOOD,
                    Blocks.DARK_OAK_WOOD);
    private static final Set<Block> WOOD =
            Set.of(
                    Blocks.OAK_PLANKS,
                    Blocks.SPRUCE_PLANKS,
                    Blocks.BIRCH_PLANKS,
                    Blocks.JUNGLE_PLANKS,
                    Blocks.ACACIA_PLANKS,
                    Blocks.DARK_OAK_PLANKS,
                    Blocks.OAK_SLAB,
                    Blocks.SPRUCE_SLAB,
                    Blocks.BIRCH_SLAB,
                    Blocks.JUNGLE_SLAB,
                    Blocks.ACACIA_SLAB,
                    Blocks.DARK_OAK_SLAB,
                    Blocks.BOOKSHELF,
                    Blocks.CRAFTING_TABLE,
                    Blocks.JUKEBOX,
                    Blocks.NOTE_BLOCK);
    private static final Set<Identifier> NATIVE_WOOD =
            Set.of(
                    Identifier.parse("hbm:frozen_log"),
                    Identifier.parse("hbm:frozen_planks"),
                    Identifier.parse("hbm:pink_planks"),
                    Identifier.parse("hbm:pink_slab"));

    private CursedContaminationTerrain() {}

    public static boolean isClean(Block block) {
        return CLEAN.contains(block);
    }

    public static void waste(ServerLevel level, BlockPos centre, int radius) {
        if (!CursedExplosionData.allowsDestruction(level)) return;
        int half = radius * radius / 2;
        int band = half / 5;
        if (band == 0) return;
        var cursor = new BlockPos.MutableBlockPos();
        for (int x = -radius; x < radius; x++) {
            int xx = x * x;
            for (int y = -radius; y < radius; y++) {
                int xy = xx + y * y;
                for (int z = -radius; z < radius; z++) {
                    if (xy + z * z < half + level.getRandom().nextInt(band)) {
                        cursor.set(centre.getX() + x, centre.getY() + y, centre.getZ() + z);
                        var state = level.getBlockState(cursor);
                        if (state.isAir()) continue;
                        var result = convert(state, RANDOM);
                        if (result != null)
                            level.setBlock(
                                    cursor,
                                    result,
                                    result.isAir() ? Block.UPDATE_CLIENTS : Block.UPDATE_ALL);
                    }
                }
            }
        }
    }

    static @Nullable BlockState convert(BlockState state, Random random) {
        var block = state.getBlock();
        if (DOORS.contains(block)) return Blocks.AIR.defaultBlockState();
        if (block == Blocks.GRASS_BLOCK) return ModBlocks.WASTE_EARTH.get().defaultBlockState();
        if (block == Blocks.MYCELIUM) return ModBlocks.WASTE_MYCELIUM.get().defaultBlockState();
        if (block == Blocks.SAND || block == Blocks.RED_SAND)
            return random.nextInt(20) == 1
                    ? (block == Blocks.SAND
                                    ? ModBlocks.WASTE_TRINITITE
                                    : ModBlocks.WASTE_TRINITITE_RED)
                            .get()
                            .defaultBlockState()
                    : null;
        if (block == Blocks.CLAY) return Blocks.TERRACOTTA.defaultBlockState();
        if (block == Blocks.MOSSY_COBBLESTONE) return Blocks.COAL_ORE.defaultBlockState();
        if (block == Blocks.COAL_ORE) {
            int roll = random.nextInt(10);
            if (roll >= 1 && roll <= 3) return Blocks.DIAMOND_ORE.defaultBlockState();
            return roll == 9 ? Blocks.EMERALD_ORE.defaultBlockState() : null;
        }
        if (state.is(EndothermicMaterials.LOGS_1)
                || state.is(EndothermicMaterials.LOGS_2)
                || block == ModBlocks.PINK_LOG.get()) {
            var axis =
                    BARK.contains(block)
                            ? Direction.Axis.Y
                            : state.getValue(RotatedPillarBlock.AXIS);
            return ModBlocks.WASTE_LOG
                    .get()
                    .defaultBlockState()
                    .setValue(RotatedPillarBlock.AXIS, axis);
        }
        if (block == Blocks.MUSHROOM_STEM)
            return ModBlocks.WASTE_LOG
                    .get()
                    .defaultBlockState()
                    .setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        if (block == Blocks.BROWN_MUSHROOM_BLOCK || block == Blocks.RED_MUSHROOM_BLOCK)
            return Blocks.AIR.defaultBlockState();
        if ((WOOD.contains(block) || NATIVE_WOOD.contains(BuiltInRegistries.BLOCK.getKey(block)))
                && state.isSolidRender()) return ModBlocks.WASTE_PLANKS.get().defaultBlockState();
        if (block == ModBlocks.ORE_URANIUM.get())
            return (random.nextInt(VersatileConfig.getSchrabOreChance()) == 1
                            ? ModBlocks.ORE_SCHRABIDIUM
                            : ModBlocks.ORE_URANIUM_SCORCHED)
                    .get()
                    .defaultBlockState();
        if (block == ModBlocks.ORE_NETHER_URANIUM.get())
            return (random.nextInt(VersatileConfig.getSchrabOreChance()) == 1
                            ? ModBlocks.ORE_NETHER_SCHRABIDIUM
                            : ModBlocks.ORE_NETHER_URANIUM_SCORCHED)
                    .get()
                    .defaultBlockState();
        if (block == ModBlocks.ORE_GNEISS_URANIUM.get())
            return (random.nextInt(VersatileConfig.getSchrabOreChance()) == 1
                            ? ModBlocks.ORE_GNEISS_SCHRABIDIUM
                            : ModBlocks.ORE_GNEISS_URANIUM_SCORCHED)
                    .get()
                    .defaultBlockState();
        return null;
    }
}
