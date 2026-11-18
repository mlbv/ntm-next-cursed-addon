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

import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.hbm.client.render.DynamicSpecialWrapper;
import com.hbm.client.render.RenderTextures;
import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.inventory.fluid.HazardSymbol;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.render.util.Vertices;
import com.hbm.util.GameTime;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model.ConfiguredMesh;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.Materials;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.ModelUtil;
import dev.engine_room.flywheel.lib.model.SimpleModel;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.model.baked.BakedModelBufferer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record FuzzyItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final Identifier TYPE = Identifier.parse("leafia:fuzzy_identifier"),
            BODY = Identifier.parse("leafia:fuzzy_identifier_body"),
            BODY_MODEL = Identifier.parse("leafia:item/fuzzy_identifier");
    public static final MapCodec<FuzzyItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(FuzzyItemModel::new, FuzzyItemModel::base);
    private static final int[][]
            BANDS = {{9, 13, 14, 15}, {5, 13, 13, 14}, {7, 13, 12, 13}, {8, 10, 11, 12}},
            CELLS = {{4, 10}, {3, 9}, {5, 9}, {4, 8}};

    public record Argument(Fluid fluid, ItemDisplayContext display) {}

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
        resolver.markDependency(BODY_MODEL);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        var baker = context.blockModelBaker();
        var model = baker.getModel(BODY_MODEL);
        var quads =
                model.bakeTopGeometry(
                                model.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY)
                        .getAll();
        return new DynamicSpecialWrapper<>(
                new Draw(List.copyOf(quads)),
                (stack, display, owner) -> new Argument(FuzzyIdentifierItem.fluid(stack), display),
                true,
                DynamicSpecialWrapper.properties(context, base),
                FuzzyItemFrames.local(),
                transformation);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    public static float alpha(double millis, int band) {
        float phase = Math.floorMod((long) Math.floor(millis) - band * 15, 100) / 200F;
        return 1 - phase * phase * 2;
    }

    public static int color(Fluid fluid) {
        var property = NTMFluidProperties.get(fluid);
        return property == null ? FluidPipeTintData.colorFor(fluid) : property.colorARGB();
    }

    public static int rating(Fluid fluid, int cell) {
        var property = NTMFluidProperties.get(fluid);
        if (property == null) return 0xFF000000;
        float value =
                switch (cell) {
                    case 0 -> property.nfpaFlame() / 4F;
                    case 1 -> property.nfpaHealth() / 4F;
                    case 2 -> property.nfpaReact() / 4F;
                    case 3 -> property.symbol() == HazardSymbol.NONE ? 0 : 1;
                    default ->
                            throw new IllegalArgumentException("Unknown fuzzy rating cell " + cell);
                };
        int channel = Math.clamp((int) ((float) Math.pow(value, .65) * 255), 0, 255);
        return 0xFF000000
                | switch (cell) {
                    case 0 -> channel << 16;
                    case 1 -> channel;
                    case 2 -> channel << 16 | channel << 8;
                    case 3 -> channel << 16 | channel << 8 | channel;
                    default -> throw new IllegalStateException();
                };
    }

    private static float uv(int pixel) {
        return (pixel * 1.5F - 8) / 16;
    }

    private static void nativeQuad(
            VertexConsumer vertices,
            PoseStack.Pose pose,
            int x0,
            int x1,
            int y0,
            int y1,
            float front,
            float back,
            int color,
            float u0,
            float u1,
            float v0,
            float v1) {
        float[] x = {x0 / 16F, x1 / 16F, x1 / 16F, x0 / 16F},
                y = {y0 / 16F, y0 / 16F, y1 / 16F, y1 / 16F},
                u = {u0, u1, u1, u0},
                v = {v0, v0, v1, v1};
        for (int i = 0; i < 4; i++)
            Vertices.emit(vertices, pose, x[i], y[i], front, color, u[i], v[i], 0, 0, 0, 1);
        int[] reverse = {1, 0, 3, 2};
        for (int i : reverse)
            Vertices.emit(vertices, pose, x[i], y[i], back, color, u[i], v[i], 0, 0, 0, -1);
    }

    private static PackedQuadMesh quad(
            int x0,
            int x1,
            int y0,
            int y1,
            float front,
            float back,
            float u0,
            float u1,
            float v0,
            float v1) {
        var mesh = PackedQuadMesh.builder(2);
        float[] x = {x0 / 16F, x1 / 16F, x1 / 16F, x0 / 16F},
                y = {y0 / 16F, y0 / 16F, y1 / 16F, y1 / 16F},
                u = {u0, u1, u1, u0},
                v = {v0, v0, v1, v1};
        mesh.normal(0, 0, 1);
        for (int i = 0; i < 4; i++) mesh.vertex(x[i], y[i], front, u[i], v[i], -1);
        mesh.normal(0, 0, -1);
        int[] reverse = {1, 0, 3, 2};
        for (int i : reverse) mesh.vertex(x[i], y[i], back, u[i], v[i], -1);
        return mesh.build();
    }

    private record Draw(List<BakedQuad> body, ItemQuads itemQuads)
            implements SpecialModelRenderer<Argument>, ItemVisuals.Factory<Argument> {
        private Draw(List<BakedQuad> body) {
            this(body, ItemQuads.split(body));
        }

        @Override
        public @Nullable Argument extractArgument(ItemStack stack) {
            return new Argument(FuzzyIdentifierItem.fluid(stack), ItemDisplayContext.NONE);
        }

        @Override
        public void submit(
                @Nullable Argument argument,
                PoseStack pose,
                SubmitNodeCollector collector,
                int light,
                int overlay,
                boolean foil,
                int outline) {
            var fluid = argument.fluid;
            var sprite = CursedNativeFluidDisplay.still(fluid);
            double time = GameTime.now();
            if (sprite != null) {
                int rgb = color(fluid) & 0xFFFFFF;
                collector.submitCustomGeometry(
                        pose,
                        FuzzyRenderTypes.FLUID,
                        (frame, vertices) -> {
                            for (int band = 0; band < 4; band++) {
                                var rect = BANDS[band];
                                int argb = (int) (alpha(time, band) * 255) << 24 | rgb;
                                nativeQuad(
                                        vertices,
                                        frame,
                                        rect[0],
                                        rect[1],
                                        rect[2],
                                        rect[3],
                                        .5F,
                                        .5F,
                                        argb,
                                        sprite.getU(uv(rect[0])),
                                        sprite.getU(uv(rect[1])),
                                        sprite.getV(uv(rect[2])),
                                        sprite.getV(uv(rect[3])));
                            }
                        });
            }
            collector.submitCustomGeometry(
                    pose,
                    FuzzyRenderTypes.RATING,
                    (frame, vertices) -> {
                        for (int cell = 0; cell < 4; cell++) {
                            var xy = CELLS[cell];
                            nativeQuad(
                                    vertices,
                                    frame,
                                    xy[0],
                                    xy[0] + 1,
                                    xy[1],
                                    xy[1] + 1,
                                    .53125F,
                                    .46875F,
                                    rating(fluid, cell),
                                    0,
                                    0,
                                    0,
                                    0);
                        }
                    });
            collector.submitItem(
                    pose,
                    argument.display,
                    light,
                    overlay,
                    outline,
                    new int[0],
                    itemQuads,
                    foil
                            ? ItemStackRenderState.FoilType.STANDARD
                            : ItemStackRenderState.FoilType.NONE);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (var quad : body)
                for (int vertex = 0; vertex < 4; vertex++) output.accept(quad.position(vertex));
            for (var xy : CELLS) {
                output.accept(new Vector3f(xy[0] / 16F, xy[1] / 16F, .46875F));
                output.accept(new Vector3f((xy[0] + 1) / 16F, (xy[1] + 1) / 16F, .53125F));
            }
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Argument argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, argument.fluid, stack, display, owner);
        }
    }

    private static final class Visual extends HbmItemVisual {
        private final Fluid fluid;
        private final int rgb;
        private final TransformedInstance[] bands, ratings = new TransformedInstance[4];
        private final TransformedInstance body;

        Visual(
                VisualizationContext context,
                Fluid fluid,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            super(context);
            this.fluid = fluid;
            rgb = color(fluid) & 0xFFFFFF;
            var sprite = CursedNativeFluidDisplay.still(fluid);
            bands = new TransformedInstance[sprite == null ? 0 : 4];
            if (sprite != null) {
                var material = unlit(sprite.atlasLocation(), true);
                for (int band = 0; band < 4; band++) {
                    var rect = BANDS[band];
                    bands[band] =
                            transformed(
                                    new SingleMeshModel(
                                            quad(
                                                    rect[0],
                                                    rect[1],
                                                    rect[2],
                                                    rect[3],
                                                    .5F,
                                                    .5F,
                                                    sprite.getU(uv(rect[0])),
                                                    sprite.getU(uv(rect[1])),
                                                    sprite.getV(uv(rect[2])),
                                                    sprite.getV(uv(rect[3]))),
                                            material));
                }
            }
            var white = unlit(RenderTextures.WHITE, false);
            for (int cell = 0; cell < 4; cell++) {
                var xy = CELLS[cell];
                ratings[cell] =
                        transformed(
                                new SingleMeshModel(
                                        quad(
                                                xy[0], xy[0] + 1, xy[1], xy[1] + 1, .53125F,
                                                .46875F, 0, 0, 0, 0),
                                        white));
            }
            var copied = stack.copy();
            copied.set(DataComponents.ITEM_MODEL, BODY);
            var meshes =
                    Objects.requireNonNull(
                            BakedModelBufferer.INSTANCE.bufferItemInVisualFrame(
                                    copied, display, owner, 0),
                            "Fuzzy item body must resolve to vanilla quads");
            var configured = new ArrayList<ConfiguredMesh>();
            meshes.meshes()
                    .forEach(
                            (key, mesh) -> {
                                var material =
                                        Objects.requireNonNull(
                                                ModelUtil.getItemMaterial(
                                                        key.layer(), key.blocksAtlas()),
                                                "Fuzzy body has an unsupported item layer");
                                configured.add(new ConfiguredMesh(material, mesh));
                                if (meshes.foil())
                                    configured.add(new ConfiguredMesh(Materials.GLINT, mesh));
                            });
            body = transformed(new SimpleModel(configured));
        }

        private static Material unlit(Identifier texture, boolean additive) {
            var builder =
                    SimpleMaterial.builder()
                            .texture(texture)
                            .mipmap(true)
                            .cutout(CutoutShaders.ONE_TENTH)
                            .useLight(false)
                            .useOverlay(false)
                            .ambientOcclusion(false)
                            .cardinalLightingMode(CardinalLightingMode.OFF)
                            .backfaceCulling(true);
            if (additive)
                builder.transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                        .writeMask(WriteMask.COLOR);
            return builder.build();
        }

        @Override
        protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
            double time = GameTime.now();
            for (int band = 0; band < bands.length; band++)
                write(
                        bands[band],
                        pose,
                        (int) (alpha(time, band) * 255) << 24 | rgb,
                        light,
                        overlay);
            for (int cell = 0; cell < 4; cell++)
                write(ratings[cell], pose, rating(fluid, cell), light, overlay);
            write(body, pose, -1, light, overlay);
        }
    }
}
