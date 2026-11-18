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

import com.hbm.client.render.HandPass;
import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.ItemMaterials;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.render.loader.GroupObject;
import com.hbm.render.util.Vertices;
import com.hbm.util.GameTime;
import com.leafia.client.LeafiaFuelBrush;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.LeafiaFuelDefinition;
import com.leafia.items.machine.LeafiaFuelItem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.SimpleModel;
import dev.engine_room.flywheel.lib.util.ShaderWarmupRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

class LeafiaFuelRenderer implements SpecialModelRenderer<LeafiaFuelRenderer.Argument> {
    record Draw(GroupObject mesh, Identifier atlas) {}

    record Argument(
            @Nullable Draw fuel,
            float opacity,
            boolean gui,
            boolean balefire,
            float shakeX,
            float shakeY,
            boolean heatCull,
            boolean inventoryGui) {}

    private final Draw casing;
    private final TextureAtlasSprite heat, baleHeat;
    private final boolean special;
    private final ConcurrentHashMap<TextureAtlasSprite, Draw> fuels = new ConcurrentHashMap<>();

    LeafiaFuelRenderer(
            Draw casing, TextureAtlasSprite heat, TextureAtlasSprite baleHeat, boolean special) {
        this.casing = casing;
        this.heat = heat;
        this.baleHeat = baleHeat;
        this.special = special;
    }

    static Draw casing(List<BakedQuad> quads, boolean special) {
        if (quads.isEmpty())
            throw new IllegalStateException("Fuel casing has no generated geometry");
        Identifier atlas = quads.getFirst().materialInfo().sprite().atlasLocation();
        float[] vertices = new float[quads.size() * 4 * GroupObject.STRIDE];
        for (int q = 0; q < quads.size(); q++) {
            BakedQuad quad = quads.get(q);
            if (!quad.materialInfo().sprite().atlasLocation().equals(atlas))
                throw new IllegalStateException("Fuel casing spans multiple atlases");
            for (int v = 0; v < 4; v++) {
                int at = (q * 4 + v) * GroupObject.STRIDE;
                Vector3fc p = quad.position(v);
                long uv = quad.packedUV(v);
                vertices[at] = p.x();
                vertices[at + 1] = p.y();
                vertices[at + 2] = p.z() - (special ? .53125F : 0);
                vertices[at + 3] = UVPair.unpackU(uv);
                vertices[at + 4] = UVPair.unpackV(uv);
                vertices[at + 5] = quad.direction().getStepX();
                vertices[at + 6] = quad.direction().getStepY();
                vertices[at + 7] = quad.direction().getStepZ();
            }
        }
        return new Draw(new GroupObject("Casing", vertices, new float[quads.size() * 3]), atlas);
    }

    Argument argument(ItemStack stack, ItemDisplayContext context, @Nullable ItemOwner owner) {
        return argument(stack, context, owner, false);
    }

    Argument argument(
            ItemStack stack,
            ItemDisplayContext context,
            @Nullable ItemOwner owner,
            boolean inventoryGui) {
        LeafiaFuelItem item = (LeafiaFuelItem) stack.getItem();
        LeafiaFuelDefinition definition = item.definition;
        Draw fuel = null;
        if (!special) {
            Minecraft mc = Minecraft.getInstance();
            ItemStackRenderState material = new ItemStackRenderState();
            mc.getItemModelResolver()
                    .updateForTopItem(
                            material,
                            definition.baseStack(),
                            ItemDisplayContext.NONE,
                            mc.level,
                            owner,
                            0);
            TextureAtlasSprite sprite =
                    material.pickParticleMaterial(RandomSource.create(0)).sprite();
            fuel =
                    fuels.computeIfAbsent(
                            sprite,
                            key -> {
                                float[] vertices =
                                        LeafiaFuelBrush.create(
                                                definition.appearance, definition.purity);
                                for (int at = 0; at < vertices.length; at += GroupObject.STRIDE) {
                                    vertices[at + 3] = key.getU(vertices[at + 3]);
                                    vertices[at + 4] = key.getV(vertices[at + 4]);
                                }
                                return new Draw(
                                        new GroupObject(
                                                "Fuel",
                                                vertices,
                                                new float[vertices.length / 32 * 3]),
                                        key.atlasLocation());
                            });
        }
        float opacity = 0;
        if (stack.has(CursedDataComponents.THERMAL.get()) && definition.meltingPoint != 0) {
            double value =
                    (LeafiaFuelItem.data(stack).heat() - definition.meltingPoint / 2)
                            / (definition.meltingPoint / 2);
            if (value > 0) opacity = (float) Math.min(value, 1F);
        }
        float x = 0, y = 0;
        if (definition == LeafiaFuelDefinition.DGOMEGA
                && (!context.firstPerson() || HandPass.local(context, owner))) {
            RandomSource random = RandomSource.create(GameTime.now());
            x = (float) (random.nextGaussian() * .025);
            y = (float) (random.nextGaussian() * .025);
        }
        return new Argument(
                fuel,
                opacity,
                context == ItemDisplayContext.GUI,
                definition.function.contains("balefire"),
                x,
                y,
                LeafiaFuelRenderTypes.heatCull(context),
                inventoryGui);
    }

