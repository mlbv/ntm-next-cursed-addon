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

package com.leafia.client;

import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.machine.turbine.TurbineClientTickers;
import com.leafia.blockentity.machine.turbine.TurbineCoreBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineFrame;
import com.leafia.particle.TurbineSteamOptions;
import com.leafia.sound.CursedSounds;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class TurbineClientEffects {
    private TurbineClientEffects() {}

    public static void register() {
        TurbineClientTickers.CORE = TurbineClientEffects::tick;
        TurbineClientTickers.FLYWHEEL =
                wheel -> {
                    var player = Minecraft.getInstance().player;
                    if (player != null && player.getBoundingBox().intersects(wheel.influence()))
                        wheel.carryEntity(player, false);
                };
    }

    private static void tick(TurbineCoreBlockEntity core) {
        TurbineFrame frame = core.frame();
        if (core.audioAssemblyRevision != core.clientAssemblyRevision) {
            core.stopSounds();
            core.audioAssemblyRevision = core.clientAssemblyRevision;
            core.loopSounds = new SoundHandle[(frame.length() + 9) / 10];
            for (int i = 0; i < core.loopSounds.length; i++)
                core.loopSounds[i] =
                        new ShaftLoop(
                                core, core.getBlockPos().relative(core.direction(), i * 10 + 1));
        }
        for (var sound : core.loopSounds) sound.start();
        for (var stage : frame.stages()) {
            if (stage.consumed() <= 0) continue;
            int[] positions = stage.positions(), receiving = stage.receiving();
            for (int position : receiving) {
                int index = -1;
                for (int i = 0; i < positions.length; i++)
                    if (positions[i] == position) {
                        index = i;
                        break;
                    }
                if (index < 0)
                    throw new IllegalStateException("Turbine flow marker lies outside its stage");
                int forward = 0, backward = 0;
                for (int i = index + 1;
                        i < positions.length && !contains(receiving, positions[i]);
                        i++) forward++;
                for (int i = index - 1; i >= 0 && !contains(receiving, positions[i]); i--)
                    backward++;
                double speed = 1 + Math.pow(frame.rps(), .75D) / 1.5D;
                int amount = (1 + (int) speed / 4) * stage.size();
                Direction direction = core.direction();
                BlockPos center = core.getBlockPos().relative(direction, position + 1);
                if (forward > 0)
                    steam(
                            core,
                            center.relative(direction),
                            stage.size(),
                            direction,
                            speed / 20,
                            forward,
                            amount);
                if (backward > 0)
                    steam(
                            core,
                            center.relative(direction.getOpposite()),
                            stage.size(),
                            direction.getOpposite(),
                            speed / 20,
                            backward,
                            amount);
            }
        }
    }

    private static boolean contains(int[] values, int value) {
        for (int candidate : values) if (candidate == value) return true;
        return false;
    }

    private static void steam(
            TurbineCoreBlockEntity core,
            BlockPos center,
            int diameter,
            Direction direction,
            double speed,
            int distance,
            int count) {
        var level = core.getLevel();
        var random = level.getRandom();
        Direction side = direction.getClockWise();
        double x = center.getX() + .5 - direction.getStepX() * .5,
                y = center.getY() + .5,
                z = center.getZ() + .5 - direction.getStepZ() * .5;
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2,
                    radius = (diameter - .75D) / 2 * random.nextDouble(),
                    lx = x,
                    lz = z,
                    localSpeed = speed;
            Direction localDirection = direction;
            int localDistance = distance;
            if (core.turbulence() > 0) {
                double turbulence = core.turbulence() / 100;
                localSpeed = speed * (1 - (random.nextDouble() * .75D + .25D) * turbulence);
                if (random.nextInt(100) < core.turbulence()) {
                    int offset = random.nextInt(distance + 1);
                    localDistance = distance - offset;
                    lx += direction.getStepX() * offset;
                    lz += direction.getStepZ() * offset;
                    if (random.nextBoolean()) {
                        localDistance = distance - localDistance;
                        localDirection = direction.getOpposite();
                    }
                }
            }
            Objects.requireNonNull(
                    Minecraft.getInstance()
                            .particleEngine
                            .createParticle(
                                    new TurbineSteamOptions(localDistance),
                                    lx + Math.cos(angle) * radius * side.getStepX(),
                                    y + Math.sin(angle) * radius,
                                    lz + Math.cos(angle) * radius * side.getStepZ(),
                                    localDirection.getStepX() * localSpeed,
                                    0,
                                    localDirection.getStepZ() * localSpeed),
                    "Missing registered modular turbine steam provider");
        }
    }

    private static final class ShaftLoop implements SoundHandle {
        private final TurbineCoreBlockEntity owner;
        private final BlockPos position;
        private Loop sound;
        private boolean playing;

        private ShaftLoop(TurbineCoreBlockEntity owner, BlockPos position) {
            this.owner = owner;
            this.position = position;
        }

        @Override
        public void start() {
            playing = true;
            if (sound == null || sound.isStopped()) sound = new Loop();
            var manager = Minecraft.getInstance().getSoundManager();
            if (!manager.isActive(sound)) manager.play(sound);
        }

        @Override
        public void stop() {
            playing = false;
            if (sound != null) {
                Minecraft.getInstance().getSoundManager().stop(sound);
                sound = null;
            }
        }

        @Override
        public boolean isPlaying() {
            return sound != null
                    && !sound.isStopped()
                    && Minecraft.getInstance().getSoundManager().isActive(sound);
        }

        private final class Loop extends AbstractTickableSoundInstance {
            private Loop() {
                super(CursedSounds.TURBINE.get(), SoundSource.BLOCKS, RandomSource.create());
                x = position.getX() + .5F;
                y = position.getY() + .5F;
                z = position.getZ() + .5F;
                looping = true;
                attenuation = SoundInstance.Attenuation.NONE;
                volume = .01F;
                pitch = .5F;
            }

            @Override
            public boolean canStartSilent() {
                return true;
            }

            @Override
            public void tick() {
                var client = Minecraft.getInstance();
                if (!playing || owner.isRemoved() || client.level != owner.getLevel()) {
                    stop();
                    return;
                }
                float ratio = (float) Math.pow(owner.rps() / 60, .75D);
                pitch = .5F + ratio;
                double distance =
                        client.player == null ? 0 : Math.sqrt(client.player.distanceToSqr(x, y, z));
                double attenuation = Math.max(0, 1 - Math.max(0, distance - 5) / 30);
                volume = (float) (.25F * ratio * Math.pow(attenuation, 3.5D));
            }
        }
    }
}
