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
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import java.util.List;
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

public record BroofItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<BroofItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(BroofItemModel::new, BroofItemModel::base);
    public static final Identifier MESH = Identifier.parse("leafia:models/storage/broof/broof.obj"),
            TEXTURE = Identifier.parse("leafia:textures/_integrated/decoration/broof/broof.png");

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var mesh = Meshes.load(MESH);
        if (mesh.groups.length != 1 || !mesh.getGroupNames().equals(List.of("broof")))
            throw new IllegalStateException("Unexpected Broof OBJ groups: " + mesh.getGroupNames());
        var material =
                SimpleMaterial.builderOf(ItemMaterials.translucent(TEXTURE))
                        .backfaceCulling(true)
                        .build();
        var model = ItemMaterials.part(mesh, mesh.partId("broof"), material);
        return new DynamicSpecialWrapper<>(
                new Draw(mesh, model),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(5.9, .03, new Matrix4f().scaling(.5F)),
                transform);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    private static RenderType nativeType() {
        return RenderTypes.entityTranslucentCullItemTarget(TEXTURE);
    }

    private record Draw(HFRWavefrontObject mesh, Model model)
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
            collector.submitCustomGeometry(
                    pose,
                    nativeType(),
                    (frame, vertices) -> mesh.render(frame, vertices, light, -1));
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            var bounds = mesh.getExtents();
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
            return new Visual(context, model);
        }
    }

    private static final class Visual extends HbmItemVisual {
        private final TransformedInstance body;

        Visual(VisualizationContext context, Model model) {
            super(context);
            body = transformed(model);
        }

        @Override
        public boolean update(ItemStack stack) {
            return true;
        }

        @Override
        protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
            write(body, pose, -1, light, overlay);
        }
    }
}
