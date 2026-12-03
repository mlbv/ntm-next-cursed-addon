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
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

public final class OilyCoalPlacement implements PlacementModifier {
    public static final OilyCoalPlacement INSTANCE = new OilyCoalPlacement();
    public static final MapCodec<OilyCoalPlacement> CODEC = MapCodec.unit(INSTANCE);

    private OilyCoalPlacement() {}

    public static void register() {
        Registrar.registerPlacementModifierType("leafia:oily_coal_overworld", CODEC);
    }

    @Override
    public void modify(
            PlacementContext context,
            RandomSource random,
            BlockPos origin,
            Consumer<BlockPos> output) {
        if (context.getLevel().getLevel().dimension() == Level.OVERWORLD) output.accept(origin);
    }

    @Override
    public MapCodec<OilyCoalPlacement> codec() {
        return CODEC;
    }
}
