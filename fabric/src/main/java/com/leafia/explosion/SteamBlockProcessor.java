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

package com.leafia.explosion;

import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.explosion.vanillant.interfaces.ExplosionBlockProcessor;
import com.leafia.inventory.fluid.CoriumReactions;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class SteamBlockProcessor implements ExplosionBlockProcessor {
    private final Long2ObjectOpenHashMap<BlockState> originals = new Long2ObjectOpenHashMap<>();
    private final ArrayList<ItemStack> drops = new ArrayList<>();
    private final LongArrayList dropOwners = new LongArrayList();
    private final LongArrayList dropPositions = new LongArrayList();
    private final BiConsumer<ItemStack, BlockPos> collectDrop = this::rememberDrop;
    private long owner;

    private void rememberDrop(ItemStack stack, BlockPos position) {
        drops.add(stack);
        dropOwners.add(owner);
        dropPositions.add(position.asLong());
    }

    @Override
    public void process(
            ComposableExplosion explosion,
            ServerLevel level,
            double x,
            double y,
            double z,
            Set<BlockPos> affected) {
        var iterator = affected.iterator();
        while (iterator.hasNext()) {
            var pos = iterator.next();
            var state = CoriumReactions.loaded(level, pos);
            if (state == null || state.isAir()) {
                iterator.remove();
                continue;
            }
            owner = pos.asLong();
            originals.put(owner, state);
            state.onExplosionHit(level, pos, explosion, collectDrop);
        }
        var fallingOwners = new LongOpenHashSet();
        for (var pos : affected) {
            var now = CoriumReactions.loaded(level, pos);
            if (now == null || !now.isAir()) continue;
            var state = originals.get(pos.asLong());
            if (level.getRandom().nextInt(5) != 0) continue;
            var below = CoriumReactions.loaded(level, pos.below());
            if (below == null
                    || !below.canBeReplaced()
                    || state.hasBlockEntity()
                    || state.getBlock() instanceof TntBlock
                    || !state.getBlock().dropFromExplosion(explosion)
                    || state.getRenderShape() != RenderShape.MODEL
                    || !state.is(BlockTags.BLOCKS_MOTION)
                    || state.canBeReplaced()
                    || !Block.isShapeFullBlock(state.getShape(level, pos))) continue;
            if (level.getRandom().nextInt(5) == 0) continue;
            var falling = FallingBlockEntity.fall(level, pos, state);
            falling.time = 1;
            if (level.getEntity(falling.getUUID()) == falling) fallingOwners.add(pos.asLong());
        }
        for (int i = 0; i < drops.size(); i++)
            if (!fallingOwners.contains(dropOwners.getLong(i)))
                Block.popResource(level, BlockPos.of(dropPositions.getLong(i)), drops.get(i));
        originals.clear();
        drops.clear();
        dropOwners.clear();
        dropPositions.clear();
    }
}
