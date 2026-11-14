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

package com.leafia.client.render;

import com.leafia.entity.effect.LeafiaTorexEntity;
import com.leafia.sound.CursedSounds;
import dev.engine_room.flywheel.api.lod.LodSurface;
import dev.engine_room.flywheel.api.lod.LodTerrain;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class LeafiaTorexClient {
    private static final int LOD_RADIUS = 244;

    private LeafiaTorexClient() {}

    public static int surface(LeafiaTorexEntity entity, int x, int z) {
        if (entity.lodSurface == null)
            entity.lodSurface =
                    LodTerrain.surface(
                            Heightmap.Types.MOTION_BLOCKING,
                            Mth.floor(entity.getX()) - LOD_RADIUS,
                            Mth.floor(entity.getZ()) - LOD_RADIUS,
                            2 * LOD_RADIUS + 1);
        LodSurface surface = (LodSurface) entity.lodSurface.getNow(null);
        int height = surface == null ? LodSurface.UNKNOWN : surface.top(x, z);
        return height == LodSurface.UNKNOWN ? (int) entity.getY() : height;
    }

    public static void tick(LeafiaTorexEntity entity) {
        var player = Minecraft.getInstance().player;
        if (player == null || entity.age() > 300) return;
        float amplitude = (float) entity.getScaleVal() * 100;
        double distance = player.distanceTo(entity),
                shock =
                        distance
                                - entity.age() * 1.5 * LeafiaTorexEntity.animationSpeedShk
                                + entity.getScaleVal()
                                        * 15
                                        * 6
                                        * LeafiaTorexEntity.animationSpeedShk;
        if (shock > 10) return;
        if (!entity.reachedPlayer && entity.soundEnabled()) {
            entity.reachedPlayer = true;
            if (amplitude > 48) {
                var sound = CursedSounds.NUKE;
                if (amplitude > 128) {
                    if (distance <= 100 + Math.pow(amplitude, .95)) sound = CursedSounds.NEAR;
                    else if (distance > 300 + amplitude + Math.pow(amplitude, .8) * 2)
                        sound = CursedSounds.FAR;
                } else sound = CursedSounds.SMALL;
                entity.level()
                        .playLocalSound(
                                entity.getX(),
                                entity.getY(),
                                entity.getZ(),
                                sound.get(),
                                SoundSource.AMBIENT,
                                amplitude * 15,
                                .8F + entity.level().getRandom().nextFloat() * .2F,
                                false);
                DfcCameraEffects.torex(
                        Vec3.atCenterOf(BlockPos.containing(entity.position())), amplitude);
            } else
                entity.level()
                        .playLocalSound(
                                entity.getX(),
                                entity.getY(),
                                entity.getZ(),
                                CursedSounds.MUKE.get(),
                                SoundSource.BLOCKS,
                                15,
                                1,
                                false);
            Vec3 delta = player.getEyePosition().subtract(entity.position());
            double length = delta.length();
            if (length > 0) {
                float force =
                        (float)
                                        Math.pow(
                                                Math.pow(
                                                                Math.max(amplitude - length * .5, 0)
                                                                        / amplitude,
                                                                2)
                                                        * amplitude,
                                                .9)
                                / 4F;
                player.setDeltaMovement(player.getDeltaMovement().add(delta.scale(force / length)));
            }
        }
        if (shock < 0 || entity.didShake) return;
        entity.didShake = true;
        int duration =
                (int) (amplitude * Math.min(1, amplitude * amplitude / (distance * distance)));
        entity.level()
                .playLocalSound(
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        SoundEvents.LIGHTNING_BOLT_THUNDER,
                        SoundSource.AMBIENT,
                        amplitude * 10,
                        .8F + entity.level().getRandom().nextFloat() * .2F,
                        false);
        player.hurtTime = duration << 1;
        player.hurtDuration = duration;
        player.animateHurt(0);
    }
}
