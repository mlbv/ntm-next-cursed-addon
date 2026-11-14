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
import com.leafia.blockentity.machine.turbine.TurbinePart;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.leafia.client.CursedItemVisuals;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.Direction;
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

public record TurbineItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<TurbineItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(TurbineItemModel::new, TurbineItemModel::base);

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public MapCodec<TurbineItemModel> type() {
        return MAP_CODEC;
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var id = Identifier.parse("leafia:modular_turbine_component");
        registrar.accept(id, MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        if (!base.getPath().startsWith("item/"))
            throw new IllegalArgumentException("Turbine item base is outside item models: " + base);
        var id = base.withPath(path -> path.substring(5));
        var block =
                (TurbineComponentBlock)
                        BuiltInRegistries.BLOCK.getValueOrThrow(
                                ResourceKey.create(Registries.BLOCK, id));
        TurbinePart part = block.part();
        if (part.role() == TurbinePart.Role.CORE)
            throw new IllegalArgumentException("Turbine core uses its baked block item");
        Unit[] units = units(part);
        int size = part.shaftHeight() * 2 + 1;
        Matrix4f common =
                new Matrix4f()
                        .scaling(.5F)
                        .scale((float) (1D / size))
                        .translate(0, (float) (-size / 2D), 0);
        return new DynamicSpecialWrapper<>(
                new Draw(units),
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(1.9D, .24D, common),
                transform);
    }

    private record Unit(
            HFRWavefrontObject mesh,
            int id,
            Model model,
            Matrix4f pose,
            RenderType type,
            float tint) {}

    private static Unit[] units(TurbinePart part) {
        var result = new ArrayList<Unit>();
        var parts = TurbineMeshes.parts();
        Matrix4f rotor = TurbineMotion.rotor(new Matrix4f(), part, Direction.NORTH, 0);
        unit(
                result,
                parts.mesh(),
                parts.shaftId(),
                parts.shaft(),
                TurbineMotion.shaft(new Matrix4f(rotor), part),
                RenderTypes.entityCutoutCull(TurbineMeshes.HARDWARE),
                1);
        if (part.role() == TurbinePart.Role.BLADES) {
            for (int copy = 0; copy < 2; copy++)
                unit(
                        result,
                        parts.mesh(),
                        parts.bladeId(),
                        parts.blades(),
                        TurbineMotion.blade(
                                new Matrix4f(rotor), Direction.NORTH, part.size(), copy),
                        RenderTypes.entityCutout(TurbineMeshes.HARDWARE),
                        1);
        } else if (part.role() == TurbinePart.Role.FLYWHEEL) {
            int index = TurbineMeshes.wheelIndex(part.size());
            for (int copy = 0; copy < (part.size() <= 3 ? 2 : 1); copy++)
                for (int surface = 0; surface < 2; surface++)
                    unit(
                            result,
                            parts.flywheel(),
                            parts.wheelIds()[index + surface],
                            parts.wheels()[index + surface],
                            TurbineMotion.flywheel(new Matrix4f(rotor), part.size(), copy),
                            TurbineRenderTypes.flywheel(surface == 0),
                            surface == 0 ? TurbineMotion.LIGHT : TurbineMotion.DARK);
        }
        Matrix4f body = TurbineMotion.body(new Matrix4f(), Direction.NORTH);
        switch (part.role()) {
            case BLADES -> {
                Identifier skin = TurbineMeshes.skin(part.skin());
                staticUnit(result, parts.mesh(), "Tube" + part.size() + ".001", skin, body, true);
                staticUnit(
                        result,
                        parts.mesh(),
                        part.size() <= 3 ? "Tube2" : "Tube" + part.size(),
                        TurbineMeshes.HARDWARE,
                        body,
                        false);
            }
            case SHAFT, FLYWHEEL -> {}
            case GENERATOR -> {
                var generator = Meshes.load(TurbineMeshes.GENERATOR);
                Identifier texture =
                        Identifier.parse(
                                "leafia:textures/_integrated/machines/modular_turbines/generator3x3.png");
                for (String name : generator.getGroupNames())
                    staticUnit(result, generator, name, texture, body, false);
            }
            default ->
                    staticUnit(
                            result,
                            parts.mesh(),
                            part.size() <= 3 ? "Block2_3" : "Block" + part.size(),
                            TurbineMeshes.HARDWARE,
                            body,
                            false);
        }
        return result.toArray(Unit[]::new);
    }

    private static void staticUnit(
            ArrayList<Unit> output,
            HFRWavefrontObject mesh,
            String name,
            Identifier texture,
            Matrix4f pose,
            boolean doubleSided) {
        int id = mesh.partId(name);
        var material = MeshPart.litCutout(texture);
        if (doubleSided)
            material = SimpleMaterial.builderOf(material).backfaceCulling(false).build();
        unit(
                output,
                mesh,
                id,
                MeshPart.obj(mesh.groups[id], true, material).model(),
                new Matrix4f(pose),
                doubleSided
                        ? RenderTypes.entityCutout(texture)
                        : RenderTypes.entityCutoutCull(texture),
                1);
    }

    private static void unit(
            ArrayList<Unit> output,
            HFRWavefrontObject mesh,
            int id,
            Model model,
            Matrix4f pose,
            RenderType type,
            float tint) {
        output.add(new Unit(mesh, id, model, pose, type, tint));
    }

    private record Draw(Unit[] units)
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
            for (var unit : units) {
                pose.pushPose();
                pose.mulPose(unit.pose());
                collector.submitCustomGeometry(
                        pose,
                        unit.type(),
                        (matrix, buffer) ->
                                unit.mesh().renderPart(matrix, buffer, light, -1, unit.id()));
                pose.popPose();
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (var unit : units) {
                float[] bounds = unit.mesh().boundsOfParts(unit.id());
                for (int x = 0; x < 2; x++)
                    for (int y = 0; y < 2; y++)
                        for (int z = 0; z < 2; z++)
                            output.accept(
                                    unit.pose()
                                            .transformPosition(
                                                    new Vector3f(
                                                            bounds[x * 3],
                                                            bounds[y * 3 + 1],
                                                            bounds[z * 3 + 2])));
            }
        }

        @Override
        public ItemStackVisual createVisual(
                VisualizationContext context,
                @Nullable Void argument,
                ItemStack stack,
                ItemDisplayContext display,
                @Nullable ItemOwner owner) {
            return new Visual(context, units);
        }
    }

    private static final class Visual implements ItemStackVisual {
        private final Unit[] units;
        private final TransformedInstance[] ordinary;
        private final SourceFloatTintInstance[] wheels;
        private final Matrix4f pose = new Matrix4f();

        private Visual(VisualizationContext context, Unit[] units) {
            this.units = units;
            ordinary = new TransformedInstance[units.length];
            wheels = new SourceFloatTintInstance[units.length];
            for (int i = 0; i < units.length; i++) {
                Unit unit = units[i];
                if (unit.tint() != 1)
                    wheels[i] =
                            context.instancerProvider()
                                    .instancer(SourceFloatTintInstance.TYPE, unit.model())
                                    .createInstance();
                else
                    ordinary[i] =
                            context.instancerProvider()
                                    .instancer(InstanceTypes.TRANSFORMED, unit.model())
                                    .createInstance();
            }
        }

        @Override
        public boolean update(ItemStack stack) {
            return true;
        }

        @Override
        public void beginFrame(Matrix4fc parent, int light, int overlay, float partial) {
            for (int i = 0; i < units.length; i++) {
                pose.set(parent).mul(units[i].pose());
                if (ordinary[i] != null) {
                    ordinary[i].setVisible(true);
                    ordinary[i].setTransform(pose).overlay(overlay).light(light).setChanged();
                } else {
                    var wheel = wheels[i];
                    float tint = units[i].tint();
                    wheel.setVisible(true);
                    wheel.setTransform(pose).light(light).color(tint, tint, tint, 1);
                    wheel.setChanged();
                }
            }
        }

        @Override
        public void hide() {
            for (var instance : ordinary) if (instance != null) instance.setVisible(false);
            for (var instance : wheels) if (instance != null) instance.setVisible(false);
        }

        @Override
        public void delete() {
            for (var instance : ordinary) if (instance != null) instance.delete();
            for (var instance : wheels) if (instance != null) instance.delete();
        }
    }
}
