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

package com.leafia.entity.effect;

import com.hbm.config.FalloutConfigJSON.FalloutEntry;
import com.hbm.config.FalloutConfigJSON.WeightedState;
import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.leafia.blocks.generic.CursedDigammitite;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class DigammaFallout {
    public static final TagKey<Block> TRANSFORMABLE =
            TagKey.create(Registries.BLOCK, Identifier.parse("leafia:digamma_transformable"));

    public interface Producer {
        void leafia$digammaFallout();
    }

    private DigammaFallout() {}

    public static void apply(NukeExplosionMK5Entity explosion) {
        ((com.leafia.entity.effect.DigammaFallout.Producer) (explosion)).leafia$digammaFallout();
    }

    public static void register() {}

    public static List<FalloutEntry> rules(ServerLevel server) {
        var targets =
                server.registryAccess().lookupOrThrow(Registries.BLOCK).getOrThrow(TRANSFORMABLE);
        var output = new ArrayList<FalloutEntry>();
        for (int i = 1; i <= 6; i++) {
            var state = CursedDigammitite.state(6 - i);
            output.add(
                    new FalloutEntry(
                            Optional.of(targets),
                            Optional.empty(),
                            true,
                            true,
                            List.of(new WeightedState(state, 1)),
                            List.of(),
                            1,
                            0,
                            i * 7.5,
                            .9,
                            List.of()));
        }
        return List.copyOf(output);
    }
}
