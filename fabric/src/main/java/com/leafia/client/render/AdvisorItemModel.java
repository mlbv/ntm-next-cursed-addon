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
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.items.CursedDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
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

public record AdvisorItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<AdvisorItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(AdvisorItemModel::new, AdvisorItemModel::base);
    public static final String[] PARTS = {
        "base",
        "hingeBase",
        "screen",
        "logo",
        "solar",
        "cover",
        "hingeCover",
        "antenna",
        "instrument",
        "speakers",
        "speakersIn",
        "hta"
    };
    public static final Identifier MESH = Identifier.parse("leafia:models/advisor/ugly_af.obj");

    public static Identifier texture(int index) {
        return Identifier.parse(
                switch (index) {
                    case 0, 5 -> "leafia:textures/block/control_panel.png";
                    case 1, 2, 6, 7, 8 -> "leafia:textures/solid.png";
                    case 3 -> "leafia:textures/_integrated/items/advisor/logo.png";
                    case 4 -> "leafia:textures/_integrated/items/advisor/solar.png";
                    case 9, 10 -> "leafia:textures/_integrated/items/advisor/speaker.png";
                    case 11 -> "leafia:textures/_integrated/items/advisor/hta.png";
                    default -> throw new IllegalArgumentException("Unknown Advisor part " + index);
                });
    }

    public static float tint(int index) {
        return switch (index) {
            case 1, 6 -> .4F;
            case 2, 7 -> 0;
            case 8 -> .75F;
            default -> 1;
        };
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var mesh = Meshes.load(MESH);
        if (mesh.groups.length != PARTS.length
                || !Set.copyOf(mesh.getGroupNames()).equals(Set.of(PARTS)))
            throw new IllegalStateException(
                    "Unexpected Advisor mesh groups " + mesh.getGroupNames());
        var ids = new int[PARTS.length];
        var models = new Model[PARTS.length];
        var types = new RenderType[PARTS.length];
        for (int index = 0; index < PARTS.length; index++) {
            ids[index] = mesh.partId(PARTS[index]);
            models[index] =
                    MeshPart.obj(mesh.groups[ids[index]], true, MeshPart.litCutout(texture(index)))
                            .model();
            float tint = tint(index);
            types[index] =
                    SourceDrawTint.create(
                            "leafia_advisor_" + PARTS[index],
                            RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT_CULL)
                                    .withTexture("Sampler0", texture(index))
                                    .useLightmap()
                                    .useOverlay()
                                    .affectsCrumbling()
                                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                                    .createRenderSetup(),
                            tint,
                            tint,
                            tint,
                            1);
        }
        return new DynamicSpecialWrapper<>(
                new Draw(mesh, ids, models, types),
                (stack, display, owner) ->
                        display != ItemDisplayContext.GUI
                                && stack.getOrDefault(CursedDataComponents.OPEN.get(), false),
                false,
                DynamicSpecialWrapper.properties(context, base),
                AdvisorItemFrames.local(),
                transform);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    private record Draw(HFRWavefrontObject mesh, int[] ids, Model[] models, RenderType[] types)
            implements SpecialModelRenderer<Boolean>, ItemVisuals.Factory<Boolean> {
        @Override
        public Boolean extractArgument(ItemStack stack) {
            return stack.getOrDefault(CursedDataComponents.OPEN.get(), false);
        }

        @Override
        public void submit(
                @Nullable Boolean open,
                PoseStack pose,
                SubmitNodeCollector collector,
                int light,
                int overlay,
                boolean foil,
                int outline) {
            pose.pushPose();
            for (int index = 0; index < ids.length; index++) {
                if (index == 5 && Boolean.TRUE.equals(open))
                    pose.mulPose(AdvisorItemFrames.cover(new Matrix4f()));
                int id = ids[index];
                collector.submitCustomGeometry(
                        pose,
                        types[index],
                        (matrix, buffer) ->
                                mesh.renderPart(matrix, buffer, light, -1, overlay, id));
            }
            pose.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            float[] bounds = mesh.getExtents();
            var open = AdvisorItemFrames.cover(new Matrix4f());
            for (int corner = 0; corner < 8; corner++) {
                var point =
                        new Vector3f(
                                bounds[(corner & 1) == 0 ? 0 : 3],
                                bounds[(corner & 2) == 0 ? 1 : 4],
                                bounds[(corner & 4) == 0 ? 2 : 5]);
                output.accept(point);
                output.accept(open.transformPosition(new Vector3f(point)));
            }
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Boolean open,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, models, display, Boolean.TRUE.equals(open));
        }
    }

    private static final class Visual implements ItemStackVisual {
        private final SourceFloatTintInstance[] instances =
                new SourceFloatTintInstance[PARTS.length];
        private final ItemDisplayContext display;
        private boolean open;

        Visual(
                VisualizationContext context,
                Model[] models,
                ItemDisplayContext display,
                boolean open) {
            this.display = display;
            this.open = open;
            for (int index = 0; index < instances.length; index++)
                instances[index] =
                        context.instancerProvider()
                                .instancer(SourceFloatTintInstance.TYPE, models[index])
                                .createInstance();
        }

        @Override
        public boolean update(ItemStack stack) {
            open =
                    display != ItemDisplayContext.GUI
                            && stack.getOrDefault(CursedDataComponents.OPEN.get(), false);
            return true;
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            var cover = open ? AdvisorItemFrames.cover(new Matrix4f(parent)) : parent;
            for (int index = 0; index < instances.length; index++) {
                var instance = instances[index];
                float tint = tint(index);
                instance.setTransform(index >= 5 ? cover : parent)
                        .light(light)
                        .color(tint, tint, tint, 1);
                instance.setVisible(true);
                instance.setChanged();
            }
        }

        @Override
        public void hide() {
            for (var instance : instances) instance.setVisible(false);
        }

        @Override
        public void delete() {
            for (var instance : instances) instance.delete();
        }
    }
}
