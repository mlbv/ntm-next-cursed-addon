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

import com.leafia.blockentity.machine.SpinnyLightBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.SpinnyLightBlock;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.render.flywheel.SpinnyLightVisual;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.resources.Identifier;

public final class SpinnyLightRenderers {
    private SpinnyLightRenderers() {}

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var type = Identifier.parse("leafia:context_mesh");
        registrar.accept(type, ContextMeshItemModel.MAP_CODEC);
        CursedItemVisuals.include(type);
    }

    public static void registerItemModel() {
        registerItemModel(ItemModels.ID_MAPPER::put);
    }

    public static BlockEntityRendererProvider<SpinnyLightBlockEntity, SpinnyLightRenderer.State>
            nativeRenderer() {
        return context -> new SpinnyLightRenderer();
    }

    public static void registerRetained() {
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.SPINNY_LIGHT.get())
                .factory(SpinnyLightVisual::new)
                .skipVanillaRender(
                        entity -> entity.getBlockState().getValue(SpinnyLightBlock.POWERED))
                .apply();
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        SpinnyLightRenderTypes.forEach(registrar);
    }

    public static void reload() {
        SpinnyLightMeshes.reload();
    }
}
