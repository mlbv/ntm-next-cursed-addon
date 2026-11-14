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
import com.hbm.client.render.WorldRenderPipeline;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.client.render.flywheel.DfcItemVisual;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class DfcItemRenderer
        implements SpecialModelRenderer<Void>, ItemVisuals.Factory<Void> {
    public record Part(int index, Matrix4f pose, int color, boolean glass) {}

    public final DfcModelParts.Kind kind;
    public final HFRWavefrontObject mesh;
    public final List<Part> parts;

    DfcItemRenderer(DfcModelParts.Kind kind) {
        this.kind = kind;
        mesh = Meshes.load(kind.mesh);
        var parts = new ArrayList<Part>();
        add(parts, "Core", new Matrix4f(), -1, false);
        if (kind == DfcModelParts.Kind.REINFORCED) add(parts, "Fan", new Matrix4f(), -1, false);
        if (kind == DfcModelParts.Kind.STABILIZER) add(parts, "Glass", new Matrix4f(), -1, true);
        if (kind == DfcModelParts.Kind.PULSER)
            add(parts, "Neon", new Matrix4f(), 0xFF000000, false);
        if (kind != DfcModelParts.Kind.EMITTER
                && kind != DfcModelParts.Kind.CREATIVE
                && kind != DfcModelParts.Kind.EXCHANGER)
            for (int i = 0; i < 4; i++) {
                add(
                        parts,
                        "Arm",
                        new Matrix4f().rotateZ((float) Math.toRadians(90 * i)),
                        -1,
                        false);
                if (kind == DfcModelParts.Kind.PULSER)
                    add(
                            parts,
                            "ArmLaser",
                            new Matrix4f().rotateZ((float) Math.toRadians(90 * (i + 1))),
                            -1,
                            false);
            }
        var frame = new Matrix4f();
        add(parts, "Frame", new Matrix4f(frame), -1, false);
        frame.rotateY((float) Math.PI / 2);
        add(parts, "Frame", new Matrix4f(frame), -1, false);
        frame.rotateY(-(float) Math.PI);
        add(parts, "Frame", new Matrix4f(frame), -1, false);
        frame.rotateY((float) Math.PI / 2).rotateX((float) Math.PI / 2);
        add(parts, "Frame", new Matrix4f(frame), -1, false);
        frame.rotateX(-(float) Math.PI);
        add(parts, "Frame", new Matrix4f(frame), -1, false);
        this.parts = List.copyOf(parts);
    }

    private void add(List<Part> into, String name, Matrix4f pose, int color, boolean glass) {
        into.add(new Part(mesh.partId(name), pose, color, glass));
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
        for (Part part : parts) {
            pose.pushPose();
            pose.mulPose(part.pose());
            collector.submitCustomGeometry(
                    pose,
                    part.glass()
                            ? DfcRenderTypes.glass(kind.textureFile())
                            : WorldRenderPipeline.oneSidedCutout(kind.textureFile()),
                    (matrix, buffer) ->
                            mesh.renderPart(matrix, buffer, light, part.color(), part.index()));
            pose.popPose();
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (Part part : parts) {
            float[] bounds = mesh.groups[part.index()].bounds();
            for (int corner = 0; corner < 8; corner++) {
                var vector =
                        new Vector3f(
                                bounds[(corner & 1) == 0 ? 0 : 3],
                                bounds[(corner & 2) == 0 ? 1 : 4],
                                bounds[(corner & 4) == 0 ? 2 : 5]);
                part.pose().transformPosition(vector);
                output.accept(vector);
            }
        }
    }

    @Override
    public ItemStackVisual createVisual(
            VisualizationContext context,
            @Nullable Void argument,
            ItemStack stack,
            ItemDisplayContext display,
            @Nullable ItemOwner owner) {
        return new DfcItemVisual(context, this);
    }
}
