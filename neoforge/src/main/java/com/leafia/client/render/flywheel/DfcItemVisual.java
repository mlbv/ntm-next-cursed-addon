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

package com.leafia.client.render.flywheel;

import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.ItemMaterials;
import com.leafia.client.render.DfcItemRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class DfcItemVisual extends HbmItemVisual {
    private final DfcItemRenderer renderer;
    private final List<TransformedInstance> parts = new ArrayList<>();
    private final Matrix4f world = new Matrix4f();

    public DfcItemVisual(VisualizationContext context, DfcItemRenderer renderer) {
        super(context);
        this.renderer = renderer;
        for (var part : renderer.parts) {
            var material =
                    part.glass()
                            ? ItemMaterials.translucent(renderer.kind.textureFile())
                            : ItemMaterials.cutout(renderer.kind.textureFile(), false);
            parts.add(transformed(ItemMaterials.part(renderer.mesh, part.index(), material)));
        }
    }

    @Override
    public boolean update(ItemStack stack) {
        return true;
    }

    @Override
    protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
        for (int i = 0; i < parts.size(); i++) {
            var part = renderer.parts.get(i);
            write(parts.get(i), world.set(pose).mul(part.pose()), part.color(), light);
        }
    }
}
