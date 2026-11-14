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

package com.leafia.client.sound;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.machine.dfc.DfcAudioOwner;
import com.leafia.blockentity.machine.dfc.DfcTarget;
import com.leafia.sound.CursedSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class DfcLoopAudio implements SoundHandle {
    private final MachineBlockEntity owner;
    private final SoundEvent loop, start, end;
    private final int kind;
    private final float initialVolume;
    private Loop sound;
    private boolean playing;

    private DfcLoopAudio(
            MachineBlockEntity owner,
            int kind,
            SoundEvent loop,
            SoundEvent start,
            SoundEvent end,
            float volume) {
        this.owner = owner;
        this.kind = kind;
        this.loop = loop;
        this.start = start;
        this.end = end;
        this.initialVolume = volume;
    }

    public static void update(
            MachineBlockEntity owner, DfcAudioOwner state, int kind, boolean active) {
        if (state.dfc$soundKind() != kind && state.dfc$sound() != null) {
            state.dfc$sound().stop();
            state.dfc$sound(null);
        }
        state.dfc$soundKind(kind);
        if (active && state.dfc$sound() == null) {
            SoundEvent loop, start = null, end = null;
            float volume = 1;
            switch (kind) {
                case 0 -> {
                    loop = CursedSounds.LASER1_LOOP.get();
                    start = CursedSounds.LASER1_START.get();
                    end = CursedSounds.LASER1_STOP.get();
                }
                case 1 -> {
                    loop = CursedSounds.LASER2_LOOP.get();
                    start = CursedSounds.LASER2_START.get();
                    end = CursedSounds.LASER2_STOP.get();
                }
                case 2 -> {
                    loop = CursedSounds.PULSER_ACTIVE.get();
                    start = CursedSounds.PULSER_IGNITE.get();
                    end = CursedSounds.LASER1_STOP.get();
                    volume = .25F;
                }
                case 3 -> loop = CursedSounds.CORE_VS.get();
                case 4 -> loop = CursedSounds.CORE_TW.get();
                case 5 -> loop = CursedSounds.CORE_EOH.get();
                case 6 -> loop = CursedSounds.CORE_GLITCH.get();
                default -> loop = CursedSounds.CORE_THINGY.get();
            }
            state.dfc$sound(new DfcLoopAudio(owner, kind, loop, start, end, volume));
        }
        if (state.dfc$sound() != null) {
            if (active) state.dfc$sound().start();
            else state.dfc$sound().stop();
        }
    }

    @Override
    public void start() {
        boolean first = !playing;
        playing = true;
        if (sound == null || sound.isStopped()) sound = new Loop();
        if (!Minecraft.getInstance().getSoundManager().isActive(sound))
            Minecraft.getInstance().getSoundManager().play(sound);
        if (first && start != null)
            owner.getLevel()
                    .playLocalSound(
                            owner.getBlockPos(),
                            start,
                            SoundSource.BLOCKS,
                            initialVolume,
                            1,
                            false);
    }

    @Override
    public void stop() {
        if (!playing) return;
        boolean audible = isPlaying();
        playing = false;
        if (sound != null) {
            Minecraft.getInstance().getSoundManager().stop(sound);
            sound = null;
        }
        if (audible && end != null && Minecraft.getInstance().level == owner.getLevel())
            owner.getLevel()
                    .playLocalSound(
                            owner.getBlockPos(), end, SoundSource.BLOCKS, initialVolume, 1, false);
    }

    @Override
    public boolean isPlaying() {
        return sound != null
                && !sound.isStopped()
                && Minecraft.getInstance().getSoundManager().isActive(sound);
    }

    private final class Loop extends AbstractTickableSoundInstance {
        Loop() {
            super(DfcLoopAudio.this.loop, SoundSource.BLOCKS, RandomSource.create());
            double offset = kind < 3 ? .5 : 0;
            x = owner.getBlockPos().getX() + offset;
            y = owner.getBlockPos().getY() + offset;
            z = owner.getBlockPos().getZ() + offset;
            looping = true;
            attenuation = SoundInstance.Attenuation.NONE;
            volume = initialVolume;
        }

        @Override
        public void tick() {
            if (owner.isRemoved()
                    || Minecraft.getInstance().level != owner.getLevel()
                    || !playing) {
                stop();
                return;
            }
            var player = Minecraft.getInstance().player;
            if (player == null) return;
            double distance = Math.sqrt(player.distanceToSqr(x, y, z));
            if (kind < 3) {
                double divisor = 4;
                if (kind == 2 && owner instanceof DfcTarget target && target.dfc$lastCore() != null)
                    divisor =
                            Math.max(
                                    4,
                                    ((com.leafia.blockentity.machine.dfc.DfcCore)
                                                    (target.dfc$lastCore()))
                                            .dfc$pulserCount());
                volume = (float) (Math.pow(Math.max(0, 1 - distance / 50), 6) / divisor);
            } else {
                double
                        range =
                                switch (kind) {
                                    case 3 -> 15;
                                    case 4 -> 40;
                                    case 5 -> 150;
                                    case 6 -> 125;
                                    default -> 350;
                                },
                        exponent = kind == 3 ? 1.5 : kind == 4 ? 2 : 3;
                volume = (float) Math.pow(Math.clamp(1 - (distance - 3) / range, 0, 1), exponent);
            }
        }
    }
}
