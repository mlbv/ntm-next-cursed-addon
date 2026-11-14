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

package com.leafia.blocks.generic;

import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.PacketWire;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blocks.CursedBlocks;
import com.leafia.packet.MiningParticlesPayload;
import com.leafia.sound.CursedSounds;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class OilyCoalMining {
    public static final TagKey<Block> SPARK_BLOCKS =
            TagKey.create(Registries.BLOCK, Identifier.parse("leafia:mining_sparks"));

    private OilyCoalMining() {}

    public static void register() {
        MiningParticlesPayload.register();
    }

    public static boolean metalTool(ItemStack stack) {
        var tool = stack.get(DataComponents.TOOL);
        if (tool == null) return false;
        boolean digger = false;
        for (var rule : tool.rules()) {
            var tag = rule.blocks().unwrapKey().orElse(null);
            if (BlockTags.INCORRECT_FOR_WOODEN_TOOL.equals(tag)
                    && !rule.correctForDrops().orElse(true)) return false;
            if (BlockTags.MINEABLE_WITH_PICKAXE.equals(tag)
                    || BlockTags.MINEABLE_WITH_AXE.equals(tag)
                    || BlockTags.MINEABLE_WITH_SHOVEL.equals(tag)) digger = true;
        }
        return digger;
    }

    public static void progress(ServerLevel level, int breaker, BlockPos pos, int progress) {
        if (Math.floorMod(progress, 2) != 0
                || !(level.getEntity(breaker) instanceof Player player)
                || !metalTool(player.getMainHandItem())) return;
        var state = ChunkUtil.blockStateIfLoaded(level, pos);
        if (state == null || !state.is(SPARK_BLOCKS)) return;
        var random = level.getRandom();
        level.playSound(
                null,
                pos.getX() + .5,
                pos.getY() + .5,
                pos.getZ() + .5,
                CursedSounds.EXTERNAL_SBPICKORE.get(),
                SoundSource.BLOCKS,
                .4F + random.nextFloat() * .2F,
                1);
        if (!random.nextBoolean()) return;
        var eye = player.getEyePosition(0F);
        var hit =
                DfcAiming.segment(
                        level,
                        eye,
                        eye.add(player.getViewVector(0F).scale(20)),
                        null,
                        ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return;
        int sparks = random.nextInt(3) + 1;
        var smoke = new ArrayList<Vec3>(4);
        boolean lava = false;
        if (state.is(CursedBlocks.ORE_COAL_OIL.get()) && !state.getValue(OilyCoalBlock.BURNING)) {
            int draw = random.nextInt(4);
            for (int i = 0; i <= draw; i++)
                smoke.add(
                        hit.getLocation()
                                .add(
                                        random.nextDouble() * .2 - .1,
                                        random.nextDouble() * .2 - .1,
                                        random.nextDouble() * .2 - .1));
            lava = draw == 3;
            if (lava && random.nextInt(3) == 0) {
                level.playSound(
                        null,
                        pos,
                        SoundEvents.FIRECHARGE_USE,
                        SoundSource.BLOCKS,
                        .65F,
                        .9F + random.nextFloat() * .2F);
                level.setBlock(pos, state.setValue(OilyCoalBlock.BURNING, true), Block.UPDATE_ALL);
            }
        }
        var point = hit.getLocation();
        var face = hit.getDirection();
        PacketWire.sendToAllTracking(
                new MiningParticlesPayload(
                        level.dimension().identifier(),
                        point,
                        new Vec3(face.getStepX(), face.getStepY(), face.getStepZ()),
                        sparks,
                        smoke,
                        lava),
                new TargetPoint(level, point.x, point.y, point.z, 340));
    }
}
