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
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.special.EndothermicMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class EndothermicFalloutRain extends FalloutRainEntity {
    private int floodHeight = Integer.MIN_VALUE;

    public EndothermicFalloutRain(EntityType<? extends EndothermicFalloutRain> type, Level level) {
        super(type, level);
    }

    void floodHeight(int height) {
        floodHeight = height;
    }

    @Override
    protected @Nullable ResourceKey<Biome> getCraterBiomeKey(int chunkX, int chunkZ, int scale) {
        return null;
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
        int solidDepth = 0;
        for (int y = maxY; y >= minY; y--) {
            if (solidDepth >= 3) return;
            BlockState state = readSection(server, sections, lx, y, lz);
            if (state.isAir() || state.is(ModBlocks.FALLOUT.get())) continue;
            for (int floodY = y + 1; floodY < floodHeight && floodY <= server.getMaxY(); floodY++) {
                BlockState existing = readSection(server, sections, lx, floodY, lz);
                if (existing.isAir() || existing.is(EndothermicMaterials.FLOODABLE))
                    updates.put(
                            BlockPos.asLong(x, floodY, z),
                            CursedBlocks.OXYGEN_FLUID.get().defaultBlockState());
            }
            boolean transformed = false;
            if (state.isSolidRender())
                for (FalloutEntry entry : falloutTable) {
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
                    && percent < 65
                    && y > minY
                    && readSection(server, sections, lx, y - 1, lz).isAir()) {
                float hardness = state.getDestroySpeed(EmptyBlockGetter.INSTANCE, pos.set(x, y, z));
                if (hardness >= 0 && hardness <= 6)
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
            if (!transformed && state.isSolidRender() && !state.isSignalSource()) solidDepth++;
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        floodHeight = input.getIntOr("flood_height", Integer.MIN_VALUE);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("flood_height", floodHeight);
    }
}
