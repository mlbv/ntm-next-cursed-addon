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
import com.leafia.Cursed;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class CursedGraphKinds {
    private CursedGraphKinds() {}

    public static <D> LevelNodeGraph.Kind<D> kind(GraphProvider<D> provider, String path) {
        var kinds = LevelNodeGraph.KINDS;
        LevelNodeGraph.Kind<D> kind =
                new LevelNodeGraph.Kind<>(
                        kinds.size(),
                        new SavedDataType<>(
                                Identifier.fromNamespaceAndPath(Cursed.MOD_ID, path),
                                () -> new LevelNodeGraph<>(provider),
                                LevelNodeGraph.codec(provider),
                                null));
        kinds.add(kind);
        return kind;
    }
}
