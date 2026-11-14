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
import com.hbm.client.render.WorldRenderPipeline;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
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

public record FluorescentLightItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<FluorescentLightItemModel> MAP_CODEC =
            Identifier.CODEC
                    .fieldOf("base")
                    .xmap(FluorescentLightItemModel::new, FluorescentLightItemModel::base);

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        return new DynamicSpecialWrapper<>(
                new Draw(FluorescentLightMeshes.parts()),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(3.4, .2, new Matrix4f().scaling(.5F)),
                transform);
    }

    @Override
    public MapCodec<FluorescentLightItemModel> type() {
        return MAP_CODEC;
    }

    private record Draw(FluorescentLightMeshes.Parts parts)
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
            collector
                    .order(0)
                    .submitCustomGeometry(
                            pose,
                            FluorescentLightRenderTypes.base(),
                            (frame, buffer) ->
                                    parts.mesh()
                                            .renderPart(frame, buffer, light, -1, parts.base()));
            collector
                    .order(1)
                    .submitCustomGeometry(
                            pose,
                            WorldRenderPipeline.oneSidedCutout(FluorescentLightMeshes.TEXTURE),
                            (frame, buffer) ->
                                    parts.mesh()
                                            .renderPart(frame, buffer, light, -1, parts.bulb()));
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            var bounds = parts.mesh().getExtents();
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
            return new Visual(context, parts);
        }
    }

    private static final class Visual implements ItemStackVisual {
        private final SourceFloatTintInstance base;
        private final TransformedInstance bulb;

        Visual(VisualizationContext context, FluorescentLightMeshes.Parts parts) {
            base =
                    context.instancerProvider()
                            .instancer(SourceFloatTintInstance.TYPE, parts.baseModel())
                            .createInstance();
            bulb =
                    context.instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, parts.bulbModel())
                            .createInstance();
        }

        @Override
        public boolean update(ItemStack stack) {
            return true;
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            base.setVisible(true);
            base.setTransform(parent)
                    .light(light)
                    .color(
                            FluorescentLightMeshes.BASE_TINT,
                            FluorescentLightMeshes.BASE_TINT,
                            FluorescentLightMeshes.BASE_TINT,
                            1)
                    .setChanged();
            bulb.setVisible(true);
            bulb.setTransform(parent).overlay(overlay).light(light).colorArgb(-1).setChanged();
        }

        @Override
        public void hide() {
            base.setVisible(false);
            bulb.setVisible(false);
        }

        @Override
        public void delete() {
            base.delete();
            bulb.delete();
        }
    }
}
