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

package com.leafia.items.machine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record LeafiaFuelState(
        double heat,
        double depletion,
        boolean melting,
        int generosityTimer,
        int spillage,
        double decay,
        double incoming,
        double cooled,
        boolean nuclear) {
    public static final LeafiaFuelState FRESH =
            new LeafiaFuelState(20, 0, false, 90, 0, 0, 0, 0, false);
    public static final Codec<LeafiaFuelState> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            Codec.DOUBLE
                                                    .fieldOf("heat")
                                                    .forGetter(LeafiaFuelState::heat),
                                            Codec.DOUBLE
                                                    .fieldOf("depletion")
                                                    .forGetter(LeafiaFuelState::depletion),
                                            Codec.BOOL
                                                    .fieldOf("melting")
                                                    .forGetter(LeafiaFuelState::melting),
                                            Codec.INT
                                                    .fieldOf("generosity_timer")
                                                    .forGetter(LeafiaFuelState::generosityTimer),
                                            Codec.INT
                                                    .fieldOf("spillage")
                                                    .forGetter(LeafiaFuelState::spillage),
                                            Codec.DOUBLE
                                                    .fieldOf("decay")
                                                    .forGetter(LeafiaFuelState::decay),
                                            Codec.DOUBLE
                                                    .fieldOf("incoming")
                                                    .forGetter(LeafiaFuelState::incoming),
                                            Codec.DOUBLE
                                                    .fieldOf("cooled")
                                                    .forGetter(LeafiaFuelState::cooled),
                                            Codec.BOOL
                                                    .fieldOf("nuclear")
                                                    .forGetter(LeafiaFuelState::nuclear))
                                    .apply(instance, LeafiaFuelState::new));
    public static final StreamCodec<ByteBuf, LeafiaFuelState> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE,
                    LeafiaFuelState::heat,
                    ByteBufCodecs.DOUBLE,
                    LeafiaFuelState::depletion,
                    ByteBufCodecs.BOOL,
                    LeafiaFuelState::melting,
                    ByteBufCodecs.VAR_INT,
                    LeafiaFuelState::generosityTimer,
                    ByteBufCodecs.VAR_INT,
                    LeafiaFuelState::spillage,
                    ByteBufCodecs.DOUBLE,
                    LeafiaFuelState::decay,
                    ByteBufCodecs.DOUBLE,
                    LeafiaFuelState::incoming,
                    ByteBufCodecs.DOUBLE,
                    LeafiaFuelState::cooled,
                    ByteBufCodecs.BOOL,
                    LeafiaFuelState::nuclear,
                    LeafiaFuelState::new);

    public LeafiaFuelState withHeat(double heat) {
        return new LeafiaFuelState(
                heat,
                depletion,
                melting,
                generosityTimer,
                spillage,
                decay,
                incoming,
                cooled,
                nuclear);
    }

    public LeafiaFuelState resetDepletion() {
        return new LeafiaFuelState(
                heat, 0, melting, generosityTimer, spillage, decay, incoming, cooled, nuclear);
    }
}
