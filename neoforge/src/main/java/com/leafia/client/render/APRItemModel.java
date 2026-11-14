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
import com.leafia.blockentity.machine.apr.APRFunnelPoses;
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

public record APRItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<APRItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(APRItemModel::new, APRItemModel::base);
    private static final Matrix4f[] FUNNELS = new Matrix4f[APRFunnelPoses.COUNT];

    static {
        for (int index = 0; index < FUNNELS.length; index++) FUNNELS[index] = new Matrix4f();
        APRFunnelPoses.writeItem(new Matrix4f(), FUNNELS);
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        var core = renderer(context, transform, "Core");
        var funnel = renderer(context, transform, "Funnel");
        APRMeshes.parts();
        return new DynamicSpecialWrapper<>(
                new Draw(core, funnel),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(7.8, .09, new Matrix4f().scaling(.5F)),
                transform);
    }

    private MeshItemRenderer renderer(
            ItemModel.BakingContext context, Matrix4fc transform, String part) {
        var unbaked =
                new MeshItemRenderer.Unbaked(
                        base,
                        APRMeshes.MODEL,
                        true,
                        false,
                        true,
                        Optional.of(part),
                        List.of(),
                        List.of(APRMeshes.TEXTURE),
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

    private record Draw(MeshItemRenderer core, MeshItemRenderer funnel)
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
            core.submit(null, pose, collector, light, overlay, foil, outline);
            for (var local : FUNNELS) {
                pose.pushPose();
                pose.mulPose(local);
                funnel.submit(null, pose, collector, light, overlay, foil, outline);
                pose.popPose();
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            core.getExtents(output);
            for (var local : FUNNELS)
                funnel.getExtents(
                        point -> output.accept(local.transformPosition(new Vector3f(point))));
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Void argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, core, funnel);
        }
    }

    private static final class Visual implements ItemStackVisual {
        private final MeshItemVisual core;
        private final MeshItemVisual[] funnels = new MeshItemVisual[APRFunnelPoses.COUNT];
        private final Matrix4f world = new Matrix4f();

        Visual(VisualizationContext context, MeshItemRenderer core, MeshItemRenderer funnel) {
            this.core = new MeshItemVisual(context, core, 0);
            for (int index = 0; index < funnels.length; index++)
                funnels[index] = new MeshItemVisual(context, funnel, 0);
        }

        @Override
        public boolean update(ItemStack stack) {
            boolean accepted = core.update(stack);
            for (var funnel : funnels) accepted &= funnel.update(stack);
            return accepted;
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            core.beginFrame(parent, light, overlay, partial);
            for (int index = 0; index < funnels.length; index++)
                funnels[index].beginFrame(
                        world.set(parent).mul(FUNNELS[index]), light, overlay, partial);
        }

        @Override
        public void hide() {
            core.hide();
            for (var funnel : funnels) funnel.hide();
        }

        @Override
        public void delete() {
            core.delete();
            for (var funnel : funnels) funnel.delete();
        }
    }
}
