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

package com.leafia.particle;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record TurbineSteamOptions(int distance) implements ParticleOptions {
    private static final MapCodec<TurbineSteamOptions> CODEC =
            Codec.intRange(0, 300)
                    .fieldOf("distance")
                    .xmap(TurbineSteamOptions::new, TurbineSteamOptions::distance);
    private static final StreamCodec<RegistryFriendlyByteBuf, TurbineSteamOptions> STREAM =
            StreamCodec.of(
                    (output, value) -> output.writeVarInt(value.distance),
                    input -> new TurbineSteamOptions(input.readVarInt()));
    public static final RegistryHandle<ParticleType<TurbineSteamOptions>> TYPE =
            Registrar.registerParticleType(
                    "leafia:modular_turbine_steam",
                    () ->
                            new ParticleType<>(false) {
                                @Override
                                public MapCodec<TurbineSteamOptions> codec() {
                                    return CODEC;
                                }

                                @Override
                                public StreamCodec<
                                                ? super RegistryFriendlyByteBuf,
                                                TurbineSteamOptions>
                                        streamCodec() {
                                    return STREAM;
                                }
                            });

    public TurbineSteamOptions {
        if (distance < 0 || distance > 300)
            throw new IllegalArgumentException("Invalid turbine steam travel distance " + distance);
    }

    @Override
    public ParticleType<?> getType() {
        return TYPE.get();
    }

    public static void register() {}
}
