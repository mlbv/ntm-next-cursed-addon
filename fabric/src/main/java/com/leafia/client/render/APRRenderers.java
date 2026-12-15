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

import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.render.flywheel.APRVisual;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class APRRenderers {
    private APRRenderers() {}

    public static BlockEntityRendererProvider<APRCoreBlockEntity, APRRenderer.State>
            nativeRenderer() {
        return context -> new APRRenderer();
    }

    public static void registerRetained() {
        SourceFloatTintInstance.initTypes();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.APR_CORE.get())
                .factory(APRVisual::new)
                .skipVanillaRender(core -> true)
                .apply();
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var id = Identifier.parse("leafia:apr_core");
        registrar.accept(id, APRItemModel.MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        APRRenderTypes.forEach(registrar);
    }
}
