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
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.sound.CursedSounds;
import java.util.IdentityHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class ElevatorRadioAudio {
    private static final IdentityHashMap<ElevatorCabinEntity, Radio> PLAYING =
            new IdentityHashMap<>();

    private ElevatorRadioAudio() {}

    public static void tick(ElevatorCabinEntity cabin) {
        int selected = cabin.music();
        var current = PLAYING.get(cabin);
        if (current != null && current.track != selected) {
            current.stop();
            PLAYING.remove(cabin);
            current = null;
        }
        if (selected < 0) return;
        if (selected > 1)
            throw new IllegalStateException("Unknown elevator radio track " + selected);
        if (current == null) {
            current = new Radio(cabin, selected);
            PLAYING.put(cabin, current);
        }
        current.start();
    }

    public static void removed(ElevatorCabinEntity cabin) {
        var audio = PLAYING.remove(cabin);
        if (audio != null) audio.stop();
    }

    public static void clear() {
        for (var audio : PLAYING.values()) audio.stop();
        PLAYING.clear();
    }

    private static final class Radio implements SoundHandle {
        private final ElevatorCabinEntity cabin;
        private final int track;
        private Loop sound;
        private boolean requested;

        Radio(ElevatorCabinEntity cabin, int track) {
            this.cabin = cabin;
            this.track = track;
        }

        @Override
        public void start() {
            requested = true;
            if (sound == null || sound.isStopped()) sound = new Loop();
            var manager = Minecraft.getInstance().getSoundManager();
            if (!manager.isActive(sound)) manager.play(sound);
        }

        @Override
        public void stop() {
            boolean end = requested && isPlaying() && track == 1;
            requested = false;
            if (sound != null) {
                Minecraft.getInstance().getSoundManager().stop(sound);
                sound = null;
            }
            if (end && Minecraft.getInstance().level == cabin.level())
                cabin.level()
                        .playLocalSound(
                                cabin.getX(),
                                cabin.getY(),
                                cabin.getZ(),
                                CursedSounds.ELEVATOR_JAM_END.get(),
                                SoundSource.RECORDS,
                                1,
                                1,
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
                        track == 0
                                ? CursedSounds.LOCAL_FORECAST.get()
                                : CursedSounds.ELEVATOR_JAM.get(),
                        SoundSource.RECORDS,
                        RandomSource.create());
                looping = true;
                volume = 1;
                pitch = 1;
                attenuation = SoundInstance.Attenuation.LINEAR;
                position();
            }

            private void position() {
                x = cabin.getX();
                y = cabin.getY();
                z = cabin.getZ();
            }

            @Override
            public void tick() {
                if (!requested
                        || cabin.isRemoved()
                        || Minecraft.getInstance().level != cabin.level()) {
                    stop();
                    return;
                }
                position();
            }
        }
    }
}
