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
import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.PacketWire;
import com.leafia.packet.DfcEffectsPayload;
import com.leafia.sound.CursedSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class DfcCoreEffects {
    private DfcCoreEffects() {}

    private static void send(
            ServerLevel level,
            int kind,
            Vec3 position,
            int color,
            int amount,
            double a,
            double b,
            double c,
            double range,
            List<Vec3> points) {
        PacketWire.sendToAllAround(
                new DfcEffectsPayload(kind, position, color, amount, a, b, c, points),
                new TargetPoint(level, position.x, position.y, position.z, range));
    }

    public static void activate(ServerLevel level, BlockPos position, int color) {
        level.playSound(null, position, CursedSounds.STARTUP.get(), SoundSource.BLOCKS, 100, 1);
        send(
                level,
                DfcEffectsPayload.ACTIVATE,
                Vec3.atCenterOf(position),
                color,
                0,
                0,
                0,
                0,
                550,
                List.of());
    }

    public static void blast(ServerLevel level, BlockPos position, int color, int amount) {
        send(
                level,
                DfcEffectsPayload.BLAST,
                Vec3.atCenterOf(position),
                color,
                amount,
                0,
                0,
                0,
                200,
                List.of());
    }

    public static void shock(ServerLevel level, BlockPos position) {
        var random = level.getRandom();
        Vec3 center = Vec3.atCenterOf(position),
                current =
                        new DfcFrame(center)
                                .rotateY(random.nextDouble() * 360)
                                .rotateX(random.nextDouble() * 360)
                                .translate(0, 0, .5 + random.nextDouble())
                                .position();
        var points = new ArrayList<Vec3>();
        points.add(center);
        points.add(current);
        for (int i = 0; i < 25; i++) {
            Vec3 next =
                    DfcFrame.looking(current, center)
                            .translate(
                                    random.nextGaussian() * 2,
                                    random.nextGaussian() * 2,
                                    .5 + random.nextDouble())
                            .position();
            var hit = DfcAiming.segment(level, current, next, null, ClipContext.Fluid.NONE);
            if (hit.getType() != HitResult.Type.MISS) {
                next = hit.getLocation();
                points.add(next);
                level.explode(
                        null,
                        next.x,
                        next.y,
                        next.z,
                        random.nextFloat() * 5 + 2,
                        true,
                        Level.ExplosionInteraction.BLOCK);
                break;
            }
            points.add(next);
            current = next;
        }
        send(level, DfcEffectsPayload.SHOCK, center, 0, 0, 0, 0, 0, 512, points);
    }

    public static void shockSound(ServerLevel level, BlockPos position) {
        level.playSound(
                null,
                position,
                CursedSounds.SHOCK.get(),
                SoundSource.BLOCKS,
                6.66F,
                1 + (float) level.getRandom().nextGaussian() * .1F);
        send(
                level,
                DfcEffectsPayload.SHOCK_SHAKE,
                Vec3.atCenterOf(position),
                0,
                0,
                0,
                0,
                0,
                150,
                List.of());
    }

    public static void overload(ServerLevel level, BlockPos position) {
        send(
                level,
                DfcEffectsPayload.OVERLOAD,
                Vec3.atCenterOf(position),
                0,
                0,
                0,
                0,
                0,
                512,
                List.of());
    }

    public static void meltdown(ServerLevel level, BlockPos position) {
        send(
                level,
                DfcEffectsPayload.MELTDOWN,
                Vec3.atCenterOf(position),
                0,
                0,
                0,
                0,
                0,
                1024,
                List.of());
    }

    public static void extinguish(ServerLevel level, BlockPos position) {
        send(
                level,
                DfcEffectsPayload.EXTINGUISH,
                Vec3.atCenterOf(position),
                0,
                0,
                0,
                0,
                0,
                1024,
                List.of());
    }

    public static void finalPhase(ServerLevel level, BlockPos position, int color) {
        send(
                level,
                DfcEffectsPayload.FINAL_PHASE,
                Vec3.atCenterOf(position),
                color,
                250,
                0,
                0,
                0,
                400,
                List.of());
    }

    public static void pulserShake(ServerLevel level, BlockPos position) {
        send(
                level,
                DfcEffectsPayload.PULSER_SHAKE,
                Vec3.atCenterOf(position),
                0,
                0,
                0,
                0,
                0,
                250,
                List.of());
    }

    public static void collapseBurst(ServerLevel level, BlockPos position, int color) {
        level.playSound(
                null, position, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 100000, 1);
        level.playSound(
                null, position, CursedSounds.ACTUAL_EXPLOSION.get(), SoundSource.BLOCKS, 50, 1);
        blast(level, position, color, 250);
        send(
                level,
                DfcEffectsPayload.COLLAPSE,
                Vec3.atCenterOf(position),
                0,
                0,
                0,
                0,
                0,
                400,
                List.of());
    }

    public static void detonation(ServerLevel level, BlockPos position) {
        level.playSound(null, position, CursedSounds.EXPLODE.get(), SoundSource.BLOCKS, 100, 1);
        send(
                level,
                DfcEffectsPayload.DETONATION,
                Vec3.atCenterOf(position),
                0,
                0,
                0,
                0,
                0,
                300,
                List.of());
    }

    public static void folkvangr(ServerLevel level, Vec3 position, int radius, boolean antischrab) {
        level.playSound(
                null,
                position.x,
                position.y,
                position.z,
                CursedSounds.FOLKVANGR.get(),
                SoundSource.BLOCKS,
                radius,
                1);
        send(
                level,
                DfcEffectsPayload.FOLKVANGR,
                position,
                0,
                antischrab ? 1 : 0,
                radius,
                0,
                0,
                radius * 2.25,
                List.of());
    }

    public static void vacuum(
            ServerLevel level,
            Vec3 position,
            int duration,
            double start,
            double end,
            double force) {
        send(
                level,
                DfcEffectsPayload.VACUUM,
                position,
                0,
                duration,
                start,
                end,
                force,
                end + 120,
                List.of());
    }

    public static void nuke(ServerLevel level, BlockPos position, int radius, int count) {
        level.playSound(null, position, CursedSounds.DETONATE.get(), SoundSource.BLOCKS, 300, 1);
        int duration = count == 2 ? 20 : count == 3 ? 50 : count == 4 ? 80 : 60;
        int flash = count == 3 ? 200 : count == 4 ? 500 : 50;
        send(
                level,
                DfcEffectsPayload.NUKE,
                Vec3.atCenterOf(position),
                flash,
                duration,
                radius,
                0,
                0,
                radius * 5D,
                List.of());
    }

    public static void machineExplosion(ServerLevel level, BlockPos position, float volume) {
        level.playSound(
                null, position, CursedSounds.MACHINE_EXPLODE.get(), SoundSource.BLOCKS, volume, 1);
        BlastSmoke.cloud(
                level, position.getX() + .5, position.getY() + .5, position.getZ() + .5, 25);
    }

    public static void crucifix(ServerLevel level, BlockPos position, boolean failed) {
        level.playSound(
                null,
                position,
                failed ? CursedSounds.CRUCIFIX_FAIL.get() : CursedSounds.CRUCIFIX.get(),
                SoundSource.BLOCKS,
                20,
                1);
    }
}
