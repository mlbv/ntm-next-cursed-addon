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

package com.leafia.entity.effect;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.FalloutConfigJSON.FalloutEntry;
import com.hbm.entity.effect.FalloutRainEntity;
import com.leafia.world.biome.CursedBiomes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class DigammaFalloutRain extends FalloutRainEntity {
    public DigammaFalloutRain(EntityType<? extends DigammaFalloutRain> type, Level level) {
        super(type, level);
    }

    @Override
    protected void stompColumn(
            ServerLevel server,
            LevelChunkSection[] sections,
            WorkerScratch scratch,
            int lx,
            int lz,
            int x,
            int z,
            double percent,
            int minY,
            int maxY) {
        var pos = scratch.pos;
        var updates = scratch.updates;
        var spawnFalling = scratch.spawnFalling;
        var random = scratch.random;
        percent *= 5;
        if (percent > 100) return;
        int solidDepth = 0;
        List<FalloutEntry> entries = falloutTable;
        for (int y = maxY; y >= minY; y--) {
            if (solidDepth >= 3) return;
            BlockState state = readSection(server, sections, lx, y, lz);
            if (state.isAir() || state.is(ModBlocks.FALLOUT.get())) continue;
            BlockState above = null;
            int upY = y + 1;
            if (solidDepth == 0 && upY <= maxY) above = readSection(server, sections, lx, upY, lz);
            if (percent < 65 && (random.nextInt(3) == 0 || isFlammable(state)) && upY <= maxY) {
                if (above == null) above = readSection(server, sections, lx, upY, lz);
                if (above.isAir() && random.nextInt(5) == 0)
                    updates.put(
                            BlockPos.asLong(x, upY, z),
                            ModBlocks.FIRE_DIGAMMA.get().defaultBlockState());
            }
            boolean transformed = false;
            if (state.isSolidRender())
                for (FalloutEntry entry : entries) {
                    BlockState result =
                            entry.eval(server, pos.set(x, y, z), state, percent, random);
                    if (result != null) {
                        updates.put(BlockPos.asLong(x, y, z), result);
                        if (entry.restrictDepth()) solidDepth++;
                        transformed = true;
                        break;
                    }
                }
            if (!transformed
                    && solidVisibleCube(state, pos.set(x, y, z))
                    && random.nextInt(80) + 20 >= Math.pow(percent / 100, 4) * 100) {
                if (y > minY) {
                    updates.put(
                            BlockPos.asLong(x, y, z),
                            ModBlocks.ASH_DIGAMMA.get().defaultBlockState());
                    solidDepth++;
                }
                transformed = true;
            }
            if (!transformed
                    && percent < 65
                    && y > minY
                    && readSection(server, sections, lx, y - 1, lz).isAir()) {
                float hardness = state.getDestroySpeed(EmptyBlockGetter.INSTANCE, pos.set(x, y, z));
                if (hardness >= 0 && hardness <= 6) {
                    for (int i = 0; i <= solidDepth; i++) {
                        int yy = y + i;
                        if (yy > maxY) break;
                        BlockState falling = readSection(server, sections, lx, yy, lz);
                        if (falling.isAir()) continue;
                        float value =
                                falling.getDestroySpeed(
                                        EmptyBlockGetter.INSTANCE, pos.set(x, yy, z));
                        if (value >= 0 && value <= 6)
                            spawnFalling.putIfAbsent(BlockPos.asLong(x, yy, z), falling);
                    }
                }
            }
            if (!transformed && state.isSolidRender() && !state.isSignalSource()) solidDepth++;
        }
    }

    private static boolean solidVisibleCube(BlockState state, BlockPos pos) {
        return Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, pos))
                && state.isSolid()
                && !state.canBeReplaced()
                && state.getRenderShape() == RenderShape.MODEL;
    }

    @Override
    protected ResourceKey<Biome> getCraterBiomeKey(int chunkX, int chunkZ, int scale) {
        return CursedBiomes.DIGAMMA_CRATER;
    }

    @Override
    protected void applyCraterBiome(ServerLevel server, int chunkX, int chunkZ, int scale) {
        var chunk = server.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null)
            throw new IllegalStateException(
                    "Admitted fallout chunk disappeared at " + chunkX + "," + chunkZ);
        var biome =
                server.registryAccess()
                        .lookupOrThrow(Registries.BIOME)
                        .getOrThrow(CursedBiomes.DIGAMMA_CRATER);
        boolean[] changed = {false};
        chunk.fillBiomesFromNoise(
                (qx, qy, qz, sampler) -> {
                    var previous = chunk.getNoiseBiome(qx, qy, qz);
                    double distance =
                            Math.hypot(
                                    QuartPos.toBlock(qx) + 2 - getX(),
                                    QuartPos.toBlock(qz) + 2 - getZ());
                    if (distance > scale || previous.is(CursedBiomes.DIGAMMA_CRATER))
                        return previous;
                    changed[0] = true;
                    return biome;
                },
                server.getChunkSource().randomState().sampler());
        if (changed[0]) {
            chunk.markUnsaved();
            server.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
        }
    }
}
