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
import com.leafia.sound.CursedSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class FabricationAudio implements SoundHandle {
    private final MachineBlockEntity owner;
    private final boolean arc;
    private final float volume;
    private Loop loop;

    public FabricationAudio(MachineBlockEntity owner, boolean arc) {
        this.owner = owner;
        this.arc = arc;
        volume = arc ? 1.4F : 1;
    }

    @Override
    public void start() {
        loop = new Loop();
        Minecraft.getInstance().getSoundManager().play(loop);
        if (arc)
            owner.getLevel()
                    .playLocalSound(
                            owner.getBlockPos(),
                            CursedSounds.ARC_WELDER_START.get(),
                            SoundSource.BLOCKS,
                            volume,
                            1,
                            false);
    }

    @Override
    public void stop() {
        if (loop == null) return;
        boolean audible = isPlaying();
        Minecraft.getInstance().getSoundManager().stop(loop);
        loop = null;
        if (arc && audible && Minecraft.getInstance().level == owner.getLevel())
            owner.getLevel()
                    .playLocalSound(
                            owner.getBlockPos(),
                            CursedSounds.ARC_WELDER_STOP.get(),
                            SoundSource.BLOCKS,
                            volume,
                            1,
                            false);
    }

    @Override
    public boolean isPlaying() {
        return loop != null
                && !loop.isStopped()
                && Minecraft.getInstance().getSoundManager().isActive(loop);
    }

    private final class Loop extends AbstractTickableSoundInstance {
        Loop() {
            super(
                    (arc ? CursedSounds.ARC_WELDER : CursedSounds.SOLDERING).get(),
                    SoundSource.BLOCKS,
                    RandomSource.create());
            x = owner.getBlockPos().getX() + .5;
            y = owner.getBlockPos().getY() + .5;
            z = owner.getBlockPos().getZ() + .5;
            looping = true;
            attenuation = SoundInstance.Attenuation.LINEAR;
            volume = FabricationAudio.this.volume;
            pitch = 1;
        }

        @Override
        public void tick() {
            if (owner.isRemoved() || Minecraft.getInstance().level != owner.getLevel()) stop();
        }
    }
}
