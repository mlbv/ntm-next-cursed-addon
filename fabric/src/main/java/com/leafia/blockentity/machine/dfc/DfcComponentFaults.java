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

package com.leafia.blockentity.machine.dfc;

import com.hbm.explosion.BlastSmoke;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.effect.AbsorberShrapnelEntity;
import com.leafia.sound.CursedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class DfcComponentFaults {
    private DfcComponentFaults() {}

    public static void absorber(ServerLevel level, BlockPos position, BlockPos target) {
        level.removeBlock(position, false);
        for (int i = 0; i < 3; i++)
            spawn(level, position, target, AbsorberShrapnelEntity.Kind.BEAM);
        for (int i = 0; i < 2; i++)
            spawn(level, position, target, AbsorberShrapnelEntity.Kind.CORNER);
        spawn(level, position, target, AbsorberShrapnelEntity.Kind.CABLE);
        spawn(level, position, target, AbsorberShrapnelEntity.Kind.CORE);
        spawn(level, position, target, AbsorberShrapnelEntity.Kind.FRONT);
        BlastSmoke.flameRing(
                level, position.getX() + .5, position.getY(), position.getZ() + .5, 12, 3);
        level.playSound(
                null, position, CursedSounds.MACHINE_EXPLODE.get(), SoundSource.BLOCKS, 10, 1);
        level.explode(
                null,
                position.getX() + .5,
                position.getY() + .5,
                position.getZ() + .5,
                2,
                true,
                Level.ExplosionInteraction.BLOCK);
    }

    private static void spawn(
            ServerLevel level,
            BlockPos position,
            BlockPos target,
            AbsorberShrapnelEntity.Kind kind) {
        var random = level.getRandom();
        Vec3 center = Vec3.atCenterOf(position);
        DfcFrame frame =
                DfcFrame.looking(
                        center,
                        center.add(
                                Vec3.atLowerCornerOf(
                                        DfcAiming.front(position, target).getUnitVec3i())));
        var entity =
                new AbsorberShrapnelEntity(
                        CursedEntities.ENTITY_DFC_ABSORBER_SHRAPNEL.get(), level);
        entity.setPos(center);
        entity.kind(kind);
        double forward = .35, spread = .15;
        switch (kind) {
            case CABLE -> {
                frame = frame.rotateX(90).rotateY(random.nextInt(4) * 90);
                spread = .2;
            }
            case CORE -> {
                entity.setDeltaMovement(
                        random.nextGaussian() * .05,
                        random.nextGaussian() * .05,
                        random.nextGaussian() * .05);
                level.addFreshEntity(entity);
                return;
            }
            case CORNER ->
                    frame =
                            frame.rotateX(random.nextInt(4) * 90 - 45)
                                    .rotateY(random.nextInt(2) * 90 - 45);
            case FRONT -> spread = .2;
            case BEAM -> {
                int value = random.nextInt(12);
                if (value < 8)
                    frame =
                            frame.rotateY(Math.floorDiv(value, 2) * 90)
                                    .rotateX(Math.floorMod(value, 2) * 90 - 45);
                else frame = frame.rotateY((value - 8) * 90 - 45);
            }
        }
        Vec3 velocity =
                frame.front()
                        .scale((random.nextDouble() + 1) / 2 * forward)
                        .add(frame.up().scale(random.nextGaussian() * spread))
                        .add(frame.right().scale(random.nextGaussian() * spread));
        entity.setPos(frame.position().add(frame.front().scale(1 / 3D)));
        entity.setDeltaMovement(velocity);
        level.addFreshEntity(entity);
    }
}
