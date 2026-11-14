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
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blocks.machine.apr.APRComponentBlock.Type;
import com.leafia.sound.APRSounds;
import com.leafia.sound.CursedSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class APRClientEffects {
    private APRClientEffects() {}

    public static void tick(APRCoreBlockEntity core) {
        if (core.turbineSound == null) core.turbineSound = new ReactorLoop(core, true);
        core.turbineSound.start();
        if (core.control() != core.targetControl()) {
            if (core.controlSound == null) core.controlSound = new ReactorLoop(core, false);
            core.controlSound.start();
        } else if (core.controlSound != null) {
            core.controlSound.stop();
            core.controlSound = null;
        }
        var level = core.getLevel();
        var position = core.getBlockPos();
        if (core.stressSoundTimer <= 0) {
            core.stressSoundTimer = 70;
            float volume = APRSounds.pipeVolume(core.rotation());
            if (volume > 0)
                level.playLocalSound(
                        position,
                        CursedSounds.PIPE_STRESS.get(),
                        SoundSource.BLOCKS,
                        volume,
                        .65F,
                        false);
        }
        core.stressSoundTimer--;
        core.stressTimer -= APRSounds.stressStep(core.damage());
        if (core.stressTimer <= 0) {
            core.stressTimer = 300;
            level.playLocalSound(
                    position,
                    CursedSounds.STRESS.get(level.getRandom().nextInt(7)).get(),
                    SoundSource.BLOCKS,
                    APRSounds.stressVolume(core.damage()),
                    1,
                    false);
        }
        if (core.hullTemperature() < 650) return;
        for (var entry : core.requiredCells().long2ByteEntrySet())
            if (entry.getByteValue() == Type.HULL_ASSEMBLED.ordinal()) {
                var cell = position.offset(BlockPos.of(entry.getLongKey()));
                if (level.getRandom().nextInt(core.hullTemperature() > 850 ? 20 : 150) == 0)
                    particle(core, cell, false);
                if (core.hullTemperature() >= 1100 && level.getRandom().nextInt(10) == 0)
                    particle(core, cell, true);
            }
    }

    private static void particle(APRCoreBlockEntity core, BlockPos cell, boolean flame) {
        var random = core.getLevel().getRandom();
        var face = Direction.VALUES[random.nextInt(6)];
        double x = cell.getX() + random.nextDouble(),
                y = cell.getY() + random.nextDouble(),
                z = cell.getZ() + random.nextDouble();
        switch (face) {
            case DOWN -> y = cell.getY();
            case UP -> y = cell.getY() + 1;
            case NORTH -> z = cell.getZ();
            case SOUTH -> z = cell.getZ() + 1;
            case WEST -> x = cell.getX();
            case EAST -> x = cell.getX() + 1;
        }
        core.getLevel()
                .addParticle(
                        flame ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, x, y, z, 0, 0, 0);
    }

    public static void stop(APRCoreBlockEntity core) {
        if (core.controlSound != null) {
            core.controlSound.stop();
            core.controlSound = null;
        }
        if (core.turbineSound != null) {
            core.turbineSound.stop();
            core.turbineSound = null;
        }
    }

    private static final class ReactorLoop implements SoundHandle {
        private final APRCoreBlockEntity owner;
        private final boolean turbine;
        private Loop sound;
        private boolean playing;

        ReactorLoop(APRCoreBlockEntity owner, boolean turbine) {
            this.owner = owner;
            this.turbine = turbine;
        }

        @Override
        public void start() {
            boolean first = !playing;
            playing = true;
            if (sound == null || sound.isStopped()) sound = new Loop();
            var manager = Minecraft.getInstance().getSoundManager();
            if (!manager.isActive(sound)) manager.play(sound);
            if (first && !turbine)
                owner.getLevel()
                        .playLocalSound(
                                owner.getBlockPos(),
                                CursedSounds.CONTROL_START.get(),
                                SoundSource.BLOCKS,
                                .15F,
                                .75F,
                                false);
        }

        @Override
        public void stop() {
            boolean audible = isPlaying();
            playing = false;
            if (sound != null) {
                Minecraft.getInstance().getSoundManager().stop(sound);
                sound = null;
            }
            if (audible && !turbine && Minecraft.getInstance().level == owner.getLevel())
                owner.getLevel()
                        .playLocalSound(
                                owner.getBlockPos(),
                                CursedSounds.CONTROL_STOP.get(),
                                SoundSource.BLOCKS,
                                .15F,
                                .75F,
                                false);
        }

        @Override
        public boolean isPlaying() {
            return sound != null
                    && !sound.isStopped()
                    && Minecraft.getInstance().getSoundManager().isActive(sound);
        }

        private final class Loop extends AbstractTickableSoundInstance {
            Loop() {
                super(
                        turbine ? CursedSounds.TURBINE.get() : CursedSounds.CONTROL_LOOP.get(),
                        SoundSource.BLOCKS,
                        RandomSource.create());
                x = owner.getBlockPos().getX() + .5;
                y = owner.getBlockPos().getY() + .5;
                z = owner.getBlockPos().getZ() + .5;
                attenuation =
                        turbine ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
                looping = true;
                volume = turbine ? .01F : .15F;
                pitch = turbine ? .5F : .75F;
            }

            @Override
            public boolean canStartSilent() {
                return turbine;
            }

            @Override
            public void tick() {
                if (owner.isRemoved()
                        || Minecraft.getInstance().level != owner.getLevel()
                        || !playing) {
                    stop();
                    return;
                }
                if (!turbine) return;
                float ratio = APRSounds.turbineVolume(owner.rotation());
                pitch = .5F + ratio;
                var player = Minecraft.getInstance().player;
                if (player == null) {
                    volume = ratio;
                    return;
                }
                int count = owner.chamberCount(), radius = count == 0 ? 1 : owner.radius(count - 1);
                double distance =
                        Math.sqrt(
                                Math.pow(x - player.getX(), 2)
                                        + Math.pow(y - player.getY(), 2)
                                        + Math.pow(z - player.getZ(), 2));
                volume = APRSounds.turbineAtDistance(ratio, distance, radius);
            }
        }
    }
}
