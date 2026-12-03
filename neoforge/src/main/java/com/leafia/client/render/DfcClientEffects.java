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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcFrame;
import com.leafia.client.CursedClientLevel;
import com.leafia.client.DfcCloudEffects;
import com.leafia.client.particle.DfcMeshParticle;
import com.leafia.client.particle.DfcQuadParticle;
import com.leafia.client.sound.DfcHazardAudio;
import com.leafia.client.sound.DfcLoopAudio;
import com.leafia.entity.effect.FolkvangrCloud;
import com.leafia.packet.DfcEffectsPayload;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class DfcClientEffects {
    public static final class Vacuum {
        public final Vec3 position;
        public final double start, end, force;
        int ticks;

        Vacuum(DfcEffectsPayload p) {
            this(p.position, p.amount, p.first, p.second, p.third);
        }

        Vacuum(Vec3 position, int ticks, double start, double end, double force) {
            this.position = position;
            this.ticks = ticks;
            this.start = start;
            this.end = end;
            this.force = force;
        }
    }

    public static final class LevelState {
        long lastTick = Long.MIN_VALUE;
        final HeldCore texture = new HeldCore(), camera = new HeldCore();
        float randomU, randomV;
    }

    private static final List<Vacuum> VACUUMS = new ArrayList<>();
    private static int flashTicks;

    private DfcClientEffects() {}

    public static void flash(int ticks) {
        var client = Minecraft.getInstance();
        if (client.isSameThread()) flashTicks = ticks;
        else client.execute(() -> flashTicks = ticks);
    }

    public static void clear() {
        VACUUMS.clear();
        flashTicks = 0;
        DfcCameraEffects.clear();
        DfcPostEffects.close();
        DfcTextureGlitch.close();
    }

    static LevelState state(ClientLevel level) {
        return CursedClientLevel.of(level).leafia$dfc();
    }

    public static void accept(DfcEffectsPayload p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        var block = level.getBlockEntity(BlockPos.containing(p.position));
        DfcChamberBlockEntity core = block instanceof DfcChamberBlockEntity value ? value : null;
        switch (p.kind) {
            case DfcEffectsPayload.ACTIVATE -> {
                add(DfcMeshParticle.flash(level, p.position));
                DfcCameraEffects.activate(p.position);
            }
            case DfcEffectsPayload.BLAST -> {
                for (int i = 0; i < p.amount; i++)
                    add(DfcMeshParticle.blast(level, p.position, p.color));
            }
            case DfcEffectsPayload.SHOCK -> add(DfcMeshParticle.shock(level, p.position, p.points));
            case DfcEffectsPayload.OVERLOAD -> {
                if (core != null) DfcHazardAudio.play(core, 2);
            }
            case DfcEffectsPayload.MELTDOWN -> {
                if (core != null) DfcHazardAudio.play(core, 0);
            }
            case DfcEffectsPayload.EXTINGUISH -> {
                if (core != null) DfcHazardAudio.play(core, 1);
            }
            case DfcEffectsPayload.FINAL_PHASE -> {
                if (core != null) DfcHazardAudio.play(core, 3);
                for (int i = 0; i < p.amount; i++)
                    add(DfcMeshParticle.blast(level, p.position, p.color));
                DfcCameraEffects.finalPhase(p.position);
            }
            case DfcEffectsPayload.PULSER_SHAKE -> DfcCameraEffects.pulser(p.position);
            case DfcEffectsPayload.DETONATION -> DfcCameraEffects.detonation(p.position);
            case DfcEffectsPayload.FOLKVANGR ->
                    DfcCameraEffects.folkvangr(p.position, p.first, p.amount != 0);
            case DfcEffectsPayload.VACUUM -> VACUUMS.add(new Vacuum(p));
            case DfcEffectsPayload.SHOCK_SHAKE -> DfcCameraEffects.shock(p.position);
            case DfcEffectsPayload.COLLAPSE -> DfcCameraEffects.collapse(p.position);
            case DfcEffectsPayload.NUKE ->
                    add(DfcMeshParticle.nuke(level, p.position, (int) p.first, p.amount, p.color));
            case DfcEffectsPayload.CRUCIFIX ->
                    throw new IllegalArgumentException(
                            "Crucifix effects use the server sound event");
            default -> throw new IllegalArgumentException("Unknown DFC effect");
        }
    }

    private static void add(Particle particle) {
        Minecraft.getInstance().particleEngine.add(particle);
    }

    public static void flashParticle(
            ClientLevel level, Vec3 position, float scale, int ticksIn, int ticksOut) {
        add(DfcMeshParticle.flash(level, position, scale, ticksIn, ticksOut));
    }

    public static void coreTick(DfcChamberBlockEntity entity) {
        DfcTextureGlitch.track(entity);
        var core = (DfcCore) ((java.lang.Object) (entity));
        int type = core.dfc$coreType();
        DfcLoopAudio.update(
                entity,
                ((com.leafia.blockentity.machine.dfc.DfcAudioOwner) (entity)),
                3 + Math.max(type, 0),
                type >= 0 && core.dfc$temperature() >= 100);
        if (type == 3) DfcCameraEffects.glitch(entity);
        if (core.dfc$temperature() > 100 && type == 2)
            add(
                    DfcMeshParticle.eye(
                            (ClientLevel) entity.getLevel(),
                            Vec3.atCenterOf(entity.getBlockPos()),
                            entity.color,
                            (float) Math.log(core.dfc$temperature() / 50 + 1)));
        if (core.dfc$collapsing() > .666) {
            var random = entity.getLevel().getRandom();
            Vec3 center0 = Vec3.atCenterOf(entity.getBlockPos());
            Vec3 point =
                    new DfcFrame(center0)
                            .rotateY(random.nextDouble() * 360)
                            .rotateX(random.nextDouble() * 360)
                            .translate(0, 0, random.nextDouble() * 150)
                            .position();
            add(
                    DfcQuadParticle.vacuum(
                            (ClientLevel) entity.getLevel(),
                            point,
                            random.nextFloat() * 2 + 2,
                            random.nextFloat() * .1F + .1F,
                            new Vacuum(center0, 0, 10, 150, .1)));
            var player = Minecraft.getInstance().player;
            if (player != null) {
                Vec3 center = Vec3.atCenterOf(entity.getBlockPos()),
                        offset = center.subtract(player.position());
                double distance = offset.length();
                if (distance < 150)
                    player.setDeltaMovement(
                            player.getDeltaMovement()
                                    .add(
                                            offset.normalize()
                                                    .scale(
                                                            Math.pow(1 - distance / 150, 1.5)
                                                                    * .1
                                                                    * Math.sqrt(
                                                                            Math.max(
                                                                                            0,
                                                                                            core
                                                                                                                    .dfc$collapsing()
                                                                                                            / .666
                                                                                                    - 1)
                                                                                    * 2))));
            }
        }
    }

    public static void pulser(CorePulserBlockEntity entity, DfcCore core) {
        ClientLevel level = (ClientLevel) entity.getLevel();
        var random = level.getRandom();
        Vec3 center = Vec3.atCenterOf(entity.getBlockPos());
        int amount = 2 + random.nextInt(5);
        for (int i = 0; i < amount; i++)
            add(
                    DfcQuadParticle.overcharge(
                            level,
                            center.add(
                                    (random.nextDouble() - .5) * 1.1,
                                    (random.nextDouble() - .5) * 1.1,
                                    (random.nextDouble() - .5) * 1.1)));
        if (core.dfc$detonationTicks() >= 480) {
            Vec3 point =
                    center.add(
                            Vec3.atLowerCornerOf(entity.dfc$target())
                                    .subtract(Vec3.atLowerCornerOf(entity.getBlockPos()))
                                    .normalize());
            amount = 1 + random.nextInt(3);
            for (int i = 0; i < amount; i++) add(DfcQuadParticle.charge(level, point));
        }
    }

    public static void cloudTick(FolkvangrCloud cloud) {
        DfcCloudEffects.tick(cloud);
    }

    public static void tick() {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || client.player == null || client.isPaused()) return;
        var state = state(level);
        long tick = GameTime.ticks();
        if (tick == state.lastTick) return;
        state.lastTick = tick;
        if (flashTicks > 0) flashTicks--;
        DfcCameraEffects.tick(state);
        DfcTextureGlitch.tick(state);
        for (var it = VACUUMS.iterator(); it.hasNext(); ) {
            var vacuum = it.next();
            var player = client.player;
            Vec3 offset = vacuum.position.subtract(player.position());
            double distance = offset.length();
            if (distance <= vacuum.end)
                player.setDeltaMovement(
                        player.getDeltaMovement()
                                .add(
                                        offset.normalize()
                                                .scale(
                                                        vacuum.force
                                                                * 1.75
                                                                * vacuumEase(
                                                                        (distance - vacuum.start)
                                                                                / (vacuum.end
                                                                                        - vacuum.start)))));
            var random = level.getRandom();
            for (int p = -random.nextInt(4) * 2; p <= 10; p++) {
                Vec3 direction =
                        Vec3.directionFromRotation(
                                        random.nextFloat() * 150 - 75, random.nextFloat() * 360)
                                .scale(
                                        vacuum.start * 1.2
                                                + random.nextDouble()
                                                        * (vacuum.end - vacuum.start)
                                                        * .6);
                add(
                        DfcQuadParticle.vacuum(
                                level,
                                vacuum.position.add(direction),
                                random.nextFloat() * 2 + 2,
                                random.nextFloat() * .1F + .1F,
                                vacuum));
            }
            if (--vacuum.ticks <= 0) it.remove();
        }
    }

    public static double vacuumEase(double value) {
        value = Math.clamp(value, 0, 1);
        return value == 1 ? 0 : Math.pow(2, -10 * value);
    }

    public static float flashAlpha(float partial) {
        return flashTicks > 0 ? Math.clamp((flashTicks - partial) / 100F, 0, 1) : 0;
    }

    public static void shockBeams(
            List<DfcComponentSnapshot.Beam> out, List<Vec3> points, Vec3 origin) {
        Vec3 previous = null;
        for (Vec3 point : points) {
            if (previous != null) {
                if (point.distanceTo(previous) < .1) continue;
                Vec3 offset = previous.subtract(origin);
                out.add(
                        new DfcComponentSnapshot.Beam(
                                new Matrix4f()
                                        .translation(
                                                (float) offset.x,
                                                (float) offset.y,
                                                (float) offset.z),
                                point.subtract(previous),
                                DfcBeamPath.Wave.STRAIGHT,
                                0,
                                1,
                                0,
                                2,
                                .25F,
                                0x5B1D00,
                                0x7F7F7F));
            }
            previous = point;
        }
    }
}
