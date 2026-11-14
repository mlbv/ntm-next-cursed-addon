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

import com.hbm.client.render.DynamicSpecialWrapper;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.Materials;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record SolBlasterItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<SolBlasterItemModel> MAP_CODEC =
            Identifier.CODEC
                    .fieldOf("base")
                    .xmap(SolBlasterItemModel::new, SolBlasterItemModel::base);
    private static final String[] PARTS = {
        "Base",
        "Frame",
        "Door",
        "DoorAlt",
        "Handle",
        "Containment",
        "ContainmentInside",
        "Stain",
        "SolidBlack",
        "Hemisphere",
        "Tower",
        "Charge1",
        "Charge2",
        "Charge3",
        "Charge4"
    };

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var mesh = SolBlasterMeshes.parts().mesh();
        int[] ids = new int[PARTS.length];
        Model[] models = new Model[PARTS.length];
        for (int i = 0; i < PARTS.length; i++) {
            String part = PARTS[i];
            ids[i] = mesh.partId(part);
            var material =
                    part.equals("Stain")
                            ? SimpleMaterial.builderOf(Materials.TRANSLUCENT)
                                    .texture(SolBlasterMeshes.STAIN)
                                    .mipmap(false)
                                    .cutout(CutoutShaders.ONE_TENTH)
                                    .light(LightShaders.SMOOTH)
                                    .ambientOcclusion(false)
                                    .cardinalLightingMode(CardinalLightingMode.CHUNK)
                                    .transparency(Transparency.ORDER_INDEPENDENT)
                                    .writeMask(WriteMask.COLOR)
                                    .backfaceCulling(true)
                                    .build()
                            : MeshPart.litCutout(SolBlasterMeshes.texture(part));
            models[i] = MeshPart.obj(mesh.groups[ids[i]], true, material).model();
        }
        var draw = new Draw(mesh, ids, models);
        return new DynamicSpecialWrapper<>(
                draw,
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(7, -.15, new Matrix4f().scaling(.5F)),
                transform);
    }

    @Override
    public MapCodec<SolBlasterItemModel> type() {
        return MAP_CODEC;
    }

    private record Draw(HFRWavefrontObject mesh, int[] ids, Model[] models)
            implements SpecialModelRenderer<Void>, ItemVisuals.Factory<Void> {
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
            for (int i = 0; i < ids.length; i++) {
                int id = ids[i], color = i == 8 ? 0xff000000 : -1;
                var type =
                        i == 9 || i == 10
                                ? SolBlasterRenderTypes.material()
                                : i == 7
                                        ? RenderTypes.entityTranslucentCullItemTarget(
                                                SolBlasterMeshes.STAIN)
                                        : RenderTypes.entityCutoutCull(
                                                SolBlasterMeshes.texture(PARTS[i]));
                collector.submitCustomGeometry(
                        pose,
                        type,
                        (matrix, buffer) -> mesh.renderPart(matrix, buffer, light, color, id));
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            float[] bounds = mesh.boundsOfParts(ids);
            for (int x = 0; x < 2; x++)
                for (int y = 0; y < 2; y++)
                    for (int z = 0; z < 2; z++)
                        output.accept(
                                new Vector3f(bounds[x * 3], bounds[y * 3 + 1], bounds[z * 3 + 2]));
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Void argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, models);
        }
    }

    private static final class Visual implements ItemStackVisual {
        private final TransformedInstance[] ordinary = new TransformedInstance[PARTS.length];
        private final SourceFloatTintInstance[] metal = new SourceFloatTintInstance[2];

        private Visual(VisualizationContext context, Model[] models) {
            for (int i = 0; i < PARTS.length; i++)
                if (i == 9 || i == 10)
                    metal[i - 9] =
                            context.instancerProvider()
                                    .instancer(SourceFloatTintInstance.TYPE, models[i])
                                    .createInstance();
                else
                    ordinary[i] =
                            context.instancerProvider()
                                    .instancer(InstanceTypes.TRANSFORMED, models[i])
                                    .createInstance();
        }

        @Override
        public boolean update(ItemStack stack) {
            return true;
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            for (int i = 0; i < ordinary.length; i++)
                if (ordinary[i] != null) {
                    ordinary[i].setVisible(true);
                    ordinary[i]
                            .setTransform(parent)
                            .overlay(overlay)
                            .light(light)
                            .colorArgb(i == 8 ? 0xff000000 : -1)
                            .setChanged();
                }
            for (var instance : metal) {
                instance.setTransform(parent)
                        .light(light)
                        .color(
                                SolBlasterMotion.RED,
                                SolBlasterMotion.GREEN,
                                SolBlasterMotion.BLUE,
                                1);
                instance.setVisible(true);
                instance.setChanged();
            }
        }

        @Override
        public void hide() {
            for (var instance : ordinary) if (instance != null) instance.setVisible(false);
            for (var instance : metal) instance.setVisible(false);
        }

        @Override
        public void delete() {
            for (var instance : ordinary) if (instance != null) instance.delete();
            for (var instance : metal) instance.delete();
        }
    }
}