    @Override
    public @Nullable Argument extractArgument(ItemStack stack) {
        return argument(stack, ItemDisplayContext.NONE, null);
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
        Argument draw = Objects.requireNonNull(argument);
        if (draw.fuel != null)
            collector
                    .order(0)
                    .submitCustomGeometry(
                            pose,
                            LeafiaFuelRenderTypes.body(
                                    draw.fuel.atlas, draw.inventoryGui, this instanceof Retained),
                            (p, b) -> draw.fuel.mesh.emit(p, b, light, -1, true));
        collector
                .order(1)
                .submitCustomGeometry(
                        pose,
                        LeafiaFuelRenderTypes.body(
                                casing.atlas, draw.inventoryGui, this instanceof Retained),
                        (p, b) -> casing.mesh.emit(p, b, light, -1, true));
        if (draw.opacity > 0) {
            TextureAtlasSprite sprite = draw.balefire ? baleHeat : heat;
            float z = (float) ((special ? 0 : .53125) - .03125 * .45 + .065F);
            collector
                    .order(2)
                    .submitCustomGeometry(
                            pose,
                            LeafiaFuelRenderTypes.heat(
                                    sprite.atlasLocation(), draw.opacity, draw.heatCull),
                            (p, b) -> {
                                Vertices.emit(
                                        b,
                                        p,
                                        0,
                                        0,
                                        z,
                                        -1,
                                        sprite.getU(0),
                                        sprite.getV(1),
                                        OverlayTexture.NO_OVERLAY,
                                        light,
                                        0,
                                        0,
                                        1);
                                Vertices.emit(
                                        b,
                                        p,
                                        1,
                                        0,
                                        z,
                                        -1,
                                        sprite.getU(1),
                                        sprite.getV(1),
                                        OverlayTexture.NO_OVERLAY,
                                        light,
                                        0,
                                        0,
                                        1);
                                Vertices.emit(
                                        b,
                                        p,
                                        1,
                                        1,
                                        z,
                                        -1,
                                        sprite.getU(1),
                                        sprite.getV(0),
                                        OverlayTexture.NO_OVERLAY,
                                        light,
                                        0,
                                        0,
                                        1);
                                Vertices.emit(
                                        b,
                                        p,
                                        0,
                                        1,
                                        z,
                                        -1,
                                        sprite.getU(0),
                                        sprite.getV(0),
                                        OverlayTexture.NO_OVERLAY,
                                        light,
                                        0,
                                        0,
                                        1);
                            });
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        float low = special ? -.0625F : .46875F;
        float high = (float) ((special ? 0 : .53125) - .03125 * .45 + .065F);
        for (int x = 0; x < 2; x++)
            for (int y = 0; y < 2; y++)
                for (int z = 0; z < 2; z++) output.accept(new Vector3f(x, y, z == 0 ? low : high));
    }

    static void registerWarmupVariants() {
        ShaderWarmupRegistry.register(ColdVisual.alphaReplace().variant());
    }

    static final class Retained extends LeafiaFuelRenderer
            implements ItemVisuals.Factory<Argument> {
        Retained(Draw casing, TextureAtlasSprite heat, TextureAtlasSprite baleHeat) {
            super(casing, heat, baleHeat, false);
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext ctx,
                @Nullable Argument argument,
                ItemStack stack,
                ItemDisplayContext context,
                @Nullable ItemOwner owner) {
            if (((LeafiaFuelItem) stack.getItem()).definition.meltingPoint != 0)
                throw new IllegalStateException(
                        "Destination-color fuel cohort cannot be retained: " + stack);
            Argument draw = Objects.requireNonNull(argument);
            if (draw.inventoryGui)
                throw new IllegalArgumentException(
                        "Inventory fuel is owned by the native GUI compositor");
            return new ColdVisual(ctx, draw.fuel, super.casing);
        }
    }

    private static final class ColdVisual extends HbmItemVisual {
        private final TransformedInstance item;

        ColdVisual(VisualizationContext ctx, Draw fuel, Draw casing) {
            super(ctx);
            List<Model.ConfiguredMesh> meshes = new ArrayList<>(2);
            meshes.add(
                    new Model.ConfiguredMesh(
                            alphaReplace(fuel.atlas), PackedQuadMesh.of(fuel.mesh, true)));
            meshes.add(
                    new Model.ConfiguredMesh(
                            alphaReplace(casing.atlas), PackedQuadMesh.of(casing.mesh, true)));
            item = transformed(new SimpleModel(meshes));
        }

        private static Material alphaReplace(Identifier atlas) {
            return alphaReplace().texture(atlas).build();
        }

        private static SimpleMaterial.Builder alphaReplace() {
            return ItemMaterials.cutoutBuilder(true)
                    .transparency(Transparency.TRANSLUCENT_ALPHA_REPLACE);
        }

        @Override
        public boolean update(ItemStack stack) {
            return true;
        }

        @Override
        protected void frame(Matrix4fc pose, int light, int overlay, float partialTick) {
            write(item, pose, -1, light, OverlayTexture.NO_OVERLAY);
        }
    }
}
