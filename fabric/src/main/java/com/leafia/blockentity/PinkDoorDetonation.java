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

package com.leafia.blockentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.ModEntities;
import com.hbm.entity.projectile.BoxcarEntity;
import com.hbm.entity.projectile.BulletBaseMK4Entity;
import com.hbm.entity.projectile.FallingNukeEntity;
import com.hbm.entity.projectile.RBMKDebrisEntity.DebrisType;
import com.hbm.entity.projectile.RBMKDebrisEntity;
import com.hbm.explosion.BlastDebris;
import com.hbm.items.weapon.sedna.factory.XFactoryCatapult;
import com.hbm.sound.ModSounds;
import com.hbm.util.ChunkUtil;
import com.hbm.util.Frame;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.effect.RainbowEntity;
import com.leafia.packet.PinkDoorEffectsPayload;
import com.leafia.sound.CursedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;

public final class PinkDoorDetonation {
    @Frame private static final ThreadLocal<Entity> IMPACT_DETONATOR = new ThreadLocal<>();

    private PinkDoorDetonation() {}

    public static void attributeImpact(@Nullable Entity owner, Runnable impact) {
        IMPACT_DETONATOR.set(owner);
        try {
            impact.run();
        } finally {
            IMPACT_DETONATOR.remove();
        }
    }

    public static @Nullable Entity takeImpactDetonator() {
        var owner = IMPACT_DETONATOR.get();
        IMPACT_DETONATOR.remove();
        return owner;
    }

    public static void detonate(ServerLevel level, BlockPos pos, @Nullable Entity detonator) {
        PinkDoorEffectsPayload.send(level, pos, false);
        level.explode(
                null,
                pos.getX() + .5,
                pos.getY() + .5,
                pos.getZ() + .5,
                15,
                Level.ExplosionInteraction.BLOCK);
        PinkDoorEffectsPayload.send(level, pos, true);
        level.playSound(null, pos, ModSounds.RBMK_EXPLOSION.get(), SoundSource.BLOCKS, 30, 1);
        debris(level, pos, DebrisType.BLANK, 15);
        debris(level, pos, DebrisType.GRAPHITE, 10);
        debris(level, pos, DebrisType.LID, 4);
        debris(level, pos, DebrisType.FUEL, 6);
        debris(level, pos, DebrisType.ROD, 9);
        BlastDebris.shower(
                level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 0, 1, 0, 35, .2);
        BlastDebris.shrapnel(level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 8);
        for (int i = 0; i < 30; i++) {
            var rainbow = new RainbowEntity(CursedEntities.ENTITY_RAINBOW.get(), level);
            rainbow.setPos(
                    pos.getX() + .5 - .16F,
                    pos.getY() + .5 + .25F * .85F - .10000000149011612D,
                    pos.getZ() + .5);
            rainbow.initialize();
            level.addFreshEntity(rainbow);
            level.playSound(
                    null,
                    pos.getX() + .5,
                    pos.getY() + .5,
                    pos.getZ() + .5,
                    CursedSounds.ZOMG_SHOOT.get(),
                    SoundSource.AMBIENT,
                    10,
                    .8F + level.getRandom().nextFloat() * .4F);
        }
        for (int i = 0; i < 25; i++) {
            int x = pos.getX() + level.getRandom().nextInt(201) - 100;
            int y = level.getRandom().nextInt(50) + 455;
            int z = pos.getZ() + level.getRandom().nextInt(201) - 100;
            if (ChunkUtil.chunkIfLoaded(level, new BlockPos(x, y, z)) == null) continue;
            var corium = new FallingBlockEntity(EntityTypes.FALLING_BLOCK, level);
            corium.blockState = ModBlocks.CORIUM.get().defaultBlockState();
            corium.blocksBuilding = true;
            corium.setPos(x, y, z);
            corium.xo = x;
            corium.yo = y;
            corium.zo = z;
            corium.setStartPos(corium.blockPosition());
            level.addFreshEntity(corium);
        }
        for (int i = 0; i < 19; i++) {
            if (i == 2 || i == 3) {
                var boxcar = new BoxcarEntity(ModEntities.BOXCAR.get(), level);
                boxcar.setPos(
                        pos.getX() + level.getRandom().nextGaussian() * 25,
                        350,
                        pos.getZ() + level.getRandom().nextGaussian() * 25);
                level.addFreshEntity(boxcar);
            } else {
                var target =
                        pos.offset(
                                Mth.floor((level.getRandom().nextDouble() * 2 - .5) * 20),
                                0,
                                Mth.floor((level.getRandom().nextDouble() * 2 - .5) * 20));
                var chunk = ChunkUtil.chunkIfLoaded(level, target);
                if (chunk == null) continue;
                var nuke =
                        new BulletBaseMK4Entity(level, XFactoryCatapult.nuke_high, 100, 0, 0, 90);
                nuke.setPos(
                        target.getX(),
                        chunk.getHeight(
                                        Heightmap.Types.MOTION_BLOCKING,
                                        target.getX(),
                                        target.getZ())
                                + 1
                                + 50
                                + i * 15,
                        target.getZ());
                nuke.setFlightDirection(0, -.15, 0);
                level.addFreshEntity(nuke);
            }
        }
        var nuke = new FallingNukeEntity(level, 0, 0, 174, 0, 50, 0, 0);
        if (detonator instanceof LivingEntity) nuke.setOwner(detonator);
        nuke.setPos(
                pos.getX(),
                level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) + 80,
                pos.getZ());
        level.addFreshEntity(nuke);
    }

    private static void debris(ServerLevel level, BlockPos pos, DebrisType type, int count) {
        for (int i = 0; i < count; i++) {
            var debris =
                    new RBMKDebrisEntity(
                            level, pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5, type);
            double x = level.getRandom().nextGaussian() * .5,
                    z = level.getRandom().nextGaussian() * .5;
            double y = .5 + level.getRandom().nextDouble() * 1.5;
            if (type == DebrisType.LID) {
                x *= .5;
                y += .5;
                z *= .5;
            }
            debris.setDeltaMovement(x, y, z);
            level.addFreshEntity(debris);
        }
    }
}
