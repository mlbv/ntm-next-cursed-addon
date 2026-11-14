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
import com.hbm.client.render.DynamicSpecialWrapper;
import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.ItemMaterials;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.client.model.FFUtilityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.rendertype.RenderType;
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

public record FFUtilityItemModel(Identifier base, boolean pump) implements ItemModel.Unbaked {
    public static final Identifier TYPE = Identifier.parse("leafia:ff_utility");
    public static final MapCodec<FFUtilityItemModel> MAP_CODEC =
            RecordCodecBuilder.mapCodec(
                    i ->
                            i.group(
                                            Identifier.CODEC
                                                    .fieldOf("base")
                                                    .forGetter(FFUtilityItemModel::base),
                                            Codec.BOOL
                                                    .fieldOf("pump")
                                                    .forGetter(FFUtilityItemModel::pump))
                                    .apply(i, FFUtilityItemModel::new));
    static final Identifier
            FF = Identifier.parse("leafia:textures/models/leafia/lftr/pipe_silver.png"),
            NTMF = Identifier.parse("hbm:textures/block/fluid_pipe_silver.png"),
            BOX = Identifier.parse("leafia:textures/models/leafia/lftr/pipe_converter.png"),
            ARROW = Identifier.parse("leafia:textures/models/leafia/lftr/pipe_converter_arrow.png");

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        var mesh =
                Meshes.flatShaded(
                        Meshes.load(pump ? FFUtilityModel.PUMP : FFUtilityModel.CONVERTER));
        FFUtilityModel.requireParts(mesh, pump);
        return new DynamicSpecialWrapper<>(
                new Draw(mesh, pump),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(1.5, .175, new Matrix4f().scaling(.5F)),
                transformation);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    private static final class Draw
            implements SpecialModelRenderer<Void>, ItemVisuals.Factory<Void> {
        private final HFRWavefrontObject mesh;
        private final int[] parts;
        private final Identifier[] textures;
        private final RenderType[] types;
        private final float[] bounds;

        Draw(HFRWavefrontObject mesh, boolean pump) {
            this.mesh = mesh;
            int ff = mesh.partId("pZ"), body = mesh.partId(pump ? "Cylinder" : "Cube");
            parts =
                    pump
                            ? new int[] {ff, body, body}
                            : new int[] {ff, mesh.partId("nZ"), body, body};
            textures =
                    pump
                            ? new Identifier[] {FF, BOX, ARROW}
                            : new Identifier[] {FF, NTMF, BOX, ARROW};
            types = new RenderType[textures.length];
            for (int i = 0; i < textures.length; i++)
                types[i] = RenderTypes.entityCutoutCull(textures[i]);
            bounds = mesh.boundsOfParts(parts);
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
            for (int i = 0; i < parts.length; i++) {
                int part = parts[i];
                collector.submitCustomGeometry(
                        pose,
                        types[i],
                        (frame, vertices) -> mesh.renderPart(frame, vertices, light, -1, part));
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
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
            return new Visual(context, this);
        }
    }

    private static final class Visual extends HbmItemVisual {
        private final TransformedInstance[] parts;

        Visual(VisualizationContext context, Draw draw) {
            super(context);
            parts = new TransformedInstance[draw.parts.length];
            for (int i = 0; i < parts.length; i++)
                parts[i] =
                        transformed(
                                ItemMaterials.part(
                                        draw.mesh,
                                        draw.parts[i],
                                        ItemMaterials.cutout(draw.textures[i], true)));
        }

        @Override
        protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
            for (var part : parts) write(part, pose, -1, light, overlay);
        }
    }
}
