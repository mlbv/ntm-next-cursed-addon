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

package com.leafia.client.render;

import com.hbm.client.model.Meshes;
import com.hbm.render.loader.HFRWavefrontObject;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.resources.Identifier;

public final class CrimsonDoorMeshes {
    private static final RendererReloadCache<Boolean, HFRWavefrontObject> MESHES =
            new RendererReloadCache<>(
                    large ->
                            Meshes.load(
                                    Identifier.parse(
                                            large
                                                    ? "leafia:models/leafia/doors/crimdoorlarge.obj"
                                                    : "leafia:models/leafia/doors/crimdoorsmall.obj")));
    public static final Identifier SOLID = Identifier.parse("leafia:textures/solid.png");

    private CrimsonDoorMeshes() {}

    public static HFRWavefrontObject mesh(boolean large) {
        return MESHES.get(large);
    }
}
