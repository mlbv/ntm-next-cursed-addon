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

package com.leafia.blockentity.machine.elevator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record ElevatorRadioData(int up, int down, int idle) {
    public enum Track {
        LOCAL_FORECAST,
        ELEVATOR_JAM
    }

    public static final ElevatorRadioData SILENT = new ElevatorRadioData(-1, -1, -1);
    private static final Codec<Integer> TRACK = Codec.intRange(-1, Track.values().length - 1);
    public static final Codec<ElevatorRadioData> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            TRACK.fieldOf("up").forGetter(ElevatorRadioData::up),
                                            TRACK.fieldOf("down")
                                                    .forGetter(ElevatorRadioData::down),
                                            TRACK.fieldOf("idle")
                                                    .forGetter(ElevatorRadioData::idle))
                                    .apply(instance, ElevatorRadioData::new));
    public static final StreamCodec<ByteBuf, ElevatorRadioData> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public ElevatorRadioData decode(ByteBuf input) {
                    return new ElevatorRadioData(
                            input.readByte(), input.readByte(), input.readByte());
                }

                @Override
                public void encode(ByteBuf output, ElevatorRadioData value) {
                    output.writeByte(value.up);
                    output.writeByte(value.down);
                    output.writeByte(value.idle);
                }
            };

    public ElevatorRadioData {
        check(up);
        check(down);
        check(idle);
    }

    private static void check(int track) {
        if (track < -1 || track >= Track.values().length)
            throw new IllegalArgumentException("Invalid elevator radio track " + track);
    }

    public int forDirection(int direction) {
        return switch (direction) {
            case 0 -> up;
            case 1 -> down;
            case 2 -> idle;
            default ->
                    throw new IllegalArgumentException(
                            "Invalid elevator music direction " + direction);
        };
    }

    public ElevatorRadioData with(int direction, int track) {
        return switch (direction) {
            case 0 -> new ElevatorRadioData(track, down, idle);
            case 1 -> new ElevatorRadioData(up, track, idle);
            case 2 -> new ElevatorRadioData(up, down, track);
            default ->
                    throw new IllegalArgumentException(
                            "Invalid elevator music direction " + direction);
        };
    }
}
