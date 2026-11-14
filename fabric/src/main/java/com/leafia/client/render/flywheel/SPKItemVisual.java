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

import com.hbm.client.render.MeshItemRenderer;
import com.hbm.client.render.flywheel.MeshItemVisual;
import com.hbm.util.GameTime;
import com.leafia.client.render.SPKBeamVisual;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualEmbedding;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class SPKItemVisual implements ItemStackVisual {
    private final VisualEmbedding embedding;
    private final MeshItemVisual mesh;
    private final SPKBeamVisual[] beams = new SPKBeamVisual[4];
    private final Matrix4f pose = new Matrix4f();
    private final Matrix4f beam = new Matrix4f();
    private final Matrix4f identity = new Matrix4f();
    private final Matrix3f normal = new Matrix3f();

    public SPKItemVisual(VisualizationContext context, MeshItemRenderer renderer) {
        embedding = context.createEmbedding(BlockPos.ZERO);
        mesh = new MeshItemVisual(embedding, renderer, 0);
        for (int index = 0; index < beams.length; index++)
            beams[index] = new SPKBeamVisual(embedding);
    }

    @Override
    public boolean update(ItemStack stack) {
        return true;
    }

    @Override
    public void beginFrame(Matrix4fc parent, int light, int overlay, float partialTick) {
        pose.set(parent).scale(.5F);
        embedding.transforms(pose, pose.normal(normal));
        mesh.beginFrame(identity, light, overlay, partialTick);
        int index = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Vec3 look = Vec3.atLowerCornerOf(direction.getUnitVec3i());
            beam.identity().translate((float) (look.x * 3 / 16D), 0, (float) (look.z * 3 / 16D));
            beams[index++].update(
                    beam, direction, 5 / 16D, 1, (int) (GameTime.ticks() % 1000), false);
        }
    }

    @Override
    public void hide() {
        mesh.hide();
        for (SPKBeamVisual beam : beams) beam.hide();
    }

    @Override
    public void delete() {
        mesh.delete();
        for (SPKBeamVisual beam : beams) beam.delete();
        embedding.delete();
    }
}
