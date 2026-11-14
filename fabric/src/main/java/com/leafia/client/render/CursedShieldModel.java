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
import com.hbm.client.render.HandPass;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.leafia.items.weapon.CursedShieldKind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.EnumMap;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record CursedShieldModel(Identifier base, CursedShieldKind kind)
        implements ItemModel.Unbaked {
    public static final MapCodec<CursedShieldModel> STEEL = codec(CursedShieldKind.STEEL),
            TITANIUM = codec(CursedShieldKind.TITANIUM),
            ELEC = codec(CursedShieldKind.ELEC),
            PU238 = codec(CursedShieldKind.PU238),
            FISSITE = codec(CursedShieldKind.FISSITE),
            MYSTICITE = codec(CursedShieldKind.MYSTICITE);

    private static MapCodec<CursedShieldModel> codec(CursedShieldKind kind) {
        return Identifier.CODEC
                .fieldOf("base")
                .xmap(base -> new CursedShieldModel(base, kind), CursedShieldModel::base);
    }

    @Override
    public MapCodec<CursedShieldModel> type() {
        return switch (kind) {
            case STEEL -> STEEL;
            case TITANIUM -> TITANIUM;
            case ELEC -> ELEC;
            case PU238 -> PU238;
            case FISSITE -> FISSITE;
            case MYSTICITE -> MYSTICITE;
        };
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
        resolver.markDependency(base.withSuffix("_blocking"));
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var normal = DynamicSpecialWrapper.properties(context, base);
        var blocking = DynamicSpecialWrapper.properties(context, base.withSuffix("_blocking"));
        var poses = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        for (var display : ItemDisplayContext.values())
            poses.put(display, new Matrix4f().scaling(1, -1, -1));
        var draw = new Draw(kind);
        DynamicSpecialWrapper.ArgumentExtractor<Argument> extract =
                (stack, display, owner) ->
                        new Argument(
                                ShieldTextures.of(stack, kind), blocking(stack, display, owner));
        var resting = new DynamicSpecialWrapper<>(draw, extract, true, normal, poses, transform);
        var raised = new DynamicSpecialWrapper<>(draw, extract, true, blocking, poses, transform);
        return (output, stack, resolver, display, level, owner, seed) -> {
            (blocking(stack, display, owner) ? raised : resting)
                    .update(output, stack, resolver, display, level, owner, seed);
        };
    }

    private static boolean blocking(
            ItemStack stack, ItemDisplayContext display, @Nullable ItemOwner owner) {
        return (!display.firstPerson() || HandPass.local(display, owner))
                && owner instanceof LivingEntity living
                && living.isUsingItem()
                && living.getUseItem() == stack;
    }

    public record Argument(ShieldTextures.Skin skin, boolean blocking) {}

    private record Draw(CursedShieldKind kind)
            implements SpecialModelRenderer<Argument>, ItemVisuals.Factory<Argument> {
        @Override
        public @Nullable Argument extractArgument(ItemStack stack) {
            throw new UnsupportedOperationException(
                    "Shield arguments require the actual item host");
        }

        @Override
        public void submit(
                Argument argument,
                PoseStack pose,
                SubmitNodeCollector collector,
                int light,
                int overlay,
                boolean foil,
                int outline) {
            collector.submitCustomGeometry(
                    pose,
                    RenderTypes.entityCutoutCull(argument.skin().texture),
                    (matrix, buffer) -> ShieldMeshes.mesh(kind).render(matrix, buffer, light, -1));
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            float[] box = ShieldMeshes.mesh(kind).getExtents();
            for (int x = 0; x < 2; x++)
                for (int y = 0; y < 2; y++)
                    for (int z = 0; z < 2; z++)
                        output.accept(new Vector3f(box[x * 3], box[y * 3 + 1], box[z * 3 + 2]));
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                Argument argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, argument.skin(), kind);
        }
    }

    private static final class Visual implements ItemStackVisual {
        private final VisualizationContext context;
        private final CursedShieldKind kind;
        private ShieldTextures.Skin skin;
        private TransformedInstance[] instances;

        private Visual(
                VisualizationContext context, ShieldTextures.Skin skin, CursedShieldKind kind) {
            this.context = context;
            this.kind = kind;
            create(skin);
        }

        private void create(ShieldTextures.Skin skin) {
            this.skin = skin;
            var models = skin.models();
            instances = new TransformedInstance[models.length];
            for (int i = 0; i < models.length; i++)
                instances[i] =
                        context.instancerProvider()
                                .instancer(InstanceTypes.TRANSFORMED, models[i])
                                .createInstance();
        }

        @Override
        public boolean update(ItemStack stack) {
            return ShieldTextures.of(stack, kind) == skin;
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            for (var instance : instances) {
                instance.setVisible(true);
                instance.setTransform(parent).overlay(overlay).light(light).setChanged();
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
