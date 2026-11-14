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

package com.leafia.items.weapon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record AMRifleState(
        int phase,
        int timer,
        int fan,
        double previousRotation,
        double rotation,
        boolean hasSoundId,
        long soundId,
        long firedAt) {
    public static final AMRifleState IDLE =
            new AMRifleState(0, 0, 0, 0, 0, false, 0, Long.MIN_VALUE);
    public static final Codec<AMRifleState> CODEC =
            RecordCodecBuilder.create(
                    i ->
                            i.group(
                                            Codec.intRange(0, 2)
                                                    .fieldOf("phase")
                                                    .forGetter(AMRifleState::phase),
                                            Codec.intRange(0, 201)
                                                    .fieldOf("timer")
                                                    .forGetter(AMRifleState::timer),
                                            Codec.intRange(0, 50)
                                                    .fieldOf("fan")
                                                    .forGetter(AMRifleState::fan),
                                            Codec.DOUBLE
                                                    .fieldOf("previous_rotation")
                                                    .forGetter(AMRifleState::previousRotation),
                                            Codec.DOUBLE
                                                    .fieldOf("rotation")
                                                    .forGetter(AMRifleState::rotation),
                                            Codec.BOOL
                                                    .fieldOf("has_sound_id")
                                                    .forGetter(AMRifleState::hasSoundId),
                                            Codec.LONG
                                                    .fieldOf("sound_id")
                                                    .forGetter(AMRifleState::soundId),
                                            Codec.LONG
                                                    .fieldOf("fired_at")
                                                    .forGetter(AMRifleState::firedAt))
                                    .apply(i, AMRifleState::new));
    public static final StreamCodec<ByteBuf, AMRifleState> STREAM_CODEC =
            new StreamCodec<>() {
                public AMRifleState decode(ByteBuf b) {
                    return new AMRifleState(
                            b.readUnsignedByte(),
                            b.readUnsignedByte(),
                            b.readUnsignedByte(),
                            b.readDouble(),
                            b.readDouble(),
                            b.readBoolean(),
                            b.readLong(),
                            b.readLong());
                }

                public void encode(ByteBuf b, AMRifleState s) {
                    b.writeByte(s.phase);
                    b.writeByte(s.timer);
                    b.writeByte(s.fan);
                    b.writeDouble(s.previousRotation);
                    b.writeDouble(s.rotation);
                    b.writeBoolean(s.hasSoundId);
                    b.writeLong(s.soundId);
                    b.writeLong(s.firedAt);
                }
            };

    public AMRifleState {
        if (phase < 0
                || phase > 2
                || timer < 0
                || timer > 201
                || fan < 0
                || fan > 50
                || !Double.isFinite(previousRotation)
                || !Double.isFinite(rotation))
            throw new IllegalArgumentException("Invalid AM rifle phase/fan state");
    }

    public AMRifleState charging() {
        return new AMRifleState(
                1, timer, fan, previousRotation, rotation, hasSoundId, soundId, firedAt);
    }

    public AMRifleState fired(long time) {
        return new AMRifleState(2, 0, fan, previousRotation, rotation, hasSoundId, soundId, time);
    }

    public AMRifleState cancelCharge() {
        return phase == 1
                ? new AMRifleState(
                        0, timer, fan, previousRotation, rotation, hasSoundId, soundId, firedAt)
                : this;
    }

    public AMRifleState sound(long id) {
        return new AMRifleState(phase, timer, fan, previousRotation, rotation, true, id, firedAt);
    }

    public AMRifleState tick() {
        int p = phase, t = timer, f = fan;
        double prev = previousRotation, rot = rotation;
        if (phase == 2) {
            if (f < 50) f++;
            if (timer > 200) {
                p = 0;
                t = 0;
            } else t++;
        } else if (f > 0) f--;
        if (f > 0) {
            double next = rotation + 360 / 20D * (f / 50D), sub = next >= 360 ? 360 : 0;
            prev = rotation - sub;
            rot = next - sub;
        } else prev = rot;
        return new AMRifleState(p, t, f, prev, rot, hasSoundId, soundId, firedAt);
    }

    public AMRifleState frozen() {
        if (previousRotation == rotation) return this;
        return new AMRifleState(
                phase, timer, fan, rotation, rotation, hasSoundId, soundId, firedAt);
    }

    public AMRifleState baseline() {
        return new AMRifleState(0, 0, 0, 0, 0, hasSoundId, soundId, Long.MIN_VALUE);
    }

    public float pitch() {
        return (fan - 10) / 40F * 1.5F + .5F;
    }

    public float volume() {
        return .35F * pitch();
    }

    public float angle(float partial) {
        return (float) (previousRotation + (rotation - previousRotation) * partial);
    }
}
