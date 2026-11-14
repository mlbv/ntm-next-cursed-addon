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

import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHandle;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.HPBoilerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class HPBoilerAudio implements SoundHandle {
    private final HPBoilerBlockEntity owner;
    private final Loop sound;
    private boolean playing;
    private float volume = .125F, range = 10, pitch = 1;
    private int keepAlive = 20, age;
    private long lastTick = Long.MIN_VALUE;

    public HPBoilerAudio(HPBoilerBlockEntity owner) {
        this.owner = owner;
        sound = new Loop();
    }

    @Override
    public void start() {
        playing = true;
        var manager = Minecraft.getInstance().getSoundManager();
        if (!manager.isActive(sound)) manager.play(sound);
    }

    @Override
    public void stop() {
        playing = false;
        sound.retire();
        Minecraft.getInstance().getSoundManager().stop(sound);
    }

    @Override
    public boolean isPlaying() {
        return playing
                && !sound.isStopped()
                && Minecraft.getInstance().getSoundManager().isActive(sound);
    }

    @Override
    public void refresh() {
        age = 0;
    }

    @Override
    public void setTimeout(int ticks) {
        keepAlive = ticks;
    }

    @Override
    public void setVolume(float value) {
        volume = value;
    }

    @Override
    public void setRange(float value) {
        range = value;
    }

    @Override
    public void setPitch(float value) {
        pitch = value;
    }

    @Override
    public float getPitch() {
        return pitch;
    }

    @Override
    public boolean isLooping() {
        return true;
    }

    private final class Loop extends AbstractTickableSoundInstance {
        Loop() {
            super(ModSounds.BOILER_LOOP.get(), SoundSource.BLOCKS, RandomSource.create());
            x = owner.getBlockPos().getX();
            y = owner.getBlockPos().getY();
            z = owner.getBlockPos().getZ();
            attenuation = SoundInstance.Attenuation.NONE;
            looping = true;
        }

        void retire() {
            stop();
        }

        @Override
        public void tick() {
            if (!playing
                    || owner.isRemoved()
                    || Minecraft.getInstance().level != owner.getLevel()) {
                stop();
                return;
            }
            var player = Minecraft.getInstance().player;
            float distance =
                    player == null
                            ? 0
                            : (float)
                                    Math.sqrt(
                                            Math.pow(x - player.getX(), 2)
                                                    + Math.pow(y - player.getY(), 2)
                                                    + Math.pow(z - player.getZ(), 2));
            volume =
                    (distance / HPBoilerAudio.this.range) * -HPBoilerAudio.this.volume
                            + HPBoilerAudio.this.volume;
            pitch = HPBoilerAudio.this.pitch;
            long tick = GameTime.ticks();
            if (tick != lastTick) {
                lastTick = tick;
                if (age > keepAlive) stop();
                age++;
            }
        }
    }
}
