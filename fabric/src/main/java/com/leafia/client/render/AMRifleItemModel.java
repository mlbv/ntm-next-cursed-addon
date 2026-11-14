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
import com.hbm.client.render.flywheel.HbmItemVisual;
import com.hbm.client.render.flywheel.ItemVisuals;
import com.hbm.items.weapon.sedna.AkimboGhost;
import com.leafia.client.AMRifleClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public record AMRifleItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<AMRifleItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(AMRifleItemModel::new, AMRifleItemModel::base);

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        var meshes = new AMRifleMeshes();
        AMRifleClient.RENDERER.install(meshes);
        return new DynamicSpecialWrapper<>(
                new Draw(meshes),
                AMRifleItemModel::argument,
                true,
                DynamicSpecialWrapper.properties(context, base),
                AMRifleFrames.local(),
                transformation);
    }

    public record Argument(
            ItemStack stack, ItemDisplayContext display, boolean live, boolean drawn) {}

    public static Argument argument(
            ItemStack stack, ItemDisplayContext display, @Nullable ItemOwner owner) {
        boolean live = HandPass.local(display, owner),
                left = display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        boolean drawn =
                !AkimboGhost.isGhost(stack)
                        && (!live
                                || (Minecraft.getInstance().player.getMainArm()
                                                == HumanoidArm.RIGHT)
                                        != left);
        return new Argument(stack, display, live, drawn);
    }

    private record Draw(AMRifleMeshes meshes)
            implements SpecialModelRenderer<Argument>, ItemVisuals.Factory<Argument> {
        @Override
        public Argument extractArgument(ItemStack stack) {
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
            if (!argument.drawn()) return;
            if (argument.display().firstPerson()) {
                boolean left = argument.display() == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
                if (argument.live())
                    AMRifleClient.RENDERER.submitFirstPerson(
                            argument.stack(), pose, collector, light, left);
                else
                    AMRifleClient.RENDERER.submitRest(
                            argument.stack(), pose, collector, light, left);
            } else
                AMRifleClient.RENDERER.common(
                        argument.stack(), pose, collector, light, AMRifleRenderer.partial(), 0);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (int index = 0; index < AMRifleMeshes.NAMES.length; index++) {
                float[] bounds = meshes.meshes[index].boundsOfParts(new int[] {meshes.ids[index]});
                var pose = AMRifleFrames.part(AMRifleFrames.common(new Matrix4f()), index, 0, 0);
                if (index == 1) {
                    float radius = 0;
                    for (int bits = 0; bits < 4; bits++) {
                        float x = bounds[(bits & 1) == 0 ? 0 : 3],
                                y = bounds[(bits & 2) == 0 ? 1 : 4];
                        radius = Math.max(radius, (float) Math.sqrt(x * x + y * y));
                    }
                    bounds = new float[] {-radius, -radius, bounds[2], radius, radius, bounds[5]};
                }
                for (int bits = 0; bits < 8; bits++)
                    output.accept(
                            pose.transformPosition(
                                    new Vector3f(
                                            bounds[(bits & 1) == 0 ? 0 : 3],
                                            bounds[(bits & 2) == 0 ? 1 : 4],
                                            bounds[(bits & 4) == 0 ? 2 : 5])));
            }
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Argument argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, meshes, stack, display, argument.live(), argument.drawn());
        }
    }

    private static final class Visual extends HbmItemVisual {
        private final TransformedInstance[] parts;
        private final ItemDisplayContext display;
        private final boolean drawn;
        private ItemStack stack;

        Visual(
                VisualizationContext context,
                AMRifleMeshes meshes,
                ItemStack stack,
                ItemDisplayContext display,
                boolean live,
                boolean drawn) {
            super(context);
            this.stack = stack;
            this.display = display;
            this.drawn = drawn;
            parts = new TransformedInstance[live || !drawn ? 0 : AMRifleMeshes.NAMES.length];
            for (int index = 0; index < parts.length; index++)
                parts[index] = transformed(meshes.models[index]);
        }

        @Override
        public boolean update(ItemStack stack) {
            this.stack = stack;
            return true;
        }

        @Override
        protected void frame(Matrix4fc parent, int light, int overlay, float partial) {
            if (!drawn || parts.length == 0) return;
            boolean left = display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
            var common =
                    display.firstPerson()
                            ? AMRifleFrames.rest(new Matrix4f(parent), left)
                            : AMRifleFrames.common(new Matrix4f(parent));
            float fan = AMRifleClientState.state(stack).angle(partial);
            for (int index = 0; index < parts.length; index++) {
                var instance = parts[index];
                if (!AMRifleRenderer.visible(stack, index)) {
                    instance.setVisible(false);
                    continue;
                }
                var pose = AMRifleFrames.part(new Matrix4f(common), index, fan, 0);
                if (display.firstPerson() && left) pose.scale(-1, 1, 1);
                write(instance, pose, -1, light, OverlayTexture.NO_OVERLAY);
                instance.setVisible(true);
            }
        }
    }
}
