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

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.blocks.ModBlockEntities;
import com.hbm.client.render.flywheel.*;
import com.hbm.entity.ModEntities;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.model.DfcConditionalModel;
import com.leafia.client.render.flywheel.DfcCloudVisual;
import com.leafia.client.render.flywheel.DfcComponentVisual;
import com.leafia.client.render.flywheel.DfcCoreVisual;
import com.leafia.client.render.flywheel.DfcReinforcedVisual;
import com.leafia.client.render.flywheel.DfcShrapnelVisual;
import com.leafia.entity.CursedEntities;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import dev.engine_room.flywheel.lib.visualization.*;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class DfcRenderers {
    private DfcRenderers() {}

    public static BlockEntityRendererProvider<MachineBlockEntity, DfcComponentRenderer.State>
            componentRenderer() {
        return context -> new DfcComponentRenderer();
    }

    public static BlockEntityRendererProvider<DfcChamberBlockEntity, DfcCoreRenderer.State>
            coreRenderer() {
        return context -> new DfcCoreRenderer();
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var id = Identifier.parse("leafia:dfc_component");
        registrar.accept(id, DfcItemModel.MAP_CODEC);
        CursedItemVisuals.include(id);
        DfcConditionalModel.FACTORY = FabricDfcConditionalModel::new;
    }

    public static void registerRetained() {
        DfcBeamSegmentInstance.initType();
        DfcCoreEffectInstance.initTypes();
        DfcFloatColorInstance.initTypes();
        SimpleBlockEntityVisualizer.builder(ModBlockEntities.CORE_CORE.get())
                .factory(
                        (context, entity, partial) ->
                                DfcRuntimeData.enabled()
                                        ? new DfcCoreVisual(context, entity, partial)
                                        : new CoreVisual(context, entity, partial))
                .skipVanillaRender(
                        entity ->
                                !DfcRuntimeData.enabled()
                                        || ((com.leafia.blockentity.machine.dfc.DfcCore) (entity))
                                                        .dfc$coreType()
                                                != 0)
                .apply();
        SimpleBlockEntityVisualizer.builder(ModBlockEntities.CORE_EMITTER.get())
                .factory(
                        (context, entity, partial) ->
                                DfcRuntimeData.enabled()
                                        ? new DfcComponentVisual(context, entity, partial)
                                        : new CoreComponentVisual(context, entity, partial))
                .apply();
        if (DfcRuntimeData.enabled())
            SimpleBlockEntityVisualizer.builder(ModBlockEntities.CORE_RECEIVER.get())
                    .factory(
                            (context, entity, partial) ->
                                    DfcRuntimeData.enabled()
                                            ? new DfcComponentVisual(context, entity, partial)
                                            : new CoreComponentVisual(context, entity, partial))
                    .apply();
        SimpleBlockEntityVisualizer.builder(ModBlockEntities.CORE_INJECTOR.get())
                .factory(
                        (context, entity, partial) ->
                                DfcRuntimeData.enabled()
                                        ? new DfcComponentVisual(context, entity, partial)
                                        : new CoreComponentVisual(context, entity, partial))
                .apply();
        VisualizerRegistry.setVisualizer(ModBlockEntities.CORE_STABILIZER.get(), null);
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.DFC_REINFORCED.get())
                .factory(DfcReinforcedVisual::new)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.DFC_EXCHANGER.get())
                .factory(DfcComponentVisual::new)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.DFC_CEMITTER.get())
                .factory(DfcComponentVisual::new)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.DFC_PULSER.get())
                .factory(DfcComponentVisual::new)
                .apply();
        SimpleEntityVisualizer.builder(ModEntities.CLOUD_FLEIJA.get())
                .factory(DfcCloudVisual::new)
                .apply();
        SimpleEntityVisualizer.builder(ModEntities.CLOUD_RAINBOW.get())
                .factory(DfcCloudVisual::new)
                .apply();
        SimpleEntityVisualizer.builder(CursedEntities.ENTITY_DFC_ABSORBER_SHRAPNEL.get())
                .factory(DfcShrapnelVisual::new)
                .apply();
    }
}
