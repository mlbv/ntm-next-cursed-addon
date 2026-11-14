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
import com.hbm.client.render.MeshItemRenderer;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.client.render.flywheel.MeshItemVisual;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.List;
import java.util.Optional;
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

public record MixingVatItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<MixingVatItemModel> MAP_CODEC =
            Identifier.CODEC
                    .fieldOf("base")
                    .xmap(MixingVatItemModel::new, MixingVatItemModel::base);

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var body = renderer(context, transform, List.of("Body", "Frame"), MixingVatMeshes.TEXTURE);
        var blade = renderer(context, transform, List.of("Spinner"), MixingVatMeshes.BLADE);
        MixingVatMeshes.requireGroups(body.mesh());
        return new DynamicSpecialWrapper<>(
                new Draw(body, blade),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(5, -.07, new Matrix4f().scaling(.5F)),
                transform);
    }

    private MeshItemRenderer renderer(
            ItemModel.BakingContext context,
            Matrix4fc transform,
            List<String> parts,
            Identifier texture) {
        var draws =
                parts.stream()
                        .map(part -> new MeshItemRenderer.Draw(part, new Vector3f()))
                        .toList();
        var unbaked =
                new MeshItemRenderer.Unbaked(
                        base,
                        MixingVatMeshes.MESH,
                        true,
                        false,
                        true,
                        Optional.empty(),
                        List.of(draws),
                        List.of(texture),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty());
        return (MeshItemRenderer)
                ((DynamicSpecialWrapper<?>) unbaked.bake(context, transform)).renderer();
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    private record Draw(MeshItemRenderer body, MeshItemRenderer blade)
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
            body.submit(null, pose, collector, light, overlay, foil, outline);
            blade.submit(null, pose, collector, light, overlay, foil, outline);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            body.getExtents(output);
            blade.getExtents(output);
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Void argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(
                    new MeshItemVisual(context, body, 0), new MeshItemVisual(context, blade, 0));
        }
    }

    private record Visual(MeshItemVisual body, MeshItemVisual blade) implements ItemStackVisual {
        @Override
        public boolean update(ItemStack stack) {
            return body.update(stack) && blade.update(stack);
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            body.beginFrame(parent, light, overlay, partial);
            blade.beginFrame(parent, light, overlay, partial);
        }

        @Override
        public void hide() {
            body.hide();
            blade.hide();
        }

        @Override
        public void delete() {
            body.delete();
            blade.delete();
        }
    }
}
