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
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blocks.machine.pwr.PWRWreckBlock;
import com.leafia.client.PWRWreckColor;
import com.leafia.client.render.PWRSpriteRepeats;
import com.leafia.client.render.PWRWreckMeshes;
import com.leafia.client.render.PWRWreckPose;
import com.leafia.client.render.PWRWreckSkins;
import com.leafia.client.render.SourceFloatTintInstance;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.RetexturedMesh;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visual.AbstractDynamicExtentBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class PWRWreckVisual
        extends AbstractDynamicExtentBlockEntityVisual<PWRWreckBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private record PartKey(String mesh, int part, TextureAtlasSprite sprite, boolean repeating) {}

    private static final RendererReloadCache<PartKey, MeshPart> PARTS =
            new RendererReloadCache<>(
                    key -> {
                        var mesh =
                                Meshes.flatShaded(
                                        Meshes.load(
                                                Identifier.parse(
                                                        "leafia:models/leafia/pwrwreck/"
                                                                + key.mesh()
                                                                + ".obj")));
                        boolean atlas = PWRWreckSkins.atlas(key.sprite(), key.repeating());
                        Identifier texture =
                                atlas
                                        ? key.sprite().atlasLocation()
                                        : key.sprite().isAnimated()
                                                ? PWRSpriteRepeats.request(key.sprite()).id()
                                                : PWRWreckSkins.file(key.sprite());
                        var source = PackedQuadMesh.of(mesh.groups[key.part()], true);
                        return MeshPart.create(
                                atlas ? new RetexturedMesh(source, key.sprite()) : source,
                                SimpleMaterial.builderOf(MeshPart.litCutout(texture))
                                        .backfaceCulling(false)
                                        .build());
                    });
    private SourceFloatTintInstance[] instances = new SourceFloatTintInstance[0];
    private @Nullable BlockState previousState;
    private PWRWreckBlockEntity.@Nullable Display previousDisplay;
    private int previousX = Integer.MIN_VALUE, previousY, previousZ;
    private @Nullable AABB lastLightBounds;
    private final Matrix4f pose = new Matrix4f();

    public PWRWreckVisual(VisualizationContext context, PWRWreckBlockEntity entity, float partial) {
        super(context, entity, partial);
        update();
    }

    private void clear() {
        for (var instance : instances) instance.delete();
        instances = new SourceFloatTintInstance[0];
    }

    private void update() {
        var state = blockEntity.getBlockState();
        var display = blockEntity.display();
        int x = visualPos.getX(), y = visualPos.getY(), z = visualPos.getZ();
        if (state == previousState
                && display.equals(previousDisplay)
                && x == previousX
                && y == previousY
                && z == previousZ) return;
        var variant = ((PWRWreckBlock) state.getBlock()).variant(state);
        boolean active = display.original() != null && PWRWreckMeshes.runtime(variant, display);
        boolean rebuild =
                state != previousState
                        || previousDisplay == null
                        || display.original() != previousDisplay.original();
        if (rebuild || !active) clear();
        if (active) {
            var meshes = PWRWreckMeshes.get(variant);
            var skins = PWRWreckSkins.get(display.original());
            boolean repeating = PWRWreckMeshes.repeating(variant);
            for (var part : meshes.parts()) {
                var sprite = skins.material(part.face()).sprite();
                if (repeating && sprite.isAnimated() && !PWRSpriteRepeats.request(sprite).ready()) {
                    clear();
                    return;
                }
            }
            if (instances.length == 0) {
                instances = new SourceFloatTintInstance[meshes.parts().size()];
                for (int i = 0; i < instances.length; i++) {
                    var part = meshes.parts().get(i);
                    var model =
                            PARTS.get(
                                    new PartKey(
                                            variant.mesh(),
                                            part.id(),
                                            skins.material(part.face()).sprite(),
                                            repeating));
                    instances[i] =
                            instancerProvider()
                                    .instancer(SourceFloatTintInstance.TYPE, model.model())
                                    .createInstance();
                }
            }
            PWRWreckPose.apply(pose.translation(x, y, z), state.getValue(PWRWreckBlock.FACING));
            var tint = PWRWreckColor.at(display.scorch());
            for (var instance : instances) {
                instance.setVisible(true);
                instance.color(tint.red(), tint.green(), tint.blue(), 1)
                        .setTransform(pose)
                        .light(0)
                        .setChanged();
            }
        }
        previousState = state;
        previousDisplay = display;
        previousX = x;
        previousY = y;
        previousZ = z;
        refreshVisibleBounds();
    }

    @Override
    public void beforeFrame() {
        lastLightBounds =
                LightBounds.sections(
                        lightSections, getRenderBoundingBox().inflate(1), lastLightBounds);
    }

    @Override
    public void frame(Context context) {
        update();
    }

    @Override
    protected AABB getRenderBoundingBox() {
        var state = blockEntity.getBlockState();
        return PWRWreckMeshes.get(((PWRWreckBlock) state.getBlock()).variant(state))
                .bounds()[state.getValue(PWRWreckBlock.FACING).ordinal()]
                .move(blockEntity.getBlockPos());
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> collector) {
        for (var instance : instances) collector.accept(instance);
    }

    @Override
    protected void _delete() {
        clear();
    }
}
