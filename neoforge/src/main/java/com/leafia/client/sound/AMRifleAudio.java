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

import com.leafia.client.CursedClientLevel;
import com.leafia.packet.AMRifleFanPayload;
import com.leafia.sound.CursedSounds;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public final class AMRifleAudio {
    public static final class LevelState {
        private final Long2ObjectOpenHashMap<Fan> fans = new Long2ObjectOpenHashMap<>();
    }

    private AMRifleAudio() {}

    public static void receive(AMRifleFanPayload message) {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null) return;
        var fans = CursedClientLevel.of(level).leafia$amRifleFans().fans;
        if (message.volume == 0) {
            var fan = fans.remove(message.soundId);
            if (fan != null) fan.cancel();
            return;
        }
        var entity = level.getEntity(message.entityId);
        if (entity == null) return;
        var fan = fans.get(message.soundId);
        if (fan != null && (fan.entity != entity || fan.isStopped())) {
            fan.cancel();
            fans.remove(message.soundId);
            fan = null;
        }
        if (fan == null) {
            fan = new Fan(fans, entity, message.soundId);
            fans.put(message.soundId, fan);
        }
        fan.refresh(message);
        if (!client.getSoundManager().isActive(fan)) client.getSoundManager().play(fan);
    }

    private static final class Fan extends AbstractTickableSoundInstance {
        private final Long2ObjectOpenHashMap<Fan> fans;
        private final Entity entity;
        private final long id;
        private long stamp;

        Fan(Long2ObjectOpenHashMap<Fan> fans, Entity entity, long id) {
            super(CursedSounds.FAN.get(), SoundSource.PLAYERS, RandomSource.create());
            this.fans = fans;
            this.entity = entity;
            this.id = id;
            looping = true;
            delay = 0;
            position();
        }

        private void position() {
            x = entity.getX();
            y = entity.getY();
            z = entity.getZ();
        }

        void refresh(AMRifleFanPayload message) {
            volume = message.volume;
            pitch = message.pitch;
            stamp = entity.level().getGameTime();
            position();
        }

        void cancel() {
            stop();
        }

        @Override
        public void tick() {
            if (entity.isRemoved() || entity.level().getGameTime() > stamp + 40) {
                stop();
                if (fans.get(id) == this) fans.remove(id);
                return;
            }
            position();
        }
    }
}
