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
import com.hbm.client.render.BobbleFigures;
import com.hbm.client.render.BobbleRenderer;
import com.leafia.blocks.machine.pwr.PWRBobbleContent;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.resources.Identifier;

public final class PWRBobbleFigure {
    private static final RendererReloadCache<Boolean, BobbleRenderer.Body> BODY =
            new RendererReloadCache<>(
                    ignored -> {
                        var mesh =
                                Meshes.load(Identifier.parse("leafia:models/trinkets/leafia.obj"));
                        return new BobbleRenderer.Body(mesh, mesh.partId("thislooksbad"));
                    });

    private PWRBobbleFigure() {}

    public static void register() {
        BobbleFigures.register(
                PWRBobbleContent.Kind.LEAFIA,
                new BobbleRenderer.Figure(
                        Identifier.parse("leafia:textures/models/trinkets/leafia.png"),
                        BobbleFigures.NO_POSE,
                        () -> BODY.get(true)));
    }
}
