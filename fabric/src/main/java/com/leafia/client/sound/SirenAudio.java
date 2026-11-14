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

import com.hbm.blockentity.machine.SirenBlockEntity;
import com.hbm.client.sound.AudioDynamic;
import com.hbm.items.machine.CassetteItem.SoundType;
import com.hbm.items.machine.CassetteItem.TrackType;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHandle;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public final class SirenAudio implements SoundHandle {
    private final Loop loop;

    public SirenAudio(SirenBlockEntity owner, TrackType track) {
        loop = new Loop(owner, track);
    }

    public static float volumeAtDistance(int intended, double distance) {
        double fade = Mth.clamp((distance - 6) / (intended * 1.5), 0, 1);
        return (float) (Math.min(intended, 1) * (1 - fade));
    }

    @Override
    public void start() {
        loop.start();
    }

    @Override
    public void stop() {
        loop.stopSound();
    }

    @Override
    public boolean isPlaying() {
        return loop.isPlaying();
    }

    @Override
    public float getPitch() {
        return loop.rawPitch();
    }

    @Override
    public boolean isLooping() {
        return loop.isLooping();
    }

    private static final class Loop extends AudioDynamic {
        private final SirenBlockEntity owner;
        private final int intended;

        Loop(SirenBlockEntity owner, TrackType track) {
            super(ModSounds.SIREN_TRACK[track.ordinal()].get(), SoundSource.BLOCKS);
            this.owner = owner;
            intended = track.getVolume();
            setPosition(
                    owner.getBlockPos().getX() + .5F,
                    owner.getBlockPos().getY() + .5F,
                    owner.getBlockPos().getZ() + .5F);
            setLooping(track.getType() == SoundType.LOOP);
            setVolume(1);
            setPitch(1);
        }

        @Override
        public float volumeAtDistance(float distance) {
            return SirenAudio.volumeAtDistance(intended, distance);
        }

        @Override
        public void tick() {
            if (owner.isRemoved() || Minecraft.getInstance().level != owner.getLevel()) stopSound();
            else super.tick();
        }
    }
}
