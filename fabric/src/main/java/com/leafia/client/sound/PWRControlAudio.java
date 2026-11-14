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

import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.machine.pwr.PWRControlBlockEntity;
import com.leafia.sound.CursedSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

public final class PWRControlAudio implements SoundHandle {
    private final PWRControlBlockEntity owner;
    private @Nullable Loop loop;
    private float volume = .0175F, pitch = .75F;
    private boolean requested;

    public PWRControlAudio(PWRControlBlockEntity owner) {
        this.owner = owner;
    }

    @Override
    public void start(BlockPos position) {
        start();
    }

    @Override
    public void start() {
        boolean transition = !requested;
        requested = true;
        if (!isPlaying()) {
            loop = new Loop();
            Minecraft.getInstance().getSoundManager().play(loop);
        }
        if (transition)
            owner.getLevel()
                    .playLocalSound(
                            owner.getBlockPos(),
                            CursedSounds.CONTROL_START.get(),
                            SoundSource.BLOCKS,
                            volume,
                            pitch,
                            false);
    }

    @Override
    public void stop() {
        boolean cue = isPlaying();
        requested = false;
        if (loop != null) {
            Minecraft.getInstance().getSoundManager().stop(loop);
            loop = null;
        }
        if (cue && Minecraft.getInstance().level == owner.getLevel())
            owner.getLevel()
                    .playLocalSound(
                            owner.getBlockPos(),
                            CursedSounds.CONTROL_STOP.get(),
                            SoundSource.BLOCKS,
                            volume,
                            pitch,
                            false);
    }

    @Override
    public boolean isPlaying() {
        return loop != null
                && !loop.isStopped()
                && Minecraft.getInstance().getSoundManager().isActive(loop);
    }

    @Override
    public void setVolume(float value) {
        volume = value;
    }

    @Override
    public void setPitch(float value) {
        pitch = value;
    }

    @Override
    public float getPitch() {
        return pitch;
    }

    private final class Loop extends AbstractTickableSoundInstance {
        Loop() {
            super(CursedSounds.CONTROL_LOOP.get(), SoundSource.BLOCKS, RandomSource.create());
            x = owner.getBlockPos().getX() + .5;
            y = owner.getBlockPos().getY() + .5;
            z = owner.getBlockPos().getZ() + .5;
            looping = true;
            attenuation = SoundInstance.Attenuation.LINEAR;
            volume = PWRControlAudio.this.volume;
            pitch = PWRControlAudio.this.pitch;
        }

        @Override
        public void tick() {
            if (owner.isRemoved() || Minecraft.getInstance().level != owner.getLevel()) {
                stop();
                return;
            }
            volume = PWRControlAudio.this.volume;
            pitch = PWRControlAudio.this.pitch;
        }
    }
}
