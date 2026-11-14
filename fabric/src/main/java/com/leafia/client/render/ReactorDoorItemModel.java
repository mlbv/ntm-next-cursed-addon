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
import com.hbm.util.GameTime;
import com.leafia.client.CursedItemVisuals;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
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

public record ReactorDoorItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<ReactorDoorItemModel> MAP_CODEC =
            Identifier.CODEC
                    .fieldOf("base")
                    .xmap(ReactorDoorItemModel::new, ReactorDoorItemModel::base);
    public static final Identifier
            MESH = Identifier.parse("leafia:models/leafia/doors/reactordoorfinal.obj"),
            FRAME = Identifier.parse("hbm:textures/block/brick_concrete.png");

    public static void register(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var id = Identifier.parse("leafia:reactor_door");
        registrar.accept(id, MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var bodies = new MeshItemRenderer[ReactorDoor.SKINS.length];
        for (int skin = 0; skin < bodies.length; skin++)
            bodies[skin] =
                    renderer(
                            context,
                            transform,
                            List.of("Door", "Wall", "Handle"),
                            ReactorDoor.SKINS[skin]);
        return new DynamicSpecialWrapper<>(
                new Draw(renderer(context, transform, List.of("FrameA", "FrameB"), FRAME), bodies),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(5.6, -.1, new Matrix4f().scaling(.5F)),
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
                        MESH,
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

    static int skin() {
        return (int) (GameTime.now() % (ReactorDoor.SKINS.length * 1000L) / 1000L);
    }

    private record Draw(MeshItemRenderer frame, MeshItemRenderer[] bodies)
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
            frame.submit(null, pose, collector, light, overlay, foil, outline);
            bodies[skin()].submit(null, pose, collector, light, overlay, foil, outline);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            frame.getExtents(output);
            bodies[0].getExtents(output);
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

    private static final class Visual implements ItemStackVisual {
        private final MeshItemVisual frame;
        private final MeshItemVisual[] bodies;

        Visual(VisualizationContext context, Draw draw) {
            frame = new MeshItemVisual(context, draw.frame(), 0);
            bodies = new MeshItemVisual[draw.bodies().length];
            for (int skin = 0; skin < bodies.length; skin++)
                bodies[skin] = new MeshItemVisual(context, draw.bodies()[skin], 0);
        }

        @Override
        public boolean update(ItemStack stack) {
            boolean accepted = frame.update(stack);
            for (var body : bodies) accepted &= body.update(stack);
            return accepted;
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            frame.beginFrame(parent, light, overlay, partial);
            int shown = skin();
            for (int skin = 0; skin < bodies.length; skin++)
                if (skin == shown) bodies[skin].beginFrame(parent, light, overlay, partial);
                else bodies[skin].hide();
        }

        @Override
        public void hide() {
            frame.hide();
            for (var body : bodies) body.hide();
        }

        @Override
        public void delete() {
            frame.delete();
            for (var body : bodies) body.delete();
        }
    }
}
