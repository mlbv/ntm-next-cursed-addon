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

package com.leafia.blocks.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.SellafieldBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.pollution.PollutionType;
import com.hbm.util.ChunkUtil;
import com.hbm.world.gen.WorldgenHeight;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.redstone.NeighborUpdater;

public final class ChudDetonation {
    public static final int RANGE = 50;
    private static final int TOWERS = 15;
    private static final Direction[] SHAPE_ORDER = {
        Direction.WEST,
        Direction.EAST,
        Direction.NORTH,
        Direction.SOUTH,
        Direction.DOWN,
        Direction.UP
    };

    private ChudDetonation() {}

    public static void detonate(ServerLevel level, BlockPos center, RandomSource random) {
        level.playSound(
                null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 20F, 1F);
        var cores = rewrite(level, center, random).iterator();
        while (cores.hasNext()) lift(level, BlockPos.of(cores.nextLong()), random);
        for (int i = 0; i < TOWERS; i++) {
            int x = center.getX() + random.nextInt(RANGE * 2 + 1) - RANGE;
            tower(level, x, center.getZ() + random.nextInt(RANGE * 2 + 1) - RANGE, random);
        }
        pollute(level, center);
    }

    private static LongLinkedOpenHashSet rewrite(
            ServerLevel level, BlockPos center, RandomSource random) {
        LongLinkedOpenHashSet cores = new LongLinkedOpenHashSet();
        Map<Block, Boolean> masonry = new IdentityHashMap<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = Math.max(level.getMinY(), center.getY() - RANGE);
        int maxY = Math.min(level.getMaxY(), center.getY() + RANGE);
        int maxZ = center.getZ() + RANGE;
        for (int x = center.getX() - RANGE; x <= center.getX() + RANGE; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = center.getZ() - RANGE; z <= maxZ; z = (z | 15) + 1) {
                    LevelChunk chunk = MultiblockCoreBlock.readableChunk(level, x, z);
                    if (chunk == null) continue;
                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(y));
                    if (section.hasOnlyAir()) continue;
                    for (int zz = z, end = Math.min(z | 15, maxZ); zz <= end; zz++) {
                        BlockState state = section.getBlockState(x & 15, y & 15, zz & 15);
                        if (state.isAir()) continue;
                        cursor.set(x, y, zz);
                        BlockPos core = MultiblockSurface.coreOfAny(level, cursor, state);
                        if (core != null) cores.add(core.asLong());
                        Block block = state.getBlock();
                        BlockState next;
                        if (block == Blocks.GRASS_BLOCK) {
                            next =
                                    (random.nextInt(3) == 2
                                                    ? ModBlocks.DIRT_OILY
                                                    : ModBlocks.DIRT_DEAD)
                                            .get()
                                            .defaultBlockState();
                        } else if (block instanceof LeavesBlock) {
                            next = state.getFluidState().createLegacyBlock();
                        } else if (block instanceof TallGrassBlock) {
                            next = deadPlant(random.nextInt(5));
                        } else if (masonry.computeIfAbsent(block, ChudDetonation::masonry)) {
                            next = state.getFluidState().createLegacyBlock();
                        } else {
                            continue;
                        }
                        write(level, cursor.immutable(), next);
                    }
                }
            }
        }
        return cores;
    }

    private static boolean masonry(Block block) {
        String id = BuiltInRegistries.BLOCK.getKey(block).toString();
        return id.contains("brick") || id.contains("concrete");
    }

    private static BlockState deadPlant(int type) {
        return (switch (type) {
                    case 0 -> ModBlocks.PLANT_DEAD;
                    case 1 -> ModBlocks.PLANT_DEAD_GRASS;
                    case 2 -> ModBlocks.PLANT_DEAD_FLOWER;
                    case 3 -> ModBlocks.PLANT_DEAD_BIGFLOWER;
                    default -> ModBlocks.PLANT_DEAD_FERN;
                })
                .get()
                .defaultBlockState();
    }

    private static void lift(ServerLevel level, BlockPos core, RandomSource random) {
        if (MultiblockCoreBlock.readableChunk(level, core.getX(), core.getZ()) == null) return;
        BlockState state = level.getBlockState(core);
        MultiblockCoreBlock block = MultiblockSurface.foldedCore(state);
        if (block == null) return;
        int rise = random.nextInt(15) + 10;
        for (BlockPos member : MultiblockSurface.rigidStructureBlocks(level, core)) {
            if (member.getY() + rise > level.getMaxY()) return;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (MultiblockCoreBlock.readableChunk(
                                    level, member.getX() + dx, member.getZ() + dz)
                            == null) return;
                }
            }
        }
        level.getBlockEntity(core);
        level.removeBlock(core, false);
        block.placeAssembled(level, core.above(rise), state.getValue(MultiblockCoreBlock.FACING));
    }

    private static void tower(ServerLevel level, int x, int z, RandomSource random) {
        for (int xo = -2; xo <= 2; xo++) {
            for (int zo = -2; zo <= 2; zo++) {
                for (int yo = 0; yo <= 1; yo++) {
                    if ((zo == -2 || zo == 2) && (xo == -2 || xo == 2) && random.nextInt(3) != 0)
                        continue;
                    barrel(level, x + xo, surface(level, x + xo, z + zo), z + zo, 100, random);
                }
            }
        }
        int y = surface(level, x, z);
        int height = 15 + random.nextInt(10);
        for (int yo = 0; yo < height; yo++) {
            barrel(level, x, y + yo, z, 100, random);
            if (yo < height - 2) {
                barrel(level, x + 1, y + yo, z, 65, random);
                barrel(level, x - 1, y + yo, z, 65, random);
                barrel(level, x, y + yo, z + 1, 65, random);
                barrel(level, x, y + yo, z - 1, 65, random);
                barrel(level, x + 1, y + yo, z + 1, 20, random);
                barrel(level, x + 1, y + yo, z - 1, 20, random);
                barrel(level, x - 1, y + yo, z + 1, 20, random);
                barrel(level, x - 1, y + yo, z - 1, 20, random);
            }
        }
    }

    private static int surface(ServerLevel level, int x, int z) {
        LevelChunk chunk = MultiblockCoreBlock.readableChunk(level, x, z);
        return chunk == null
                ? level.getMinY() - 2 * RANGE
                : WorldgenHeight.lightBlocking(chunk, x, z);
    }

    private static void barrel(
            ServerLevel level, int x, int y, int z, int chance, RandomSource random) {
        if (chance < 100 && random.nextInt(100) > chance) return;
        BlockState state =
                random.nextBoolean()
                        ? ModBlocks.YELLOW_BARREL.get().defaultBlockState()
                        : ModBlocks.SELLAFIELD
                                .get()
                                .defaultBlockState()
                                .setValue(SellafieldBlock.LEVEL, random.nextInt(3) + 3);
        if (!level.isInsideBuildHeight(y) || MultiblockCoreBlock.readableChunk(level, x, z) == null)
            return;
        write(level, new BlockPos(x, y, z), state);
    }

    private static void pollute(ServerLevel level, BlockPos center) {
        int regionX = center.getX() >> 6, regionZ = center.getZ() >> 6;
        double sigma = 1.5;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                float amount =
                        (float) (10000 * Math.exp(-(dx * dx + dz * dz) / (2 * sigma * sigma)));
                PollutionHandler.add(
                        level,
                        new BlockPos((regionX + dx) << 6, center.getY(), (regionZ + dz) << 6),
                        PollutionType.SOOT,
                        amount);
            }
        }
    }

    private static void write(ServerLevel level, BlockPos pos, BlockState state) {
        BlockState old = level.getBlockState(pos);
        if (old.hasBlockEntity()) level.getBlockEntity(pos);
        if (!level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE)) return;
        ChunkUtil.dispatchRemovalHook(level, pos, old, state);
        for (Direction direction : NeighborUpdater.UPDATE_ORDER) {
            BlockPos neighbour = pos.relative(direction);
            if (MultiblockCoreBlock.readableChunk(level, neighbour.getX(), neighbour.getZ())
                    == null) continue;
            NeighborUpdater.executeUpdate(
                    level, level.getBlockState(neighbour), neighbour, old.getBlock(), null, false);
        }
        BlockState placed = level.getBlockState(pos);
        for (Direction direction : SHAPE_ORDER) {
            BlockPos neighbour = pos.relative(direction);
            if (MultiblockCoreBlock.readableChunk(level, neighbour.getX(), neighbour.getZ())
                    == null) continue;
            NeighborUpdater.executeShapeUpdate(
                    level,
                    direction.getOpposite(),
                    neighbour,
                    pos,
                    placed,
                    Block.UPDATE_CLIENTS,
                    Block.UPDATE_LIMIT - 1);
        }
    }
}
