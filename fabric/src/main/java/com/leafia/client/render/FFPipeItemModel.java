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
import com.leafia.blocks.network.FFDuctStandardBlock;
import com.leafia.client.model.FFPipeModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record FFPipeItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final Identifier TYPE = Identifier.parse("leafia:ff_pipe");
    public static final MapCodec<FFPipeItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(FFPipeItemModel::new, FFPipeItemModel::base);
    public static final String[] BASES = {
        "hbm:block/fluid_pipe",
        "leafia:models/leafia/lftr/pipe_silver",
        "hbm:block/fluid_pipe_colored"
    };
    public static final String[] OVERLAYS = {
        "hbm:block/fluid_pipe_overlay",
        "leafia:models/leafia/lftr/pipe_silver_overlay",
        "leafia:models/leafia/lftr/pipe_colored_overlay"
    };

    private static Identifier texture(String sprite) {
        var id = Identifier.parse(sprite);
        return id.withPath(path -> "textures/" + path + ".png");
    }

    public static int style(ItemStack stack) {
        return Objects.requireNonNull(
                stack.getOrDefault(
                                DataComponents.BLOCK_STATE,
                                BlockItemStateProperties.EMPTY.with(FFDuctStandardBlock.STYLE, 0))
                        .get(FFDuctStandardBlock.STYLE),
                "FF pipe item has an invalid style");
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        return new DynamicSpecialWrapper<>(
                new Draw(Meshes.load(FFPipeModel.MESH)),
                (stack, display, owner) -> style(stack),
                false,
                DynamicSpecialWrapper.properties(context, base),
                FFPipeItemFrames.local(),
                transformation);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    private static final class Draw
            implements SpecialModelRenderer<Integer>, ItemVisuals.Factory<Integer> {
        private final HFRWavefrontObject mesh;
        private final int[] parts;
        private final Identifier[][] textures = new Identifier[3][2];
        private final RenderType[][] types = new RenderType[3][2];
        private final float[] bounds;

        Draw(HFRWavefrontObject mesh) {
            this.mesh = mesh;
            parts = mesh.partIds(List.of("pX", "nX", "pZ", "nZ"));
            bounds = mesh.boundsOfParts(parts);
            for (int style = 0; style < 3; style++) {
                textures[style][0] = texture(BASES[style]);
                textures[style][1] = texture(OVERLAYS[style]);
                for (int pass = 0; pass < 2; pass++)
                    types[style][pass] = RenderTypes.entityCutoutCull(textures[style][pass]);
            }
        }

        @Override
        public Integer extractArgument(ItemStack stack) {
            return style(stack);
        }

        @Override
        public void submit(
                @Nullable Integer style,
                PoseStack pose,
                SubmitNodeCollector collector,
                int light,
                int overlay,
                boolean foil,
                int outline) {
            int index = style == null ? 0 : style;
            for (int part : parts)
                for (int pass = 0; pass < 2; pass++)
                    collector.submitCustomGeometry(
                            pose,
                            types[index][pass],
                            (frame, vertices) -> mesh.renderPart(frame, vertices, light, -1, part));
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
                @Nullable Integer style,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, this, style == null ? 0 : style);
        }
    }

    private static final class Visual extends HbmItemVisual {
        private final TransformedInstance[] parts;

        Visual(VisualizationContext context, Draw draw, int style) {
            super(context);
            parts = new TransformedInstance[draw.parts.length * 2];
            for (int i = 0; i < draw.parts.length; i++)
                for (int pass = 0; pass < 2; pass++)
                    parts[i * 2 + pass] =
                            transformed(
                                    ItemMaterials.part(
                                            draw.mesh,
                                            draw.parts[i],
                                            ItemMaterials.cutout(
                                                    draw.textures[style][pass], true)));
        }

        @Override
        protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
            for (var part : parts) write(part, pose, -1, light, overlay);
        }
    }
}
