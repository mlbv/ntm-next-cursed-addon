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
import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.ItemMaterials;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.leafia.blocks.network.DuctGaugeBlock;
import com.leafia.blocks.network.DuctValveBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record DuctEquipmentItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final Identifier TYPE = Identifier.parse("leafia:fluid_duct_equipment");
    public static final MapCodec<DuctEquipmentItemModel> MAP_CODEC =
            Identifier.CODEC
                    .fieldOf("base")
                    .xmap(DuctEquipmentItemModel::new, DuctEquipmentItemModel::base);

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        if (!base.getPath().startsWith("item/"))
            throw new IllegalArgumentException(
                    "Fluid equipment base is outside item models: " + base);
        var block =
                BuiltInRegistries.BLOCK.getValueOrThrow(
                        ResourceKey.create(
                                Registries.BLOCK, base.withPath(path -> path.substring(5))));
        var kind =
                block instanceof DuctGaugeBlock
                        ? DuctEquipmentMeshes.Kind.GAUGE
                        : ((DuctValveBlock) block).redstone()
                                ? DuctEquipmentMeshes.Kind.REDSTONE_VALVE
                                : DuctEquipmentMeshes.Kind.VALVE;
        return new DynamicSpecialWrapper<>(
                new Draw(DuctEquipmentMeshes.parts(kind)),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(1.5, .175, new Matrix4f().scaling(.5F)),
                transform);
    }

    private record Draw(DuctEquipmentMeshes.Parts parts, int[] groups, float[] bounds)
            implements SpecialModelRenderer<Void>, ItemVisuals.Factory<Void> {
        private Draw(DuctEquipmentMeshes.Parts parts) {
            this(
                    parts,
                    parts.moving() < 0
                            ? new int[] {parts.pipe(), parts.body()}
                            : new int[] {parts.pipe(), parts.body(), parts.moving()});
        }

        private Draw(DuctEquipmentMeshes.Parts parts, int[] groups) {
            this(parts, groups, parts.mesh().boundsOfParts(groups));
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
            for (int group : groups) {
                var texture =
                        group == parts.pipe() ? DuctEquipmentMeshes.PIPE_TEXTURE : parts.texture();
                collector.submitCustomGeometry(
                        pose,
                        RenderTypes.entityCutoutCull(texture),
                        (matrix, vertices) ->
                                parts.mesh().renderPart(matrix, vertices, light, -1, group));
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
            return new Visual(context, parts, groups);
        }
    }

    private static final class Visual extends HbmItemVisual {
        private final TransformedInstance[] instances;

        private Visual(
                VisualizationContext context, DuctEquipmentMeshes.Parts parts, int[] groups) {
            super(context);
            instances = new TransformedInstance[groups.length];
            for (int i = 0; i < groups.length; i++) {
                int group = groups[i];
                var texture =
                        group == parts.pipe() ? DuctEquipmentMeshes.PIPE_TEXTURE : parts.texture();
                instances[i] =
                        transformed(
                                ItemMaterials.part(
                                        parts.mesh(), group, ItemMaterials.cutout(texture, true)));
            }
        }

        @Override
        protected void frame(Matrix4fc pose, int light, int overlay, float partial) {
            for (var instance : instances) write(instance, pose, -1, light, overlay);
        }
    }
}
