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

package com.leafia.inventory.fluid;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.hbm.util.ContaminationUtil;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.generic.BaleoniteBlock;
import com.leafia.blocks.generic.CoriumOreBlock;
import com.leafia.explosion.SteamExplosion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class CoriumReactions {
    public static final TagKey<Block> ROCK =
            TagKey.create(Registries.BLOCK, Identifier.parse("leafia:corium_rock"));

    private CoriumReactions() {}

    public static @Nullable BlockState loaded(ServerLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return null;
        var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    public static boolean molten(BlockState state) {
        return state.is(ModBlocks.CORIUM.get()) || state.is(CursedBlocks.BALECORIUM_FLUID.get());
    }

    public static void contact(Level level, BlockPos pos, Block block) {
        if (level instanceof ServerLevel server) SteamExplosion.contact(server, pos, block);
    }

    public static void collide(BlockState state, Level level, Entity entity) {
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator()))
            return;
        entity.makeStuckInBlock(state, new Vec3(0.25, 0.05F, 0.25));
        if (level.isClientSide()) return;
        entity.igniteForSeconds(3);
        entity.hurt(level.damageSources().lava(), 3F);
        if (entity instanceof LivingEntity living)
            ContaminationUtil.contaminate(
                    living, HazardType.RADIATION, ContaminationType.CREATIVE, 500F);
    }

    public static void afterFlow(
            ServerLevel level,
            BlockPos pos,
            Block block,
            boolean bale,
            RandomSource random,
            RandomSource fireRandom) {
        if (bale) RadiationSystemNT.incrementRad(level, pos, 500);
        var current = loaded(level, pos);
        if (current == null || !current.is(block)) return;
        if (random.nextInt(10) == 0) {
            BlockState solid =
                    random.nextInt(3) <= (bale ? 1 : 0)
                            ? (random.nextInt(3) == 0
                                            ? (bale
                                                    ? CursedBlocks.ORE_CORIUM_ZETALITE.get()
                                                    : CursedBlocks.ORE_CORIUM_CHERNOBYLITE.get())
                                            : ModBlocks.BLOCK_CORIUM.get())
                                    .defaultBlockState()
                            : ModBlocks.BLOCK_CORIUM_COBBLE.get().defaultBlockState();
            level.setBlock(pos, solid, Block.UPDATE_ALL);
        }
        if (level.canSpreadFireAround(pos)) spreadFire(level, pos, bale, fireRandom);
    }

    public static boolean burnable(ServerLevel level, BlockPos pos) {
        var state = loaded(level, pos);
        return state != null && state.ignitedByLava();
    }

    public static boolean nearbyBurnable(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.VALUES)
            if (burnable(level, pos.relative(direction))) return true;
        return false;
    }

    public static boolean transmute(
            ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if ((!state.is(ROCK) && !(state.getBlock() instanceof InfestedBlock))
                || state.is(ModBlocks.BLOCK_CORIUM.get())
                || state.is(ModBlocks.BLOCK_CORIUM_COBBLE.get())
                || state.getBlock() instanceof CoriumOreBlock) return false;
        int draw = random.nextInt(3) + 1;
        int squared = draw * draw;
        int heat = squared <= 1 ? 2 : squared <= 4 ? 1 : 0;
        level.setBlock(
                pos,
                CursedBlocks.BALEONITE
                        .get()
                        .defaultBlockState()
                        .setValue(BaleoniteBlock.LEVEL, heat),
                Block.UPDATE_ALL);
        return true;
    }

    public static void spreadFire(
            ServerLevel level, BlockPos pos, boolean bale, RandomSource random) {
        var fire = (bale ? ModBlocks.BALEFIRE.get() : Blocks.FIRE).defaultBlockState();
        int height = random.nextInt(3);
        if (height > 0) {
            BlockPos cursor = pos;
            for (int step = 0; step < height; step++) {
                cursor = cursor.offset(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                var state = loaded(level, cursor);
                if (state == null) return;
                if (state.isAir()) {
                    if (nearbyBurnable(level, cursor)) {
                        level.setBlock(cursor, fire, Block.UPDATE_ALL);
                        return;
                    }
                } else {
                    if (bale && transmute(level, cursor, state, random)) return;
                    if (state.is(BlockTags.BLOCKS_MOTION)) return;
                }
            }
        } else
            for (int attempt = 0; attempt < 3; attempt++) {
                var cursor = pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                var state = loaded(level, cursor);
                var upper = loaded(level, cursor.above());
                if (state == null || upper == null) return;
                if (upper.isAir() && state.ignitedByLava())
                    level.setBlock(cursor.above(), fire, Block.UPDATE_ALL);
                else if (bale) transmute(level, cursor, state, random);
            }
    }
}
