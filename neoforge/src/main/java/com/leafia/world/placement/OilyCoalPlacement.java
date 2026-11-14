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

package com.leafia.world.placement;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

public final class OilyCoalPlacement extends PlacementModifier {
    public static final OilyCoalPlacement INSTANCE = new OilyCoalPlacement();
    public static final MapCodec<OilyCoalPlacement> CODEC = MapCodec.unit(INSTANCE);
    private static RegistryHandle<PlacementModifierType<OilyCoalPlacement>> type;

    private OilyCoalPlacement() {}

    public static void register() {
        type = Registrar.registerPlacementModifierType("leafia:oily_coal_overworld", CODEC);
    }

    @Override
    public Stream<BlockPos> getPositions(
            PlacementContext context, RandomSource random, BlockPos origin) {
        return context.getLevel().getLevel().dimension() == Level.OVERWORLD
                ? Stream.of(origin)
                : Stream.empty();
    }

    @Override
    public PlacementModifierType<?> type() {
        return type.get();
    }
}
