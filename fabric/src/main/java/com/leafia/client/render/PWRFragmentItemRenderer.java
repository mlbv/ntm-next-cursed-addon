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
import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.ItemMaterials;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.blockentity.machine.pwr.PWRDebrisOrigin;
import com.leafia.items.CursedDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.RetexturedMesh;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class PWRFragmentItemRenderer
        implements SpecialModelRenderer<PWRDebrisOrigin>, ItemVisuals.Factory<PWRDebrisOrigin> {
    private final HFRWavefrontObject mesh;

    public PWRFragmentItemRenderer(Identifier source) {
        mesh = Meshes.flatShaded(Meshes.load(source));
    }

    @Override
    public @Nullable PWRDebrisOrigin extractArgument(ItemStack stack) {
        return stack.get(CursedDataComponents.ORIGIN.get());
    }

    @Override
    public void submit(
            @Nullable PWRDebrisOrigin origin,
            PoseStack pose,
            SubmitNodeCollector collector,
            int light,
            int overlay,
            boolean foil,
            int outline) {
        if (origin == null) return;
        var skin = PWRWreckSkins.get(origin.state());
        collector.submitCustomGeometry(
                pose,
                RenderTypes.entityCutoutCull(skin.texture(null, false)),
                (matrix, buffer) -> mesh.render(matrix, skin.wrap(null, false, buffer), light, -1));
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        float[] bounds = mesh.getExtents();
        for (int corner = 0; corner < 8; corner++)
            output.accept(
                    new Vector3f(
                            bounds[(corner & 1) == 0 ? 0 : 3],
                            bounds[(corner & 2) == 0 ? 1 : 4],
                            bounds[(corner & 4) == 0 ? 2 : 5]));
    }

    @Override
    public ItemStackVisual createVisual(
            VisualizationContext context,
            @Nullable PWRDebrisOrigin origin,
            ItemStack stack,
            ItemDisplayContext display,
            @Nullable ItemOwner owner) {
        return new Visual(context, mesh, origin);
    }

    private static final class Visual extends HbmItemVisual {
        private final @Nullable PWRDebrisOrigin origin;
        private final TransformedInstance[] parts;

        Visual(
                VisualizationContext context,
                HFRWavefrontObject mesh,
                @Nullable PWRDebrisOrigin origin) {
            super(context);
            this.origin = origin;
            parts = new TransformedInstance[origin == null ? 0 : mesh.groups.length];
            if (origin != null) {
                var skin = PWRWreckSkins.get(origin.state());
                var sprite = skin.material(null).sprite();
                var material = ItemMaterials.cutout(skin.texture(null, false), true);
                for (int part = 0; part < parts.length; part++)
                    parts[part] =
                            transformed(
                                    sprite.isAnimated()
                                            ? new SingleMeshModel(
                                                    new RetexturedMesh(
                                                            PackedQuadMesh.of(mesh, part), sprite),
                                                    material)
                                            : ItemMaterials.part(mesh, part, material));
            }
        }

        @Override
        public boolean update(ItemStack stack) {
            return Objects.equals(origin, stack.get(CursedDataComponents.ORIGIN.get()));
        }

        @Override
        protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
            for (var part : parts) write(part, pose, -1, light, overlay);
        }
    }
}
