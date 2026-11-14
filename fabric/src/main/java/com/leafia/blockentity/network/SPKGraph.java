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

package com.leafia.blockentity.network;

import com.hbm.uninos.graph.GraphProvider;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

public final class SPKGraph {
    public static final LevelNodeGraph.Kind<Unit> TYPE =
            CursedGraphKinds.kind(new Provider(), "spk_graph");

    private SPKGraph() {}

    public static void register() {}

    public static LevelNodeGraph<Unit> get(ServerLevel level) {
        return LevelNodeGraph.getOrCreate(level, TYPE);
    }

    private static final class Provider implements GraphProvider<Unit> {
        @Override
        public boolean dataCompatible(Unit first, Unit second) {
            return DfcRuntimeData.enabled();
        }

        @Override
        public Codec<List<Unit>> dataTableCodec() {
            return MapCodec.unit(Unit.INSTANCE).codec().listOf();
        }
    }
}
