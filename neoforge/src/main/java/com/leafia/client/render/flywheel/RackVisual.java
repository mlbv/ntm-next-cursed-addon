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

package com.leafia.client.render.flywheel;

import com.hbm.client.model.Meshes;
import com.hbm.client.render.flywheel.LightBounds;
import com.hbm.client.render.flywheel.MeshPart;
import com.leafia.blockentity.machine.storage.RackBlockEntity;
import com.leafia.blocks.machine.storage.RackBlock;
import com.leafia.client.render.RackPoses;
import com.leafia.client.render.RackRenderer;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.ModelUtil;
import dev.engine_room.flywheel.lib.model.SingleMeshModel;
import dev.engine_room.flywheel.lib.model.baked.BakedModelBufferer;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class RackVisual extends AbstractBoundedBlockEntityVisual<RackBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private static final RendererReloadCache<Identifier, MeshPart[]> PALLETS =
            new RendererReloadCache<>(
                    id -> {
                        var mesh = Meshes.load(id);
                        var material = MeshPart.litCutout(RackRenderer.PALLET);
                        return new MeshPart[] {
                            MeshPart.obj(
                                    mesh.groups[mesh.partId("palletLower")],
                                    mesh.smoothing(),
                                    material),
                            MeshPart.obj(
                                    mesh.groups[mesh.partId("palletUpper")],
                                    mesh.smoothing(),
                                    material)
                        };
                    });

    private record Part(TransformedInstance instance, boolean crumbling) {}

    private final TransformedInstance[] pallets = new TransformedInstance[2];
    private final List<Part>[] blocks;
    private final Matrix4f local = new Matrix4f();
    private final Matrix4f world = new Matrix4f();
    private List<BlockState> previous;
    private @Nullable AABB lastLightBounds;

    @SuppressWarnings("unchecked")
    public RackVisual(VisualizationContext context, RackBlockEntity rack, float partial) {
        super(context, rack, partial);
        blocks = (List<Part>[]) new List<?>[4];
        MeshPart[] parts = PALLETS.get(RackRenderer.MESH);
        for (int index = 0; index < 2; index++)
            pallets[index] =
                    instancerProvider()
                            .instancer(InstanceTypes.TRANSFORMED, parts[index].model())
                            .createInstance();
        for (int index = 0; index < 4; index++) blocks[index] = List.of();
        update();
    }

    private void update() {
        var next = blockEntity.displayStates();
        if (next == previous) return;
        Direction facing = blockEntity.getBlockState().getValue(RackBlock.FACING);
        RackPoses.world(local, facing);
        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()).mul(local);
        for (int index = 0; index < 2; index++) {
            boolean shown = !next.get(index * 2).isAir() || !next.get(index * 2 + 1).isAir();
            pallets[index].setVisible(shown);
            pallets[index].setTransform(world).light(0).setChanged();
        }
        for (int index = 0; index < 4; index++) {
            if (previous != null && next.get(index) == previous.get(index)) continue;
            blocks[index].forEach(part -> part.instance.delete());
            blocks[index] = List.of();
            BlockState state = next.get(index);
            if (state.isAir()) continue;
            MovingBlockRenderState render = new MovingBlockRenderState();
            RackPoses.extract(render, blockEntity, state, true);
            Model model =
                    ModelUtil.buildModel(
                            BakedModelBufferer.INSTANCE.bufferMovingBlock(render),
                            layer ->
                                    SimpleMaterial.builderOf(ModelUtil.getMaterial(layer))
                                            .ambientOcclusion(false)
                                            .build());
            RackPoses.stored(local, facing, index);
            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ()).mul(local);
            List<Part> parts = new ArrayList<>();
            for (var mesh : model.meshes()) {
                var instance =
                        instancerProvider()
                                .instancer(
                                        InstanceTypes.TRANSFORMED,
                                        new SingleMeshModel(mesh.mesh(), mesh.material()))
                                .createInstance();
                instance.setTransform(world).light(0).setChanged();
                parts.add(
                        new Part(
                                instance,
                                mesh.material().transparency() == Transparency.OPAQUE
                                        && mesh.material().useLight()));
            }
            blocks[index] = List.copyOf(parts);
        }
        previous = next;
    }

    @Override
    public void frame(Context context) {
        update();
    }

    @Override
    public void beforeFrame() {
        lastLightBounds =
                LightBounds.sections(
                        lightSections, getRenderBoundingBox().inflate(1), lastLightBounds);
    }

    @Override
    protected AABB getRenderBoundingBox() {
        return RackPoses.bounds(blockEntity);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        for (var pallet : pallets) collector.accept(pallet);
        for (var slot : blocks)
            for (var part : slot) if (part.crumbling) collector.accept(part.instance);
    }

    @Override
    protected void _delete() {
        for (var pallet : pallets) pallet.delete();
        for (var slot : blocks) slot.forEach(part -> part.instance.delete());
    }
}
