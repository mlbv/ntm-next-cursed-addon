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

import com.hbm.blocks.machine.CoreComponentBlock;
import com.hbm.client.model.*;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.Facing;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.dfc.DfcTarget;
import com.leafia.client.render.DfcModelParts;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class DfcConditionalModel implements BlockStateModel {
    private static final ObjUnbakedGeometry.Overrides NO_CULL =
            new ObjUnbakedGeometry.Overrides(
                    null, null, null, new String[] {"Core", "Frame", "Arm"});
    private final DfcModelParts.Kind kind;
    private final Direction facing;
    private final HFRWavefrontObject cursed;
    private final Material.Baked material, particle;
    private final @Nullable BlockStateModelPart baseline;
    public static Factory FACTORY = DfcConditionalModel::new;

    public DfcConditionalModel(
            DfcModelParts.Kind kind,
            Direction facing,
            HFRWavefrontObject cursed,
            Material.Baked material,
            Material.Baked particle,
            @Nullable BlockStateModelPart baseline) {
        this.kind = kind;
        this.facing = facing;
        this.cursed = cursed;
        this.material = material;
        this.particle = particle;
        this.baseline = baseline;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        if (!DfcRuntimeData.enabled()) {
            if (baseline != null) output.add(baseline);
        } else output.add(part(BlockPos.ZERO, BlockPos.ZERO.relative(facing)));
    }

    public void collectParts(
            BlockAndTintGetter level,
            BlockPos position,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> output) {
        if (!DfcRuntimeData.enabled()) {
            if (baseline != null) output.add(baseline);
            return;
        }
        var target = (DfcTarget) level.getBlockEntity(position);
        BlockPos aimed = target == null ? position.relative(facing) : target.dfc$target();
        output.add(part(position, aimed));
    }

    private record Aim(long x, long y, long z) {}

    public Object geometryKey(BlockAndTintGetter level, BlockPos position) {
        if (!DfcRuntimeData.enabled()) return Boolean.FALSE;
        var target = (DfcTarget) level.getBlockEntity(position);
        BlockPos aimed = target == null ? position.relative(facing) : target.dfc$target();
        return new Aim(
                (long) aimed.getX() - position.getX(),
                (long) aimed.getY() - position.getY(),
                (long) aimed.getZ() - position.getZ());
    }

    public Object createGeometryKey(
            BlockAndTintGetter level, BlockPos position, BlockState state, RandomSource random) {
        return geometryKey(level, position);
    }

    private BlockStateModelPart part(BlockPos position, BlockPos target) {
        var groups = new ArrayList<ObjUnbakedGeometry.Group>();
        for (var part : DfcModelParts.staticParts(kind, position, target))
            groups.add(
                    ObjUnbakedGeometry.Group.rawSmooth(
                            cursed, new String[] {part.name()}, material, part.pose()));
        return new SimpleModelWrapper(
                ObjUnbakedGeometry.bakeGroups(
                        groups, List.of(), 0, ObjUnbakedGeometry.RAW_OFFSET_Y, 0, NO_CULL),
                false,
                particle);
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public int materialFlags() {
        return baseline == null ? 0 : baseline.materialFlags();
    }

    @FunctionalInterface
    public interface Factory {
        DfcConditionalModel create(
                DfcModelParts.Kind kind,
                Direction facing,
                HFRWavefrontObject cursed,
                Material.Baked material,
                Material.Baked particle,
                @Nullable BlockStateModelPart baseline);
    }

    public record Declaration(DfcModelParts.Kind kind) implements BlockModel<HFRWavefrontObject[]> {
        @Override
        public HFRWavefrontObject[] prepare() {
            HFRWavefrontObject old =
                    kind.baseline
                            ? Meshes.load(
                                    Identifier.parse(
                                            "hbm:models/core_"
                                                    + (kind == DfcModelParts.Kind.STABILIZER
                                                            ? "injector"
                                                            : kind.name().toLowerCase(Locale.ROOT))
                                                    + ".obj"))
                            : null;
            return new HFRWavefrontObject[] {Meshes.load(kind.mesh), old};
        }

        @Override
        public UnbakedRoot root(HFRWavefrontObject[] meshes, Block block, BlockState state) {
            return new Root(BlockModel.base(block), kind, meshes, state);
        }
    }

    public record Root(
            Identifier carrier,
            DfcModelParts.Kind kind,
            HFRWavefrontObject[] meshes,
            BlockState state)
            implements CarrierRoot {
        @Override
        public QuadCollection quads(
                BlockState state, ModelBaker baker, ResolvedModel carrier, TextureSlots slots) {
            return QuadCollection.EMPTY;
        }

        @Override
        public BlockStateModel bake(BlockState state, ModelBaker baker) {
            ResolvedModel carrier = baker.getModel(carrier());
            TextureSlots slots = carrier.getTopTextureSlots();
            Material.Baked material = BlockModel.slot(baker, carrier, slots, "cursed"),
                    particle = carrier.resolveParticleMaterial(slots, baker);
            BlockStateModelPart baseline = null;
            if (kind.baseline) {
                Direction facing = state.getValue(CoreComponentBlock.FACING);
                int x = facing == Direction.DOWN ? 270 : facing == Direction.UP ? 90 : 0;
                int y =
                        switch (facing) {
                            case UP, DOWN -> 270;
                            case NORTH -> 180;
                            case SOUTH -> 0;
                            case WEST -> 90;
                            case EAST -> 270;
                        };
                var rotation = BlockModelRotation.get(Facing.rx(x).compose(Facing.ry(y)));
                var group =
                        ObjUnbakedGeometry.Group.opaque(
                                meshes[1],
                                null,
                                BlockModel.slot(baker, carrier, slots, "baseline"),
                                rotation);
                baseline =
                        new SimpleModelWrapper(
                                ObjUnbakedGeometry.bakeGroups(List.of(group), 0, 0, 0),
                                false,
                                particle);
            }
            return FACTORY.create(
                    kind,
                    state.getValue(CoreComponentBlock.FACING),
                    meshes[0],
                    material,
                    particle,
                    baseline);
        }

        @Override
        public Object visualEqualityGroup(BlockState state) {
            return this;
        }
    }
}
