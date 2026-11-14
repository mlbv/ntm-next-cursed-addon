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

import com.leafia.packet.AMRifleFanPayload;
import com.leafia.sound.CursedSounds;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public final class AMRifleAudio {
    private static final Long2ObjectOpenHashMap<Fan> FANS = new Long2ObjectOpenHashMap<>();

    private AMRifleAudio() {}

    public static void receive(AMRifleFanPayload message) {
        if (message.volume == 0) {
            var fan = FANS.remove(message.soundId);
            if (fan != null) fan.cancel();
            return;
        }
        var client = Minecraft.getInstance();
        if (client.level == null) return;
        var entity = client.level.getEntity(message.entityId);
        if (entity == null) return;
        var fan = FANS.get(message.soundId);
        if (fan != null && (fan.entity != entity || fan.level != client.level || fan.isStopped())) {
            fan.cancel();
            FANS.remove(message.soundId);
            fan = null;
        }
        if (fan == null) {
            fan = new Fan(client.level, entity, message.soundId);
            FANS.put(message.soundId, fan);
        }
        fan.refresh(message);
        if (!client.getSoundManager().isActive(fan)) client.getSoundManager().play(fan);
    }

    public static void clear() {
        for (var fan : FANS.values()) fan.cancel();
        FANS.clear();
    }

    private static final class Fan extends AbstractTickableSoundInstance {
        private final ClientLevel level;
        private final Entity entity;
        private final long id;
        private long stamp;

        Fan(ClientLevel level, Entity entity, long id) {
            super(CursedSounds.FAN.get(), SoundSource.PLAYERS, RandomSource.create());
            this.level = level;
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
            stamp = level.getGameTime();
            position();
        }

        void cancel() {
            stop();
        }

        @Override
        public void tick() {
            if (Minecraft.getInstance().level != level
                    || entity.isRemoved()
                    || level.getGameTime() > stamp + 40) {
                stop();
                if (FANS.get(id) == this) FANS.remove(id);
                return;
            }
            position();
        }
    }
}
