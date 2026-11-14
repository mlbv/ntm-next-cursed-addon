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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.machine.dfc.DfcCoreAudio;
import com.leafia.sound.CursedSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;

public final class DfcHazardAudio implements SoundHandle {
    private final DfcChamberBlockEntity owner;
    private final int kind;
    private Clip clip;

    private DfcHazardAudio(DfcChamberBlockEntity owner, int kind) {
        this.owner = owner;
        this.kind = kind;
    }

    public static void play(DfcChamberBlockEntity owner, int kind) {
        var state = (DfcCoreAudio) ((java.lang.Object) (owner));
        if (kind <= 1) {
            var old = state.dfc$hazardSound(0);
            if (old != null) old.stop();
            if (kind == 1) {
                old = state.dfc$hazardSound(2);
                if (old != null) old.stop();
            }
        }
        var sound = state.dfc$hazardSound(kind);
        if (sound == null) {
            sound = new DfcHazardAudio(owner, kind);
            state.dfc$hazardSound(kind, sound);
        }
        sound.start();
    }

    @Override
    public void start() {
        if (isPlaying()) return;
        clip = new Clip();
        Minecraft.getInstance().getSoundManager().play(clip);
    }

    @Override
    public void stop() {
        if (clip != null) Minecraft.getInstance().getSoundManager().stop(clip);
        clip = null;
    }

    @Override
    public boolean isPlaying() {
        return clip != null
                && !clip.isStopped()
                && Minecraft.getInstance().getSoundManager().isActive(clip);
    }

    private final class Clip extends AbstractTickableSoundInstance {
        Clip() {
            super(
                    switch (kind) {
                        case 0 -> CursedSounds.MELTDOWN.get();
                        case 1 -> SoundEvents.FIRE_EXTINGUISH;
                        case 2 -> CursedSounds.OVERLOAD.get();
                        default -> CursedSounds.LONG_EXPLOSION.get();
                    },
                    SoundSource.BLOCKS,
                    RandomSource.create());
            x = owner.getBlockPos().getX() + .5;
            y = owner.getBlockPos().getY() + .5;
            z = owner.getBlockPos().getZ() + .5;
            attenuation = SoundInstance.Attenuation.NONE;
            volume = 1;
            pitch = kind == 1 ? .8F : 1;
            looping = false;
        }

        @Override
        public void tick() {
            if (owner.isRemoved() || owner.getLevel() != Minecraft.getInstance().level) {
                stop();
                return;
            }
            var player = Minecraft.getInstance().player;
            if (player == null) return;
            double distance = Math.sqrt(player.distanceToSqr(x, y, z));
            volume =
                    (float)
                            Math.pow(
                                    Math.clamp(
                                            1
                                                    - (distance - (kind == 2 ? 20 : 50))
                                                            / (kind == 2 ? 300 : 500),
                                            0,
                                            1),
                                    6.66);
        }
    }
}
