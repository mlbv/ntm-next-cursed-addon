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

package com.leafia.client.model;

import com.hbm.client.model.BlockModel;
import com.hbm.client.model.QuadLighting;
import com.hbm.client.model.SimpleBlockModel;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.client.render.InstrumentFrames;
import com.leafia.client.render.InstrumentStaticModels;
import com.leafia.control.ControlPanel;
import com.leafia.control.PanelCasingOpenings;
import com.leafia.control.PanelGeometry;
import com.mojang.blaze3d.platform.Transparency;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class ControlPanelModel implements BlockStateModel {
    private final BlockState state;
    private final Material.Baked particle;
    private final BlockStateModelPart defaults;

    private ControlPanelModel(BlockState state, Material.Baked particle) {
        this.state = state;
        this.particle = particle;
        defaults =
                part(
                        new ControlPanel(null, 0.25F, (float) Math.toRadians(20), 0, 0, 0.25F, 0),
                        particle);
    }

    private BlockStateModelPart part(ControlPanel panel, Material.Baked material) {
        QuadCollection.Builder quads = new QuadCollection.Builder();
        if (panel.height() != 0) {
            double a = panel.aOffset(),
                    c = 1 - panel.cOffset(),
                    b = panel.bOffset(),
                    d = 1 - panel.dOffset();
            double h0 = ControlPanel.getSlopeHeightFromZ((float) a, panel.height(), -panel.angle());
            double h1 = ControlPanel.getSlopeHeightFromZ((float) c, panel.height(), -panel.angle());
            Matrix4d transform = PanelGeometry.casing(state);
            BakedQuad.MaterialInfo info =
                    QuadLighting.copy(
                            BakedQuad.MaterialInfo.of(
                                    material,
                                    Transparency.TRANSPARENT,
                                    -1,
                                    false ? null : Direction.UP,
                                    0),
                            QuadLighting.OWN_BLOCK,
                            false);
            face(
                    quads,
                    transform,
                    info,
                    new double[] {a, 0, d, a, h0, d, a, h0, b, a, 0, b},
                    false);
            face(
                    quads,
                    transform,
                    info,
                    new double[] {c, 0, d, c, h1, d, a, h0, d, a, 0, d},
                    false);
            face(
                    quads,
                    transform,
                    info,
                    new double[] {a, 0, b, a, h0, b, c, h1, b, c, 0, b},
                    false);
            face(
                    quads,
                    transform,
                    info,
                    new double[] {c, 0, b, c, h1, b, c, h1, d, c, 0, d},
                    false);
            for (PanelCasingOpenings.Rect rectangle : PanelCasingOpenings.top(panel, state)) {
                top(quads, transform, info, rectangle, a, b, c, d, h0, h1);
            }
            face(quads, transform, info, new double[] {c, 0, d, a, 0, d, a, 0, b, c, 0, b}, true);
        }
        return new SimpleModelWrapper(quads.build(), false, material);
    }

    private static void top(
            QuadCollection.Builder quads,
            Matrix4d transform,
            BakedQuad.MaterialInfo info,
            PanelCasingOpenings.Rect rectangle,
            double a,
            double b,
            double c,
            double d,
            double h0,
            double h1) {
        double left = rectangle.x0(),
                right = rectangle.x1(),
                near = rectangle.z0(),
                far = rectangle.z1();
        double low = h0 + (h1 - h0) * (left - a) / (c - a);
        double high = h0 + (h1 - h0) * (right - a) / (c - a);
        double[] positions = {right, high, near, left, low, near, left, low, far, right, high, far};
        Vector3f[] points = new Vector3f[4];
        long[] uv = new long[4];
        for (int index = 0; index < 4; index++) {
            int offset = index * 3;
            Vector3d point =
                    transform.transformPosition(
                            new Vector3d(
                                    positions[offset],
                                    positions[offset + 1],
                                    positions[offset + 2]));
            points[index] = new Vector3f((float) point.x, (float) point.y, (float) point.z);
            uv[index] =
                    UVPair.pack(
                            info.sprite().getU((float) ((d - positions[offset + 2]) / (d - b))),
                            info.sprite().getV((float) ((positions[offset] - a) / (c - a))));
        }
        Vector3f normal =
                new Vector3f(points[1])
                        .sub(points[0])
                        .cross(new Vector3f(points[2]).sub(points[0]));
        quads.addUnculledFace(
                new BakedQuad(
                        points[0],
                        points[1],
                        points[2],
                        points[3],
                        uv[0],
                        uv[1],
                        uv[2],
                        uv[3],
                        Direction.getApproximateNearest(normal.x, normal.y, normal.z),
                        info));
    }

    private static void face(
            QuadCollection.Builder quads,
            Matrix4d transform,
            BakedQuad.MaterialInfo info,
            double[] positions,
            boolean bottom) {
        Vector3f[] points = new Vector3f[4];
        for (int index = 0; index < 4; index++) {
            int offset = index * 3;
            Vector3d point =
                    transform.transformPosition(
                            new Vector3d(
                                    positions[offset],
                                    positions[offset + 1],
                                    positions[offset + 2]));
            points[index] = new Vector3f((float) point.x, (float) point.y, (float) point.z);
        }
        Vector3f normal =
                new Vector3f(points[1])
                        .sub(points[0])
                        .cross(new Vector3f(points[2]).sub(points[0]));
        Direction facing = Direction.getApproximateNearest(normal.x, normal.y, normal.z);
        var sprite = info.sprite();
        long uv0 = UVPair.pack(sprite.getU(bottom ? 0 : 1), sprite.getV(1));
        long uv1 = UVPair.pack(sprite.getU(bottom ? 0 : 1), sprite.getV(0));
        long uv2 = UVPair.pack(sprite.getU(bottom ? 1 : 0), sprite.getV(0));
        long uv3 = UVPair.pack(sprite.getU(bottom ? 1 : 0), sprite.getV(1));
        quads.addUnculledFace(
                new BakedQuad(
                        points[0], points[1], points[2], points[3], uv0, uv1, uv2, uv3, facing,
                        info));
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(defaults);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return BakedQuad.FLAG_ANIMATED;
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        if (level.getBlockEntity(pos) instanceof ControlPanelBlockEntity entity) {
            ControlPanel panel = entity.panel();
            Material.Baked material = skin(entity.skin(), random);
            output.add(part(panel, material));
            output.add(
                    InstrumentStaticModels.bake(
                            InstrumentFrames.capture(panel, state, true), material));
        } else output.add(defaults);
    }

    private Material.Baked skin(@Nullable Block block, RandomSource random) {
        if (block == null) return particle;
        BlockStateModel model =
                Minecraft.getInstance()
                        .getModelManager()
                        .getBlockStateModelSet()
                        .get(block.defaultBlockState());
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(random, parts);
        for (BlockStateModelPart part : parts) {
            var quads = part.getQuads(Direction.NORTH);
            if (!quads.isEmpty())
                return new Material.Baked(quads.getFirst().materialInfo().sprite(), false);
        }
        return model.particleMaterial();
    }

    @Override
    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return null;
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest) {
        List<BlockStateModelPart> parts = new ArrayList<>(1);
        collectParts(level, pos, state, random, parts);
        for (BlockStateModelPart part : parts) part.emitQuads(emitter, cullTest);
    }

    public record Family() implements SimpleBlockModel {
        @Override
        public BlockStateModel.UnbakedRoot root(Block block, BlockState state) {
            return new Root(BlockModel.base(block), state);
        }
    }

    public record Root(Identifier model, BlockState state) implements BlockStateModel.UnbakedRoot {
        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(model);
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            var carrier = baker.getModel(model);
            return new ControlPanelModel(
                    state, carrier.resolveParticleMaterial(carrier.getTopTextureSlots(), baker));
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
