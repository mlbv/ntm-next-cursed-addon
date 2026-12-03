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
import com.hbm.world.feature.FractalSimplexNoise;
import com.leafia.command.OperatorShakeSettings;
import com.leafia.entity.effect.LeafiaTorexCurves;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public final class DfcCameraEffects {
    private static final class Shake {
        final Vec3 position;
        final boolean smooth;
        final float range, intensity, curve, speed, duration;
        final double blurDulling, bloomDulling, blurExponent, bloomExponent;
        final long start;
        final int ease;
        float x, y;

        Shake(
                Vec3 position,
                boolean smooth,
                float range,
                float intensity,
                float curve,
                float speed,
                float duration,
                double blurDulling,
                double bloomDulling,
                int ease) {
            this(
                    position,
                    smooth,
                    range,
                    intensity,
                    curve,
                    speed,
                    duration,
                    blurDulling,
                    bloomDulling,
                    ease,
                    2,
                    6);
        }

        Shake(
                Vec3 position,
                boolean smooth,
                float range,
                float intensity,
                float curve,
                float speed,
                float duration,
                double blurDulling,
                double bloomDulling,
                int ease,
                double blurExponent) {
            this(
                    position,
                    smooth,
                    range,
                    intensity,
                    curve,
                    speed,
                    duration,
                    blurDulling,
                    bloomDulling,
                    ease,
                    blurExponent,
                    6);
        }

        Shake(
                Vec3 position,
                boolean smooth,
                float range,
                float intensity,
                float curve,
                float speed,
                float duration,
                double blurDulling,
                double bloomDulling,
                int ease,
                double blurExponent,
                double bloomExponent) {
            this.blurExponent = blurExponent;
            this.bloomExponent = bloomExponent;
            this.ease = ease;
            this.position = position;
            this.smooth = smooth;
            this.range = range;
            this.intensity = intensity;
            this.curve = curve;
            this.speed = speed;
            this.duration = duration;
            this.blurDulling = blurDulling;
            this.bloomDulling = bloomDulling;
            start = GameTime.millis();
        }
    }

    public record Pose(Quaternionf rotation, Vec3 translation) {}

    private static final RandomSource RANDOM = RandomSource.create();
    private static final FractalSimplexNoise NOISE =
            new FractalSimplexNoise(RandomSource.create().nextLong(), 1);
    private static final List<Shake> SHAKES = new ArrayList<>();
    private static float glitchX, glitchY, glitchZ;
    public static float blur, bloom;

    private DfcCameraEffects() {}

    public static void clear() {
        SHAKES.clear();
        glitchX = glitchY = glitchZ = 0;
        blur = 0;
        bloom = 0;
    }

    public static void operatorShake(Vec3 position, OperatorShakeSettings settings) {
        SHAKES.add(
                new Shake(
                        position,
                        settings.smooth(),
                        settings.range(),
                        settings.intensity(),
                        settings.curve(),
                        settings.speed(),
                        settings.duration(),
                        settings.blurDulling(),
                        settings.bloomDulling(),
                        settings.ease(),
                        settings.blurExponent(),
                        settings.bloomExponent()));
    }

    public static void sourceShake(
            Vec3 position,
            boolean smooth,
            float range,
            float intensity,
            float curve,
            float speed,
            float duration,
            double blurDulling,
            double bloomDulling) {
        add(position, smooth, range, intensity, curve, speed, duration, blurDulling, bloomDulling);
    }

    public static void sourceShake(
            Vec3 position,
            boolean smooth,
            float range,
            float intensity,
            float curve,
            float speed,
            float duration,
            double blurDulling,
            double bloomDulling,
            int blurExponent) {
        SHAKES.add(
                new Shake(
                        position,
                        smooth,
                        range,
                        intensity,
                        curve,
                        speed,
                        duration,
                        blurDulling,
                        bloomDulling,
                        LeafiaTorexCurves.EXPO_OUT,
                        blurExponent));
    }

    private static void add(
            Vec3 position,
            boolean smooth,
            float range,
            float intensity,
            float curve,
            float speed,
            float duration,
            double blurDulling,
            double bloomDulling) {
        SHAKES.add(
                new Shake(
                        position,
                        smooth,
                        range,
                        intensity,
                        curve,
                        speed,
                        duration,
                        blurDulling,
                        bloomDulling,
                        LeafiaTorexCurves.EXPO_OUT));
    }

    public static void torex(Vec3 p, float amplitude) {
        SHAKES.add(
                new Shake(
                        p,
                        false,
                        amplitude * 12,
                        24,
                        .5F,
                        4,
                        8 * (amplitude / 100),
                        16,
                        16,
                        LeafiaTorexCurves.BACK_IN));
        SHAKES.add(
                new Shake(
                        p,
                        true,
                        amplitude * 5,
                        12,
                        1.8F,
                        8,
                        15 * (amplitude / 100),
                        16,
                        16,
                        LeafiaTorexCurves.QUAD_IN));
        add(p, true, amplitude * 4, 2, 1.5F, 3.5F, 30 * (amplitude / 100), 16, 16);
        add(p, true, amplitude * 4, .5F, .5F, 2, 60 * (amplitude / 100), 16, 16);
    }

    static void activate(Vec3 p) {
        add(p, true, 350, 4, 2, 8, 1.25F, 32, 16);
        add(p, true, 500, 2, 3, 4, 5, 16, 16);
    }

    static void shock(Vec3 p) {
        add(p, true, 50, 4, 2, 8, 1.25F, 32, 16);
        add(p, true, 100, 1, 3, 4, 2.5F, 16, 16);
    }

    static void collapse(Vec3 p) {
        add(p, true, 300, 8, 2, 12, 2.5F, 32, 16);
    }

    static void finalPhase(Vec3 p) {
        collapse(p);
        add(p, true, 300, 4, 3, 12, 40, 64, 16);
    }

    static void pulser(Vec3 p) {
        add(p, true, 100, .5F, 2, 64, 1.25F, 320, 320);
    }

    static void detonation(Vec3 p) {
        add(p, true, 200, 12, 2, 8, 5 / 1.5F * 2, 16, 12);
    }

    static void folkvangr(Vec3 p, double radius, boolean anti) {
        add(p, false, (float) radius * 2, 4, 2, 4, (float) radius, 16, 16);
        if (anti) add(p, true, (float) radius * 2, 12, 2, 8, 2, 16, 16);
    }

    static void glitch(DfcChamberBlockEntity core) {
        DfcClientEffects.state((ClientLevel) core.getLevel()).camera.hold(core);
    }

    static void tick(DfcClientEffects.LevelState state) {
        long now = GameTime.millis();
        SHAKES.removeIf(shake -> now - shake.start >= shake.duration * 1000);
        for (var shake : SHAKES)
            if (!shake.smooth) {
                shake.x = RANDOM.nextFloat() - .5F;
                shake.y = RANDOM.nextFloat() - .5F;
            }
        if (state.camera.core != null) {
            glitchX = RANDOM.nextFloat() - .5F;
            glitchY = RANDOM.nextFloat() - .5F;
            glitchZ = RANDOM.nextFloat() - .5F;
        }
    }

    public static Pose sample() {
        var client = Minecraft.getInstance();
        var player = client.player;
        var rotation = new Quaternionf();
        Vec3 translation = Vec3.ZERO;
        blur = 0;
        bloom = 0;
        if (player == null) return new Pose(rotation, translation);
        long now = GameTime.millis();
        double sumBlur = 0, sumBloom = 0;
        for (var shake : SHAKES) {
            double seconds = (now - shake.start) / 1000D,
                    ratio = Math.clamp(seconds / shake.duration, 0, 1),
                    eased = LeafiaTorexCurves.fade(shake.ease, ratio),
                    distance =
                            shake.position == null
                                    ? 0
                                    : player.position().distanceTo(shake.position),
                    intensity =
                            shake.intensity
                                    * Math.pow(
                                            Math.clamp(1 - distance / shake.range, 0, 1),
                                            shake.curve)
                                    * eased,
                    n;
            if (shake.smooth) {
                float x = (float) Math.toRadians(NOISE.get(seconds * shake.speed, 0) * intensity),
                        y = (float) Math.toRadians(NOISE.get(0, seconds * shake.speed) * intensity),
                        z =
                                (float)
                                        Math.toRadians(
                                                NOISE.get(
                                                                seconds * shake.speed,
                                                                seconds * shake.speed)
                                                        * intensity);
                rotation.rotateX(x).rotateY(y).rotateZ(z);
                n = intensity * shake.speed;
            } else {
                translation =
                        translation.add(
                                .04 * shake.x * intensity * 2, .04 * shake.y * intensity * 2, 0);
                n = intensity * 4;
            }
            sumBlur += Math.pow(n / shake.blurDulling, shake.blurExponent) * .005;
            sumBloom += Math.pow(n / shake.bloomDulling / 5, shake.bloomExponent) * .25;
        }
        blur = (float) sumBlur;
        bloom = (float) sumBloom;
        var glitch = DfcClientEffects.state(client.level).camera.core;
        if (glitch != null
                && ((com.leafia.blockentity.machine.dfc.DfcCore) (glitch)).dfc$temperature() >= 100
                && ((com.leafia.blockentity.machine.dfc.DfcCore) (glitch)).dfc$coreType() == 3) {
            double distance = player.position().distanceTo(Vec3.atCenterOf(glitch.getBlockPos()));
            float fade = (float) Math.pow(Math.clamp(1 - (distance - 3) / 125, 0, 1), 3);
            translation = translation.add(glitchX * fade, glitchY * fade, glitchZ * fade);
        }
        return new Pose(rotation, translation);
    }
}
