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

import com.hbm.client.render.BeamRenderTypes;
import com.hbm.client.render.MeshItemRenderer;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.util.GameTime;
import com.leafia.client.render.flywheel.SPKItemVisual;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

final class SPKItemRenderer implements SpecialModelRenderer<Void>, ItemVisuals.Factory<Void> {
    private final MeshItemRenderer mesh;
    private final SPKBeamPath path = new SPKBeamPath();

    SPKItemRenderer(MeshItemRenderer mesh) {
        this.mesh = mesh;
    }

    @Override
    public @Nullable Void extractArgument(ItemStack stack) {
        return null;
    }

    @Override
    public void submit(
            @Nullable Void argument,
            PoseStack pose,
            SubmitNodeCollector collector,
            int light,
            int overlay,
            boolean foil,
            int outline) {
        pose.pushPose();
        pose.scale(.5F, .5F, .5F);
        mesh.submit(null, pose, collector, light, overlay, foil, outline);
        int seed = (int) (GameTime.ticks() % 1000);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Vec3 look = Vec3.atLowerCornerOf(direction.getUnitVec3i());
            pose.pushPose();
            pose.translate(look.x * 3 / 16D, 0, look.z * 3 / 16D);
            pose.mulPose((Quaternionfc) Axis.YP.rotationDegrees(180));
            pose.mulPose(
                    (Quaternionfc)
                            Axis.YP.rotationDegrees(
                                    (float) Math.toDegrees(Math.atan2(look.x, look.z))));
            pose.mulPose((Quaternionfc) Axis.XP.rotationDegrees(-90));
            collector.submitCustomGeometry(
                    pose,
                    BeamRenderTypes.ADDITIVE,
                    (matrix, buffer) -> {
                        path.update(5 / 16D, 1, seed, false);
                        path.write(matrix, buffer);
                    });
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        float horizontal = (.5F + 1 / 16F + .666F / 16F) * .5F;
        float height = 5 / 64F;
        for (int x = -1; x <= 1; x += 2)
            for (int y = -1; y <= 1; y += 2)
                for (int z = -1; z <= 1; z += 2)
                    output.accept(new Vector3f(x * horizontal, y * height, z * horizontal));
    }

    @Override
    public ItemStackVisual createVisual(
            VisualizationContext context,
            @Nullable Void argument,
            ItemStack stack,
            ItemDisplayContext display,
            @Nullable ItemOwner owner) {
        return new SPKItemVisual(context, mesh);
    }
}
