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

import com.leafia.blockentity.machine.elevator.ElevatorBufferBlockEntity;
import com.leafia.blockentity.machine.elevator.ElevatorFloorBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.render.flywheel.ElevatorBlockVisual;
import com.leafia.client.render.flywheel.ElevatorEntityVisual;
import com.leafia.client.sound.ElevatorRadioAudio;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.entity.logic.ElevatorWeightEntity;
import com.leafia.packet.ElevatorButtonFeedbackPayload;
import com.leafia.packet.ElevatorStatePayload;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class ElevatorRenderers {
    private ElevatorRenderers() {}

    public static EntityRendererProvider<ElevatorCabinEntity> cabin() {
        return context -> new ElevatorEntityRenderer<>(context, ElevatorFrames::cabin);
    }

    public static EntityRendererProvider<ElevatorWeightEntity> weight() {
        return context -> new ElevatorEntityRenderer<>(context, ElevatorFrames::weight);
    }

    public static BlockEntityRendererProvider<
                    ElevatorBufferBlockEntity, ElevatorBlockRenderer.State>
            buffer() {
        return context -> new ElevatorBlockRenderer<>(context.font());
    }

    public static BlockEntityRendererProvider<ElevatorFloorBlockEntity, ElevatorBlockRenderer.State>
            floor() {
        return context -> new ElevatorBlockRenderer<>(context.font());
    }

    public static void initializeClient() {
        ElevatorCabinEntity.CLIENT_TICK = ElevatorRadioAudio::tick;
        ElevatorCabinEntity.CLIENT_REMOVED = ElevatorRadioAudio::removed;
        ElevatorStatePayload.CLIENT =
                (payload, context) -> {
                    if (context.player().level().getEntity(payload.entity)
                                    instanceof ElevatorCabinEntity cabin
                            && cabin.getUUID().equals(payload.owner))
                        cabin.applyState(
                                payload.revision,
                                payload.buttons,
                                payload.displays,
                                payload.requested);
                };
        ElevatorButtonFeedbackPayload.CLIENT =
                (payload, context) -> {
                    if (context.player().level().getEntity(payload.entity)
                                    instanceof ElevatorCabinEntity cabin
                            && cabin.getUUID().equals(payload.owner))
                        cabin.feedback(payload.kind, payload.floor);
                };
    }

    public static void registerRetained() {
        SimpleEntityVisualizer.builder(CursedEntities.ENTITY_ELEVATOR.get())
                .factory(
                        (context, entity, partial) ->
                                new ElevatorEntityVisual<>(
                                        context, entity, partial, ElevatorFrames::cabin))
                .apply();
        SimpleEntityVisualizer.builder(CursedEntities.ENTITY_COUNTERWEIGHT.get())
                .factory(
                        (context, entity, partial) ->
                                new ElevatorEntityVisual<>(
                                        context, entity, partial, ElevatorFrames::weight))
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.ELEVATOR_BUFFER.get())
                .factory(ElevatorBlockVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.ELEVATOR_FLOOR.get())
                .factory(ElevatorBlockVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var id = Identifier.parse("leafia:elevator_body");
        registrar.accept(id, ElevatorItemModel.MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    public static void forEachPipeline(Consumer<RenderPipeline> output) {
        ElevatorRenderTypes.forEach(output);
    }
}
